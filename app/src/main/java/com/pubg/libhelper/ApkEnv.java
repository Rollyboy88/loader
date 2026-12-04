package com.pubg.libhelper;

import android.app.Activity;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Environment;
import android.util.Log;

import com.pubg.R;
import com.pubg.ViralCheatApp;
import top.niunaijun.blackbox.BlackBoxCore;
import top.niunaijun.blackbox.core.env.BEnvironment;
import top.niunaijun.blackbox.fake.frameworks.BActivityManager;

import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileOutputStream;

public final class ApkEnv {

    public static final ApkEnv INSTANCE = new ApkEnv();
    private static final String TAG = "ApkEnv";

    private ApkEnv() {}

    public static ApkEnv getInstance() { return INSTANCE; }

    private static final boolean isObbFile(File file) { return file.isFile() && file.getName().endsWith(".obb"); }

    public final void ensureObbMirrored(String packageName) {
        if (packageName == null) return;
        try {
            File obbContainerPath = getObbContainerPath(packageName);
            if (obbContainerPath == null) { Log.e(TAG, "virtual OBB path unavailable"); return; }
            File[] existing = obbContainerPath.listFiles(f -> isObbFile(f));
            if (existing != null && existing.length > 0) { Log.i(TAG, "OBB already present, skip"); return; }

            File sourceDir = new File(Environment.getExternalStorageDirectory(), "Android/obb/" + packageName);
            File[] sourceFiles = sourceDir.listFiles(f -> isObbFile(f));
            if (sourceFiles == null || sourceFiles.length == 0) { Log.w(TAG, "no source OBB at " + sourceDir); return; }

            if (!obbContainerPath.exists() && !obbContainerPath.mkdirs()) { Log.e(TAG, "cannot create " + obbContainerPath); return; }

            for (File src : sourceFiles) {
                File dest = new File(obbContainerPath, src.getName());
                if (dest.exists() && dest.length() == src.length()) { Log.i(TAG, src.getName() + " already mirrored"); continue; }
                Log.i(TAG, "copying " + src.getName() + " (" + src.length() + " bytes)");
                try (FileInputStream fis = new FileInputStream(src); FileOutputStream fos = new FileOutputStream(dest)) {
                    byte[] buffer = new byte[65536];
                    int len;
                    while ((len = fis.read(buffer)) != -1) fos.write(buffer, 0, len);
                    fos.flush();
                } catch (Exception e) { Log.e(TAG, "Failed to copy OBB: " + e.getMessage()); }
            }
            Log.i(TAG, "OBB mirroring done for " + packageName);
        } catch (Exception e) { Log.e(TAG, "ensureObbMirrored failed: " + e.getMessage()); }
    }

    public final ApplicationInfo getApplicationInfo(String packageName) {
        if (packageName == null) return null;
        try {
            ViralCheatApp app = ViralCheatApp.get();
            if (app == null) return null;
            PackageManager pm = app.getPackageManager();
            if (pm == null) return null;
            return pm.getApplicationInfo(packageName, 0);
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, e.getMessage());
            return null;
        }
    }

    public final ApplicationInfo getApplicationInfoContainer(String packageName) {
        if (packageName == null) return null;
        if (!isInstalled(packageName)) { Log.e(TAG, "App not installed in container"); return null; }
        try { return BlackBoxCore.getBPackageManager().getApplicationInfo(packageName, 0, 0); }
        catch (Exception e) { Log.e(TAG, e.getMessage()); return null; }
    }

    public final File getObbContainerPath(String packageName) {
        if (packageName == null) return null;
        try { return BEnvironment.getObbDir(packageName); }
        catch (Exception e) { Log.e(TAG, "Error getting OBB path: " + e.getMessage()); return null; }
    }

    public final boolean installByFile(String packageName) {
        if (packageName == null) return false;
        ApplicationInfo info = getApplicationInfo(packageName);
        if (info == null) return false;
        try { return BlackBoxCore.get().installPackageAsUser(new File(info.sourceDir), 0).success; }
        catch (Exception e) { Log.e(TAG, "installByFile failed: " + e.getMessage()); return false; }
    }

    public final boolean installByPackage(String packageName) {
        if (packageName == null) return false;
        try { return BlackBoxCore.get().installPackageAsUser(packageName, 0).success; }
        catch (Exception e) { Log.e(TAG, "installByPackage failed: " + e.getMessage()); return false; }
    }

    public final boolean isInstalled(String packageName) {
        if (packageName == null) return false;
        try { return BlackBoxCore.get().isInstalled(packageName, 0); }
        catch (Exception e) { Log.e(TAG, "isInstalled: " + e.getMessage()); return false; }
    }

    public final boolean isRunning(String packageName) {
        if (packageName == null) return false;
        try { return BActivityManager.get().getRunningAppProcesses(packageName, 0) != null; }
        catch (Exception e) { Log.e(TAG, "isRunning: " + e.getMessage()); return false; }
    }

    public final void launchApk(Activity activity, String packageName) { launchApk(packageName); }

    public final void launchApk(String packageName) {
        if (packageName == null) return;
        ViralCheatApp app = ViralCheatApp.get();
        if (app == null) return;
        if (!isInstalled(packageName)) { app.showToastWithImage(R.drawable.icon, "Client not installed"); return; }
        try {
            BlackBoxCore.get().launchApk(packageName, 0);
            Log.i(TAG, "Launch requested for " + packageName);
        } catch (Exception e) { Log.e(TAG, "Launch Error: " + e.getMessage()); }
    }

    public final void stopRunningApp(String packageName) {
        if (packageName == null) return;
        try { BlackBoxCore.get().stopPackage(packageName, 0); Log.i(TAG, "Stopped " + packageName); }
        catch (Exception e) { Log.e(TAG, "Failed to stop app: " + e.getMessage()); }
    }

    public final void unInstallApp(String packageName) {
        if (packageName == null) return;
        try { BlackBoxCore.get().uninstallPackageAsUser(packageName, 0); Log.i(TAG, "Uninstalled " + packageName); }
        catch (Exception e) { Log.e(TAG, "Failed to uninstall: " + e.getMessage()); }
    }
}