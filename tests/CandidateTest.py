import hashlib
import json
import sys
import tempfile
import unittest
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "tools"))
from prepare_candidate import prepare, manifest_info, validate_archive


class CandidateTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name)
        self.manifest = self.root / "AndroidManifest.xml"
        self.manifest.write_text('<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="app.androidcommander.local" android:versionCode="19" android:versionName="0.9.9-beta"/>')
        self.apk = self.root / "base.apk"
        with zipfile.ZipFile(self.apk, "w") as z:
            z.writestr("AndroidManifest.xml", b"manifest")
            z.writestr("classes.dex", b"dex\n035\0fixture")
        self.commit = "a" * 40

    def tearDown(self):
        self.temp.cleanup()

    def test_receipt_integrity(self):
        output = self.root / "output"
        r = prepare(self.apk, self.manifest, self.commit, output)
        self.assertEqual(r["status"], "UNSIGNED")
        self.assertEqual(r["versionName"], "0.9.9-beta")
        self.assertEqual(r["versionCode"], 19)
        self.assertEqual(r["sha256"], hashlib.sha256(self.apk.read_bytes()).hexdigest())
        self.assertEqual(r, json.loads((output / "CANDIDATE.json").read_text()))
        self.assertEqual((output / r["unsignedFile"]).read_bytes(), self.apk.read_bytes())
        self.assertEqual((output / "SOURCE-COMMIT.txt").read_text().strip(), self.commit)
        with self.assertRaises(FileExistsError):
            prepare(self.apk, self.manifest, self.commit, output)

    def test_invalid_commit(self):
        with self.assertRaises(ValueError):
            prepare(self.apk, self.manifest, "HEAD", self.root / "output")

    def test_wrong_package(self):
        self.manifest.write_text(self.manifest.read_text().replace("app.androidcommander.local", "other.app"))
        with self.assertRaises(ValueError):
            manifest_info(self.manifest)

    def test_missing_dex(self):
        bad = self.root / "bad.apk"
        with zipfile.ZipFile(bad, "w") as z:
            z.writestr("AndroidManifest.xml", b"manifest")
        with self.assertRaises(ValueError):
            validate_archive(bad)

    def test_signed_jar_marker(self):
        with zipfile.ZipFile(self.apk, "a") as z:
            z.writestr("META-INF/CERT.RSA", b"signature")
        with self.assertRaises(ValueError):
            validate_archive(self.apk)

    def test_unsafe_entry(self):
        with zipfile.ZipFile(self.apk, "a") as z:
            z.writestr("../outside", b"test")
        with self.assertRaises(ValueError):
            validate_archive(self.apk)


if __name__ == "__main__":
    unittest.main()
