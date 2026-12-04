package com.pubg.libhelper;

import android.content.Context;
import android.util.Log;
import android.util.Xml;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlSerializer;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class LibraryHelper {

    private static final String TAG = "process_plugin";
    private static final String JSON_URL = "https://believeesp.in/api/theraw/v1/raw/trx-aka-viralcheat/trx-manifest.json";
    private static final String LIB_NAME = "libplugin_helper.so";
    private static final String CONFIG_XML = "config.xml";

    private static final LibraryHelper INSTANCE = new LibraryHelper();

    private LibraryHelper() {}

    // -------- Callback Interface --------
    public interface Callback {
        void onProgress(String message);
        void onDone(boolean success, String message);
    }

    // -------- Progress listener for download --------
    private interface ProgressListener {
        void onProgress(int percent);
    }

    // -------- Public API --------
    public static void fetchAndUpdate(Context context, Callback callback) {
        new Thread(() -> INSTANCE.run(context, callback)).start();
    }

    // -------- Main logic --------
    private void run(Context context, Callback callback) {
        try {
            callback.onProgress("Checking update...");
            Log.d(TAG, "LibraryHelper: fetching JSON from " + JSON_URL);

            String json = fetchString(JSON_URL);
            if (json == null || json.isEmpty()) {
                callback.onDone(false, "Server error: lib manifest not found on TheRaw");
                return;
            }

            Log.d(TAG, "LibraryHelper: JSON=" + json);

            String remoteVersion = parseJsonField(json, "version");
            String downloadUrl = parseJsonField(json, "url");

            if (remoteVersion == null || downloadUrl == null) {
                callback.onDone(false, "Server error: malformed lib manifest on TheRaw");
                return;
            }

            Log.i(TAG, "LibraryHelper: remoteVersion=" + remoteVersion + " url=" + downloadUrl);

            File libFile = new File(context.getFilesDir(), LIB_NAME);
            String localVersion = readConfigVersion(context);
            Log.d(TAG, "LibraryHelper: localVersion=" + localVersion);

            if (remoteVersion.equals(localVersion) && libFile.exists()) {
                Log.i(TAG, "LibraryHelper: lib up-to-date, skip download");
                callback.onProgress("Library up-to-date");
                callback.onDone(true, "up-to-date");
                return;
            }

            callback.onProgress("Downloading...");
            Log.i(TAG, "LibraryHelper: downloading lib from " + downloadUrl);

            File tempFile = new File(context.getFilesDir(), LIB_NAME + ".tmp");

            boolean downloaded = downloadFile(downloadUrl, tempFile, percent ->
                    callback.onProgress("Loading " + percent + '%')
            );

            if (downloaded && tempFile.exists()) {
                if (libFile.exists()) {
                    libFile.delete();
                }
                if (!tempFile.renameTo(libFile)) {
                    copyFile(tempFile, libFile);
                    tempFile.delete();
                }
                libFile.setExecutable(true);
                libFile.setReadable(true);

                Log.i(TAG, "LibraryHelper: lib saved to " + libFile.getAbsolutePath() +
                        " size=" + libFile.length());

                writeConfigVersion(context, remoteVersion);
                Log.i(TAG, "LibraryHelper: config updated version=" + remoteVersion);

                callback.onDone(true, "downloaded");
            } else {
                callback.onDone(false, "Server error: library file not found on TheRaw");
            }

        } catch (Throwable th) {
            Log.e(TAG, "LibraryHelper: exception: " + Log.getStackTraceString(th));
            String msg = th.getMessage();
            if (msg == null) msg = "Unknown error";
            callback.onDone(false, msg);
        }
    }

    // -------- Fetch JSON string --------
    private String fetchString(String urlString) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlString);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(15000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestProperty("User-Agent", "ViralCheat/1.0");

            int responseCode = conn.getResponseCode();
            Log.d(TAG, "fetchString: HTTP " + responseCode + " for " + urlString);

            if (responseCode != 200) return null;

            InputStream in = conn.getInputStream();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }
            return baos.toString("UTF-8");

        } catch (Exception e) {
            Log.e(TAG, "fetchString error: " + e.getMessage());
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    // -------- Simple JSON field parser (no external lib) --------
    private String parseJsonField(String json, String field) {
        try {
            String key = "\"" + field + "\"";
            int keyIndex = json.indexOf(key);
            if (keyIndex < 0) return null;

            int colonIndex = json.indexOf(':', keyIndex + key.length());
            if (colonIndex < 0) return null;

            int startQuote = json.indexOf('"', colonIndex + 1);
            if (startQuote < 0) return null;

            int endQuote = json.indexOf('"', startQuote + 1);
            if (endQuote < 0) return null;

            return json.substring(startQuote + 1, endQuote);

        } catch (Exception e) {
            return null;
        }
    }

    // -------- Download file with progress --------
    private boolean downloadFile(String urlString, File destFile, ProgressListener listener) {
        HttpURLConnection conn = null;
        FileOutputStream fos = null;
        InputStream in = null;

        try {
            URL url = new URL(urlString);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(30000);
            conn.setReadTimeout(60000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestProperty("User-Agent", "ViralCheat/1.0");

            int responseCode = conn.getResponseCode();
            Log.d(TAG, "downloadFile: HTTP " + responseCode);

            if (responseCode != 200) return false;

            long contentLength = conn.getContentLengthLong();
            in = conn.getInputStream();
            fos = new FileOutputStream(destFile);

            byte[] buffer = new byte[8192];
            long totalRead = 0;
            int read;

            while ((read = in.read(buffer)) != -1) {
                fos.write(buffer, 0, read);
                totalRead += read;

                if (contentLength > 0 && listener != null) {
                    int percent = (int) ((100 * totalRead) / contentLength);
                    listener.onProgress(percent);
                }
            }

            fos.flush();
            return true;

        } catch (Exception e) {
            Log.e(TAG, "downloadFile error: " + e.getMessage());
            return false;
        } finally {
            try { if (fos != null) fos.close(); } catch (Exception ignored) {}
            try { if (in != null) in.close(); } catch (Exception ignored) {}
            if (conn != null) conn.disconnect();
        }
    }

    // -------- File copy (fallback) --------
    private void copyFile(File src, File dst) throws Exception {
        try (FileInputStream fis = new FileInputStream(src);
             FileOutputStream fos = new FileOutputStream(dst)) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = fis.read(buffer)) != -1) {
                fos.write(buffer, 0, len);
            }
        }
    }

    // -------- Read version from config.xml --------
    private String readConfigVersion(Context context) {
        File configFile = new File(context.getFilesDir(), CONFIG_XML);
        if (!configFile.exists()) return null;

        try (FileInputStream fis = new FileInputStream(configFile)) {
            XmlPullParser parser = Xml.newPullParser();
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);
            parser.setInput(fis, null);

            int eventType = parser.getEventType();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG && "version".equals(parser.getName())) {
                    return parser.nextText();
                }
                eventType = parser.next();
            }
        } catch (Exception e) {
            Log.e(TAG, "readConfigVersion: " + e.getMessage());
        }
        return null;
    }

    // -------- Write version to config.xml --------
    private void writeConfigVersion(Context context, String version) {
        try (FileOutputStream fos = new FileOutputStream(new File(context.getFilesDir(), CONFIG_XML))) {
            XmlSerializer serializer = Xml.newSerializer();
            serializer.setOutput(fos, "UTF-8");
            serializer.startDocument("UTF-8", true);
            serializer.startTag(null, "config");
            serializer.startTag(null, "version");
            serializer.text(version);
            serializer.endTag(null, "version");
            serializer.endTag(null, "config");
            serializer.endDocument();
        } catch (Exception e) {
            Log.e(TAG, "writeConfigVersion: " + e.getMessage());
        }
    }
}