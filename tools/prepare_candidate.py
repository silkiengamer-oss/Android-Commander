#!/usr/bin/env python3
"""Create an explicitly unsigned distribution candidate receipt from a built APK."""
import argparse
import hashlib
import json
import re
import shutil
import zipfile
from pathlib import Path
from xml.etree import ElementTree

ANDROID = "{http://schemas.android.com/apk/res/android}"
PACKAGE = "app.androidcommander.local"
SIGNER = "7aa5716d4755649585909d728c491c4dc448cb55d39fea33877f018670711b67"
VERSION = re.compile(r"[0-9]{1,6}(?:\.[0-9]{1,6}){1,3}(?:-beta)?\Z")
COMMIT = re.compile(r"[0-9a-f]{40}\Z")
LIMIT = 30 * 1024 * 1024


def digest(path):
    h = hashlib.sha256()
    with Path(path).open("rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def manifest_info(path):
    root = ElementTree.parse(path).getroot()
    package = root.get("package")
    version = root.get(ANDROID + "versionName", "")
    code = root.get(ANDROID + "versionCode", "")
    if package != PACKAGE or not VERSION.fullmatch(version) or not re.fullmatch(r"[1-9][0-9]{0,9}", code) or int(code) > 2147483647:
        raise ValueError("Unexpected package or version in manifest")
    return package, version, int(code)


def validate_archive(path):
    size = path.stat().st_size
    if not 0 < size <= LIMIT:
        raise ValueError("APK is empty or over size limit")
    with zipfile.ZipFile(path) as apk:
        # Android APK Signature Scheme v2/v3 has a signing block immediately
        # before the central directory, even when META-INF is not signed.
        if apk.start_dir >= 16:
            with path.open("rb") as stream:
                stream.seek(apk.start_dir - 16)
                if stream.read(16) == b"APK Sig Block 42":
                    raise ValueError("An unsigned candidate must not carry an APK signing block")
        names = apk.namelist()
        if len(set(names)) != len(names):
            raise ValueError("Duplicate archive entry")
        if "AndroidManifest.xml" not in names or "classes.dex" not in names:
            raise ValueError("Not a complete APK")
        for entry in apk.infolist():
            if entry.filename.startswith("/") or "\\" in entry.filename or ".." in entry.filename.split("/"):
                raise ValueError("Unsafe archive entry")
            if entry.filename.upper().startswith("META-INF/") and entry.filename.upper().endswith((".RSA", ".DSA", ".EC", ".SF")):
                raise ValueError("An unsigned candidate must not carry a JAR signature")
        if apk.getinfo("classes.dex").file_size < 8 or apk.getinfo("AndroidManifest.xml").file_size == 0:
            raise ValueError("APK entries are incomplete")
        if apk.testzip() is not None:
            raise ValueError("APK archive CRC failed")
    return size


def prepare(apk, manifest, commit, dest):
    apk, dest = Path(apk), Path(dest)
    if not COMMIT.fullmatch(commit):
        raise ValueError("Use the full, lowercase source commit SHA")
    package, version, code = manifest_info(manifest)
    size = validate_archive(apk)
    dest.mkdir(parents=True, exist_ok=True)
    name = f"Android-Commander-{version}-UNSIGNED.apk"
    files = [dest / name, dest / "CANDIDATE.json", dest / "SHA256SUMS.txt", dest / "SOURCE-COMMIT.txt"]
    if any(p.exists() for p in files):
        raise FileExistsError("Candidate output already exists; choose a fresh directory")
    # Refuse overwrites. An incomplete result remains visibly UNSIGNED.
    with apk.open("rb") as src, files[0].open("xb") as target:
        shutil.copyfileobj(src, target)
    sha = digest(files[0])
    if files[0].stat().st_size != size or sha != digest(apk):
        raise ValueError("Candidate copy mismatch")
    receipt = {
        "schema": 1, "package": package, "versionName": version, "versionCode": code,
        "sourceCommit": commit, "unsignedFile": name, "size": size, "sha256": sha,
        "expectedSignerSha256": SIGNER, "status": "UNSIGNED",
    }
    with files[1].open("x", encoding="utf-8", newline="\n") as f:
        json.dump(receipt, f, indent=2)
        f.write("\n")
    with files[2].open("x", encoding="ascii", newline="\n") as f:
        f.write(f"{sha}  {name}\n")
    with files[3].open("x", encoding="ascii", newline="\n") as f:
        f.write(commit + "\n")
    return receipt


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apk", required=True, type=Path)
    parser.add_argument("--manifest", required=True, type=Path)
    parser.add_argument("--commit", required=True)
    parser.add_argument("--output", required=True, type=Path)
    args = parser.parse_args()
    print(json.dumps(prepare(args.apk, args.manifest, args.commit, args.output), indent=2))


if __name__ == "__main__":
    main()
