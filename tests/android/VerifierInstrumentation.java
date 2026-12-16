package app.androidcommander.citest;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import java.io.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/** Disposable CI-only instrumentation. Never bundled in the product APK. */
public final class VerifierInstrumentation extends Instrumentation {
    private static final String PKG = "app.androidcommander.local.";
    private static final String MARKER = "ci_upgrade_marker";
    private String mode;
    private Context target;

    @Override public void onCreate(Bundle arguments) {
        super.onCreate(arguments);
        mode = arguments == null ? "" : arguments.getString("mode", "");
        start();
    }

    @Override public void onStart() {
        Bundle result = new Bundle();
        try {
            target = getTargetContext();
            if ("seed".equals(mode)) seed();
            else if ("verify".equals(mode)) verify();
            else throw new IllegalArgumentException("Unknown test mode");
            result.putString("stream", "\nAC_INSTRUMENTATION_OK " + mode + "\n");
            finish(Activity.RESULT_OK, result);
        } catch (Throwable ex) {
            StringWriter message = new StringWriter();
            ex.printStackTrace(new PrintWriter(message));
            result.putString("stream", "\nAC_INSTRUMENTATION_FAILED " + mode + "\n" + message + "\n");
            finish(Activity.RESULT_CANCELED, result);
        }
    }

    private static void require(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private void seed() {
        // Disable automatic network checks on this isolated emulator, and verify
        // the actual user preference survives Android's package upgrade.
        SharedPreferences p = target.getSharedPreferences("ui", Context.MODE_PRIVATE);
        require(p.edit().putBoolean("autoUpdates", false).putString(MARKER, "preserve-me").commit(), "Could not seed settings");
    }

    private Class<?> product(String name) throws Exception {
        return Class.forName(PKG + name, true, target.getClassLoader());
    }
    private Object call(String owner, String name, Class<?>[] params, Object... args) throws Exception {
        Method method = product(owner).getDeclaredMethod(name, params);
        method.setAccessible(true);
        try {
            return method.invoke(null, args);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception) throw (Exception) cause;
            throw e;
        }
    }

    private static long copy(InputStream input, OutputStream output) throws IOException {
        byte[] buffer = new byte[16384];
        long total = 0;
        int n;
        while ((n = input.read(buffer)) != -1) {
            output.write(buffer, 0, n);
            total += n;
        }
        return total;
    }

    private File fixture(String name) throws Exception {
        File out = File.createTempFile("ac-ci-", ".apk", target.getCacheDir());
        try (InputStream input = getContext().getAssets().open(name);
             OutputStream output = new FileOutputStream(out)) {
            copy(input, output);
        }
        return out;
    }
    private PackageInfo archive(File apk) throws Exception {
        return (PackageInfo) call("OnlineUpdates", "verify", new Class<?>[]{Context.class, File.class}, target, apk);
    }
    private boolean newer(PackageInfo candidate, PackageInfo current, String advertised) throws Exception {
        return (Boolean) call("ReleasePolicy", "actualVersionMatches",
                new Class<?>[]{String.class, String.class, String.class, long.class, long.class},
                advertised, candidate.versionName, current.versionName, candidate.getLongVersionCode(), current.getLongVersionCode());
    }
    private String hash(InputStream input) throws Exception {
        return (String) call("ReleasePolicy", "sha256", new Class<?>[]{InputStream.class}, input);
    }
    private boolean digestMatches(InputStream input, String digest) throws Exception {
        return (Boolean) call("ReleasePolicy", "digestMatches", new Class<?>[]{InputStream.class, String.class}, input, digest);
    }
    private void reject(File apk, String description) throws Exception {
        try {
            archive(apk);
        } catch (SecurityException expected) {
            return;
        }
        throw new AssertionError("Unexpected acceptance: " + description);
    }

    private void verify() throws Exception {
        SharedPreferences p = target.getSharedPreferences("ui", Context.MODE_PRIVATE);
        require(!p.getBoolean("autoUpdates", true), "Auto-update setting not preserved");
        require("preserve-me".equals(p.getString(MARKER, "")), "Private app data not preserved");
        PackageInfo installed = target.getPackageManager().getPackageInfo(target.getPackageName(), 0);
        File previous = null, current = null, wrong = null, next = null, corrupt = null;
        try {
            previous = fixture("previous.apk");
            current = fixture("current.apk");
            wrong = fixture("wrong-signer.apk");
            next = fixture("next.apk");
            corrupt = File.createTempFile("ac-ci-invalid-", ".apk", target.getCacheDir());
            try (OutputStream bad = new FileOutputStream(corrupt)) {
                bad.write(new byte[]{1, 2, 3});
            }
            PackageInfo previousInfo = archive(previous);
            PackageInfo currentInfo = archive(current);
            PackageInfo nextInfo = archive(next);
            require(!newer(previousInfo, installed, previousInfo.versionName), "Downgrade accepted by app policy");
            require(!newer(currentInfo, installed, currentInfo.versionName), "Same version accepted by app policy");
            require(newer(nextInfo, installed, nextInfo.versionName), "Compatible newer APK rejected");
            require(!newer(nextInfo, installed, installed.versionName), "Incorrect advertised version accepted");
            reject(wrong, "different signing identity");
            reject(corrupt, "invalid archive");
            checkMediaStore(next, nextInfo, installed);
        } finally {
            for (File file : new File[]{previous, current, wrong, next, corrupt}) {
                if (file != null) file.delete();
            }
            p.edit().remove(MARKER).apply();
        }
    }

    private void checkMediaStore(File apk, PackageInfo next, PackageInfo installed) throws Exception {
        String digest;
        try (InputStream input = new FileInputStream(apk)) {
            digest = hash(input);
        }
        String name = "Android-Commander-" + next.versionName + ".apk";
        ContentResolver resolver = target.getContentResolver();
        ContentValues metadata = new ContentValues();
        metadata.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
        metadata.put(MediaStore.MediaColumns.MIME_TYPE, "application/vnd.android.package-archive");
        metadata.put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/Android Commander CI");
        metadata.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, metadata);
        require(uri != null, "MediaStore did not allocate a URI");
        try {
            try (InputStream input = new FileInputStream(apk); OutputStream output = resolver.openOutputStream(uri)) {
                require(output != null && copy(input, output) == apk.length(), "Incomplete pending APK");
            }
            try (InputStream input = resolver.openInputStream(uri)) {
                require(input != null && digestMatches(input, digest), "Pending APK digest mismatch");
            }
            metadata.clear();
            metadata.put(MediaStore.MediaColumns.IS_PENDING, 0);
            require(resolver.update(uri, metadata, null, null) == 1, "Could not finalize pending APK");
            try (InputStream input = resolver.openInputStream(uri)) {
                require(input != null && digestMatches(input, digest), "Finalized APK digest mismatch");
            }
            Class<?> receipt = product("SavedUpdate");
            Constructor<?> constructor = receipt.getDeclaredConstructor(String.class, String.class, String.class,
                    String.class, String.class, long.class, long.class, long.class);
            constructor.setAccessible(true);
            Object instance = constructor.newInstance(uri.toString(), name, name, next.versionName, digest,
                    apk.length(), next.getLongVersionCode(), System.currentTimeMillis());
            Method valid = receipt.getDeclaredMethod("validFor", String.class, long.class);
            valid.setAccessible(true);
            require((Boolean) valid.invoke(instance, installed.versionName, installed.getLongVersionCode()),
                    "Actual MediaStore URI rejected by saved receipt policy");
            // Mutate only this disposable test copy; verify the persisted digest detects it.
            try (OutputStream output = resolver.openOutputStream(uri, "wt")) {
                require(output != null, "Could not modify test APK");
                output.write(new byte[]{1, 2, 3});
            }
            try (InputStream input = resolver.openInputStream(uri)) {
                require(input != null && !digestMatches(input, digest), "Modified saved APK accepted");
            }
        } finally {
            resolver.delete(uri, null, null);
        }
    }
}
