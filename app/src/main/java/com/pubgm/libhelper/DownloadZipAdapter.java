package com.pubgm.libhelper;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ProgressBar;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.LinearLayout;
import android.content.res.ColorStateList;
import com.pubgm.R;

import java.io.IOException;
import net.lingala.zip4j.ZipFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.lsposed.lsparanoid.Obfuscate;

@Obfuscate
public class DownloadZipAdapter {

    public interface DownloadCallback {
        void onDownloadComplete(boolean success, String message);
        void onProgress(int progress);
    }

    private final Context context;
    private final ExecutorService executor;
    private final Handler handler;
    private String zipFileName = "Saved.zip";
    private DownloadCallback callback;
    private Dialog downloadDialog;
    private ProgressBar progressBar;
    private TextView progressText;
    private TextView statusText;
    private TextView titleText;
    private boolean downloadCancelled = false;
    private static volatile boolean activeDownload = false;

    public DownloadZipAdapter(Context context) {
        this.context = context;
        executor = Executors.newSingleThreadExecutor();
        handler = new Handler(Looper.getMainLooper());
    }

    public void setZipFileName(String fileName) {
        this.zipFileName = fileName;
    }

    public void startDownload(String downloadUrl, DownloadCallback callback) {
        if (activeDownload) {
            Toast.makeText(context, "Game setup already in progress", Toast.LENGTH_SHORT).show();
            return;
        }
        activeDownload = true;
        this.callback = callback;
        
        handler.post(() -> {
            showDownloadDialog();

            executor.execute(() -> {
                boolean success = downloadFile(downloadUrl);

                handler.post(() -> {
                    if (success && !downloadCancelled) {
                        boolean processSuccess = processDownloadedFile();
                        if (processSuccess) {
                            updateUIComplete();
                        } else {
                            dismissDialog();
                            Toast.makeText(context, "Extraction failed", Toast.LENGTH_LONG).show();
                            if (callback != null) {
                                callback.onDownloadComplete(false, "Extraction failed");
                            }
                        }
                    } else if (!downloadCancelled) {
                        dismissDialog();
                        Toast.makeText(context, "Download failed", Toast.LENGTH_LONG).show();
                        if (callback != null) {
                            callback.onDownloadComplete(false, "Download failed");
                        }
                    }
                    activeDownload = false;
                });
            });
        });
    }

    private boolean downloadFile(String downloadUrl) {
        File outputFile = new File(context.getFilesDir(), zipFileName);

        try {
            URL url = new URL(downloadUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);
            connection.connect();

            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                return false;
            }

            int fileLength = connection.getContentLength();
            try (InputStream input = connection.getInputStream();
                 FileOutputStream output = new FileOutputStream(outputFile)) {

                byte[] data = new byte[4096];
                long total = 0;
                int count;

                while ((count = input.read(data)) != -1) {
                    if (downloadCancelled) {
                        return false;
                    }
                    total += count;
                    if (fileLength > 0) {
                        final int progress = (int) (total * 100 / fileLength);
                        updateProgress(progress);
                        if (callback != null) {
                            callback.onProgress(progress);
                        }
                    }
                    output.write(data, 0, count);
                }
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void updateProgress(final int progress) {
        handler.post(() -> {
            if (downloadDialog != null && downloadDialog.isShowing()) {
                try {
                    if (progressBar != null) {
                        progressBar.setProgress(progress);
                    }
                    if (progressText != null) {
                        progressText.setText(progress + "%");
                    }
                    if (statusText != null) {
                        statusText.setText(getStatusMessage(progress));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private String getStatusMessage(int progress) {
        if (progress < 10) return "Starting download...";
        else if (progress < 30) return "Connecting to server...";
        else if (progress < 60) return "Downloading files...";
        else if (progress < 85) return "Almost there...";
        else if (progress < 100) return "Finishing download...";
        return "Processing...";
    }

    private void updateUIComplete() {
        handler.post(() -> {
            if (downloadDialog != null && downloadDialog.isShowing()) {
                try {
                    if (statusText != null) {
                        statusText.setText("Download Complete!");
                    }
                    if (progressBar != null) {
                        progressBar.setProgress(100);
                    }
                    if (progressText != null) {
                        progressText.setText("100%");
                    }
                    if (titleText != null) {
                        titleText.setText("SUCCESS!");
                        titleText.setTextColor(Color.GREEN);
                    }
                    
                    handler.postDelayed(() -> {
                        dismissDialog();
                        Toast.makeText(context, "Download successful!", Toast.LENGTH_LONG).show();
                        if (callback != null) {
                            callback.onDownloadComplete(true, "Download successful");
                        }
                    }, 2000);
                } catch (Exception e) {
                    e.printStackTrace();
                    if (callback != null) {
                        callback.onDownloadComplete(false, e.getMessage());
                    }
                }
            }
        });
    }

    private void showDownloadDialog() {
        try {
            downloadDialog = new Dialog(context, android.R.style.Theme_Translucent_NoTitleBar);
            downloadDialog.setCancelable(false);
            downloadDialog.setCanceledOnTouchOutside(false);

            LinearLayout mainLayout = new LinearLayout(context);
            mainLayout.setOrientation(LinearLayout.VERTICAL);
            mainLayout.setGravity(Gravity.CENTER);
            mainLayout.setPadding(dp(18), dp(18), dp(18), dp(18));

            LinearLayout cardLayout = new LinearLayout(context);
            cardLayout.setOrientation(LinearLayout.VERTICAL);
            cardLayout.setPadding(dp(22), dp(20), dp(22), dp(20));
            cardLayout.setBackground(roundedBackground("#081725", "#1C8DC2", 28));
            cardLayout.setElevation(dp(14));
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(dp(320), LinearLayout.LayoutParams.WRAP_CONTENT);
            cardLayout.setLayoutParams(cardParams);

            LinearLayout header = new LinearLayout(context);
            header.setGravity(Gravity.CENTER_VERTICAL);
            ImageView icon = new ImageView(context);
            icon.setImageResource(R.drawable.ic_launcher);
            icon.setScaleType(ImageView.ScaleType.CENTER_CROP);
            icon.setPadding(dp(4), dp(4), dp(4), dp(4));
            icon.setBackground(roundedBackground("#102A42", "#00D1FF", 18));
            header.addView(icon, new LinearLayout.LayoutParams(dp(58), dp(58)));

            LinearLayout headerText = new LinearLayout(context);
            headerText.setOrientation(LinearLayout.VERTICAL);
            headerText.setPadding(dp(14), 0, 0, 0);
            TextView eyebrow = new TextView(context);
            eyebrow.setText("CODEXMASTER  /  SECURE SETUP");
            eyebrow.setTextColor(Color.parseColor("#83A8C5"));
            eyebrow.setTextSize(10);
            eyebrow.setLetterSpacing(0.08f);
            headerText.addView(eyebrow);
            titleText = new TextView(context);
            titleText.setText("DOWNLOADING");
            titleText.setTextColor(Color.parseColor("#00D1FF"));
            titleText.setTextSize(19);
            titleText.setTypeface(null, android.graphics.Typeface.BOLD);
            headerText.addView(titleText);
            header.addView(headerText, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            cardLayout.addView(header);

            TextView subtitle = new TextView(context);
            subtitle.setText("Preparing your premium loader environment");
            subtitle.setTextColor(Color.parseColor("#83A8C5"));
            subtitle.setTextSize(12);
            subtitle.setPadding(0, dp(16), 0, dp(12));
            cardLayout.addView(subtitle);

            View divider = new View(context);
            divider.setBackgroundColor(Color.parseColor("#1D4F6B"));
            cardLayout.addView(divider, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));

            TextView deviceInfo = new TextView(context);
            deviceInfo.setText(getDeviceInfo());
            deviceInfo.setTextColor(Color.parseColor("#D9F5FF"));
            deviceInfo.setTextSize(12);
            deviceInfo.setLineSpacing(0, 1.12f);
            deviceInfo.setBackground(roundedBackground("#0C2234", "#174D6B", 16));
            deviceInfo.setPadding(dp(14), dp(12), dp(14), dp(12));
            LinearLayout.LayoutParams deviceParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            deviceParams.setMargins(0, dp(14), 0, dp(12));
            cardLayout.addView(deviceInfo, deviceParams);

            LinearLayout progressContainer = new LinearLayout(context);
            progressContainer.setOrientation(LinearLayout.VERTICAL);
            progressContainer.setPadding(dp(14), dp(14), dp(14), dp(14));
            progressContainer.setBackground(roundedBackground("#07131F", "#123C56", 18));

            progressBar = new ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal);
            progressBar.setMax(100);
            progressBar.setProgress(0);
            progressBar.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#00D1FF")));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                progressBar.setProgressBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1B3546")));
            }
            progressContainer.addView(progressBar, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(7)));

            progressText = new TextView(context);
            progressText.setText("0%");
            progressText.setTextColor(Color.parseColor("#FFFFFF"));
            progressText.setTextSize(30);
            progressText.setGravity(Gravity.CENTER);
            progressText.setTypeface(null, android.graphics.Typeface.BOLD);
            progressContainer.addView(progressText, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            statusText = new TextView(context);
            statusText.setText("Initializing...");
            statusText.setTextColor(Color.parseColor("#83A8C5"));
            statusText.setTextSize(12);
            statusText.setGravity(Gravity.CENTER);
            progressContainer.addView(statusText, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            cardLayout.addView(progressContainer);

            TextView footer = new TextView(context);
            footer.setText("ONE-TIME DOWNLOAD  •  VERIFIED PACKAGE");
            footer.setTextColor(Color.parseColor("#52718B"));
            footer.setTextSize(9);
            footer.setGravity(Gravity.CENTER);
            footer.setLetterSpacing(0.08f);
            footer.setPadding(0, dp(14), 0, 0);
            cardLayout.addView(footer);

            mainLayout.addView(cardLayout);
            downloadDialog.setContentView(mainLayout);
            downloadDialog.show();

            Window window = downloadDialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                WindowManager.LayoutParams layoutParams = window.getAttributes();
                layoutParams.width = WindowManager.LayoutParams.MATCH_PARENT;
                layoutParams.height = WindowManager.LayoutParams.MATCH_PARENT;
                layoutParams.gravity = Gravity.CENTER;
                layoutParams.dimAmount = 0.78f;
                window.setAttributes(layoutParams);
                window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Error showing dialog", Toast.LENGTH_SHORT).show();
        }
    }

    private GradientDrawable roundedBackground(String fill, String stroke, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.parseColor(fill));
        drawable.setCornerRadius(dp(radius));
        drawable.setStroke(dp(1), Color.parseColor(stroke));
        return drawable;
    }

    public static boolean isLoaderReady(Context context) {
        File loaderDir = new File(context.getFilesDir(), "loader");
        File[] files = loaderDir.listFiles();
        if (!loaderDir.isDirectory() || files == null) return false;
        for (File file : files) {
            if (file.isFile() && file.getName().endsWith(".so") && file.length() > 0) return true;
        }
        return false;
    }

    private String getDeviceInfo() {
        return "Device: " + Build.MANUFACTURER + " " + Build.MODEL + "\n" + 
               "Android: " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")";
    }

    private int dp(int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density);
    }

    private void dismissDialog() {
        try {
            if (downloadDialog != null && downloadDialog.isShowing()) {
                downloadDialog.dismiss();
                downloadDialog = null;
                progressBar = null;
                progressText = null;
                statusText = null;
                titleText = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean processDownloadedFile() {
        File zipFile = new File(context.getFilesDir(), zipFileName);
        String zipPath = zipFile.getAbsolutePath();
        String outputDir = context.getFilesDir().getAbsolutePath();
        String password = "0000";
        
        // Clear old loader files to ensure new update is applied
        File loaderDir = new File(outputDir, "loader");
        if (loaderDir.exists()) {
            File[] files = loaderDir.listFiles();
            if (files != null) {
                for (File f : files) f.delete();
            }
        }

        if (unzipEncrypted(zipPath, outputDir, password)) {
            moveSoFiles(new File(outputDir, "loader"));
            zipFile.delete();
            return true;
        } else {
            return false;
        }
    }

    private boolean unzipEncrypted(String zipPath, String outputDir, String password) {
        try {
            new ZipFile(zipPath, password.toCharArray()).extractAll(outputDir);
            setPermissions(new File(outputDir));
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void moveSoFiles(File loaderFolder) {
        File outputDir = context.getFilesDir();
        if (!loaderFolder.exists()) loaderFolder.mkdirs();
        File[] files = outputDir.listFiles((dir, name) -> name.endsWith(".so"));
        if (files != null) {
            for (File soFile : files) {
                try {
                    Files.move(soFile.toPath(), new File(loaderFolder, soFile.getName()).toPath(),
                    StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void setPermissions(File fileOrDir) {
        try {
            fileOrDir.setExecutable(true, false);
            fileOrDir.setReadable(true, false);
            fileOrDir.setWritable(true, false);
            if (fileOrDir.isDirectory()) {
                File[] children = fileOrDir.listFiles();
                if (children != null) {
                    for (File child : children) {
                        setPermissions(child);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void cancelDownload() {
        downloadCancelled = true;
        dismissDialog();
    }
}
