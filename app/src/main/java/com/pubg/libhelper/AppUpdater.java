package com.pubg.libhelper;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class AppUpdater {

    private static final String TAG = "process_plugin";
    private static final String VERSION_URL =
            "https://believeesp.in/api/theraw/v1/raw/trx-aka-viralcheat/version.txt";
    private static final String APK_URL =
            "https://believeesp.in/api/theraw/v1/raw/trx-aka-viralcheat/trx.apk";
    private static final String APK_NAME = "viral-cheat-update.apk";
    public static final String CURRENT_VERSION = "1.9";

    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    // -------- Callback interfaces --------
    public interface OnUpToDate {
        void onUpToDate();
    }

    public interface OnUpdating {
        void onUpdating();
    }

    // -------- Public entry point --------
    public static void gate(Activity activity, OnUpToDate onUpToDate, OnUpdating onUpdating) {
        new Thread(() -> runUpdateCheck(activity, onUpToDate, onUpdating)).start();
    }

    // -------- Background task --------
    private static void runUpdateCheck(Activity activity, OnUpToDate onUpToDate, OnUpdating onUpdating) {
        try {
            String remoteVersion = fetchVersion();

            if (remoteVersion == null) {
                Log.w(TAG, "AppUpdater: version check failed — proceeding (fail-open)");
                mainHandler.post(() -> {
                    Toast.makeText(activity, "Server error: version file not found on TheRaw", Toast.LENGTH_SHORT).show();
                    if (onUpToDate != null) onUpToDate.onUpToDate();
                });
                return;
            }

            Log.i(TAG, "AppUpdater: local=" + CURRENT_VERSION + " remote=" + remoteVersion);

            if (remoteVersion.equals(CURRENT_VERSION)) {
                mainHandler.post(() -> {
                    if (onUpToDate != null) onUpToDate.onUpToDate();
                });
                return;
            }

            // New version available
            mainHandler.post(() ->
                    Toast.makeText(activity, "Updating TRX PREMIUM to v" + remoteVersion + "\u2026", Toast.LENGTH_LONG).show()
            );

            File apkFile = new File(activity.getCacheDir(), APK_NAME);

            boolean downloaded = downloadApk(apkFile);
            if (downloaded && apkFile.exists() && apkFile.length() > 0) {
                mainHandler.post(() -> {
                    if (onUpdating != null) onUpdating.onUpdating();
                    launchInstaller(activity, apkFile);
                });
            } else {
                Log.e(TAG, "AppUpdater: APK download failed — will retry next launch");
                mainHandler.post(() -> {
                    Toast.makeText(activity, "Server error: update APK not found on TheRaw. Please retry.", Toast.LENGTH_LONG).show();
                    if (onUpToDate != null) onUpToDate.onUpToDate();
                });
            }

        } catch (Exception e) {
            Log.e(TAG, "AppUpdater: exception: " + Log.getStackTraceString(e));
            mainHandler.post(() -> {
                Toast.makeText(activity, "Update error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                if (onUpToDate != null) onUpToDate.onUpToDate();
            });
        }
    }

    // -------- Fetch version.txt --------
    private static String fetchVersion() {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(VERSION_URL);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(15000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestProperty("User-Agent", "ViralCheat/1.0");

            int responseCode = conn.getResponseCode();
            Log.d(TAG, "AppUpdater.fetchVersion: HTTP " + responseCode);

            if (responseCode != 200) return null;

            try (InputStream in = conn.getInputStream()) {
                byte[] bytes = readAllBytes(in);
                return new String(bytes, "UTF-8").trim();
            }
        } catch (Exception e) {
            Log.e(TAG, "AppUpdater.fetchVersion error: " + e.getMessage());
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    // -------- Download APK --------
    private static boolean downloadApk(File destFile) {
        HttpURLConnection conn = null;
        FileOutputStream fos = null;
        InputStream in = null;
        try {
            URL url = new URL(APK_URL);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(30000);
            conn.setReadTimeout(60000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestProperty("User-Agent", "ViralCheat/1.0");

            int responseCode = conn.getResponseCode();
            Log.d(TAG, "AppUpdater.downloadApk: HTTP " + responseCode);

            if (responseCode != 200) return false;

            in = conn.getInputStream();
            fos = new FileOutputStream(destFile);

            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) != -1) {
                fos.write(buffer, 0, len);
            }
            fos.flush();

            Log.i(TAG, "AppUpdater: APK saved to " + destFile.getAbsolutePath() +
                    " size=" + destFile.length());
            return true;

        } catch (Exception e) {
            Log.e(TAG, "AppUpdater.downloadApk error: " + e.getMessage());
            return false;
        } finally {
            try { if (fos != null) fos.close(); } catch (Exception ignored) {}
            try { if (in != null) in.close(); } catch (Exception ignored) {}
            if (conn != null) conn.disconnect();
        }
    }

    // -------- Launch installer via FileProvider --------
    private static void launchInstaller(Context context, File apkFile) {
        try {
            Uri apkUri = FileProvider.getUriForFile(context,
                    context.getPackageName() + ".provider", apkFile);

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(apkUri, "application/vnd.android.package-archive");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            context.startActivity(intent);
            Log.i(TAG, "AppUpdater: install prompt launched for " + apkFile.getAbsolutePath());

        } catch (Exception e) {
            Log.e(TAG, "AppUpdater.launchInstaller error: " + e.getMessage());
        }
    }

    // -------- Utility: read all bytes from InputStream --------
    private static byte[] readAllBytes(InputStream in) throws Exception {
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int len;
        while ((len = in.read(buffer)) != -1) {
            baos.write(buffer, 0, len);
        }
        return baos.toByteArray();
    }
}