package com.pubg.activity;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.pubg.Component.HxcFloatingService;   // ✅ Direct import
import com.pubg.R;
import com.pubg.ViralCheatApp;
import com.pubg.utils.UiEffectHelper;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class HomeActivity extends AppCompatActivity {

    private static final String TAG = "HomeActivity";
    private static final String TARGET_PKG = "com.pubg.imobile";
    private static final long DAY_MS = 24 * 60 * 60 * 1000L;

    // Views
    private ProgressBar bottomProgress;
    private TextView bottomText;
    private AppCompatButton btnDelete;
    private AppCompatButton btnFbFix;
    private AppCompatButton btnInstall;
    private AppCompatButton btnLaunch;
    private int currentBottomProgress;
    private View dotStatus;
    private View layoutActions;
    private LinearProgressIndicator progress;
    private TextView tvExpiryDate;
    private TextView tvStatus;
    private TextView tvSubStatus;
    private TextView tvTimeRemaining;

    private final Handler pollHandler = new Handler(Looper.getMainLooper());
    private final Runnable pollRunnable = new Runnable() {
        @Override
        public void run() {
            refreshUI();
            pollHandler.postDelayed(this, 3000L);
        }
    };

    private final Handler countdownHandler = new Handler(Looper.getMainLooper());
    private final Runnable countdownRunnable = new Runnable() {
        @Override
        public void run() {
            updateTimeRemaining();
            countdownHandler.postDelayed(this, 1000L);
        }
    };

    private final List<String> EXPIRY_PATTERNS = Arrays.asList(
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd HH:mm",
            "yyyy/MM/dd HH:mm:ss",
            "yyyy-MM-dd",
            "yyyy/MM/dd",
            "dd-MM-yyyy",
            "dd/MM/yyyy"
    );

    // -------- Lifecycle ----------
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Edge-to-edge
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getWindow().setBackgroundDrawableResource(R.drawable.tron_nebula_glow);
            getWindow().setStatusBarColor(0);
            getWindow().setNavigationBarColor(0);
        }

        setContentView(R.layout.activity_home);

        // Window insets
        View root = findViewById(R.id.root);
        View bottomBar = findViewById(R.id.bottomBar);
        if (root != null && bottomBar != null) {
            ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
                int navHeight = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;
                bottomBar.setPadding(
                        bottomBar.getPaddingLeft(),
                        bottomBar.getPaddingTop(),
                        bottomBar.getPaddingRight(),
                        navHeight
                );
                root.setPadding(
                        root.getPaddingLeft(),
                        root.getPaddingTop(),
                        root.getPaddingRight(),
                        navHeight + (int)(18 * getResources().getDisplayMetrics().density)
                );
                return insets;
            });
        }

        // Start floating service (direct with import)
        try {
            startService(new Intent(this, HxcFloatingService.class));
        } catch (Exception e) {
            Log.e(TAG, "Failed to start HxcFloatingService: " + e.getMessage());
        }

        initViews();
        refreshUI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        pollHandler.post(pollRunnable);
        countdownHandler.post(countdownRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        pollHandler.removeCallbacks(pollRunnable);
        countdownHandler.removeCallbacks(countdownRunnable);
    }

    @Override
    public void onBackPressed() {
        Toast.makeText(this, "Press back again to exit", Toast.LENGTH_SHORT).show();
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            super.onBackPressed();
        }, 2000L);
    }

    // -------- UI Initialization ----------
    private void initViews() {
        tvSubStatus = findViewById(R.id.tvSubStatus);
        tvExpiryDate = findViewById(R.id.tvExpiryDate);
        tvTimeRemaining = findViewById(R.id.tvTimeRemaining);
        tvStatus = findViewById(R.id.tvStatus);
        dotStatus = findViewById(R.id.dotStatus);
        btnInstall = findViewById(R.id.btnInstall);
        btnLaunch = findViewById(R.id.btnLaunch);
        btnDelete = findViewById(R.id.btnDelete);
        btnFbFix = findViewById(R.id.btnFbFix);
        layoutActions = findViewById(R.id.layoutActions);
        progress = findViewById(R.id.progress);
        bottomText = findViewById(R.id.bottomText);
        bottomProgress = findViewById(R.id.bottomProgress);

        UiEffectHelper.applyPopInAnimation(btnInstall, 200);

        if (btnInstall != null) {
            btnInstall.setOnClickListener(v -> {
                UiEffectHelper.applyClickEffect(v);
                handleInstall();
            });
        }

        if (btnLaunch != null) {
            btnLaunch.setOnClickListener(v -> {
                UiEffectHelper.applyClickEffect(v);
                handleLaunch();
            });
        }

        if (btnFbFix != null) {
            btnFbFix.setOnClickListener(v -> {
                UiEffectHelper.applyClickEffect(v);
                handleFbFix();
            });
        }
    }

    // -------- UI Refresh ----------
    private void refreshUI() {
        ViralCheatApp app = ViralCheatApp.get();
        if (app == null) return;

        boolean isInstalled = checkIsInstalled();
        boolean mundoReady = app.isMundoStatusReady();

        if (tvSubStatus != null) tvSubStatus.setText(app.getMundoStatusText());
        if (tvExpiryDate != null) {
            String expiry = app.getJniAuthExpiryText();
            tvExpiryDate.setText(":NOTLOADED".equals(expiry) ? "--" : formatExpiryToIST(expiry));
        }
        updateTimeRemaining();

        if (tvStatus != null) tvStatus.setText(mundoReady ? "Ready" : "Activating...");
        if (dotStatus != null) {
            dotStatus.setBackgroundResource(mundoReady ? R.drawable.bg_dot_online : R.drawable.bg_dot_simple);
        }
        if (bottomText != null) bottomText.setText(mundoReady ? "MUNDO ACTIVE" : "LOADING SDK...");

        if (btnInstall != null) btnInstall.setVisibility(isInstalled ? View.GONE : View.VISIBLE);
        if (layoutActions != null) layoutActions.setVisibility(isInstalled ? View.VISIBLE : View.GONE);

        int targetProgress = (isInstalled && mundoReady) ? 100 : (isInstalled ? 50 : 0);
        if (currentBottomProgress != targetProgress) {
            ObjectAnimator anim = ObjectAnimator.ofInt(bottomProgress, "progress", currentBottomProgress, targetProgress);
            anim.setDuration(600);
            anim.start();
            currentBottomProgress = targetProgress;
        }

        Log.d(TAG, "refreshUI installed=" + isInstalled + " mundoOK=" + mundoReady + " progress=" + targetProgress);
    }

    private boolean checkIsInstalled() {
        // Try to use ApkEnv if available, else assume not installed
        try {
            Class<?> apkEnv = Class.forName("com.pubg.libhelper.ApkEnv");
            Object instance = apkEnv.getMethod("getInstance").invoke(null);
            return (boolean) apkEnv.getMethod("isInstalled", String.class).invoke(instance, TARGET_PKG);
        } catch (Exception e) {
            Log.d(TAG, "ApkEnv not available, assuming not installed");
            return false;
        }
    }

    private void updateTimeRemaining() {
        ViralCheatApp app = ViralCheatApp.get();
        if (app == null) return;

        Long expiry = parseExpiryMillis(app.getJniAuthExpiryText());
        if (expiry == null) {
            if (tvTimeRemaining != null) {
                tvTimeRemaining.setText("--");
                tvTimeRemaining.setTextColor(0xFF8A8A8A);
            }
            return;
        }

        long remaining = expiry - System.currentTimeMillis();
        if (remaining <= 0) {
            if (tvTimeRemaining != null) {
                tvTimeRemaining.setText("Expired");
                tvTimeRemaining.setTextColor(0xFFFF5A5A);
            }
            return;
        }

        if (tvTimeRemaining != null) {
            tvTimeRemaining.setText(formatDuration(remaining));
            tvTimeRemaining.setTextColor(remaining < DAY_MS ? 0xFFB0B000 : 0xFF8A8A8A);
        }
    }

    private String formatDuration(long millis) {
        long sec = millis / 1000;
        long days = sec / 86400;
        long hours = (sec % 86400) / 3600;
        long mins = (sec % 3600) / 60;
        long secs = sec % 60;

        if (days > 0) return days + "d " + hours + "h left";
        if (hours > 0) return hours + "h " + mins + "m left";
        if (mins > 0) return mins + "m " + secs + "s left";
        return secs + "s left";
    }

    private Long parseExpiryMillis(String str) {
        if (str == null || str.isEmpty()) return null;
        String cleaned = str.trim();
        if (cleaned.contains(":")) return null;
        for (String pattern : EXPIRY_PATTERNS) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.US);
                sdf.setLenient(false);
                Date date = sdf.parse(cleaned);
                if (date != null) {
                    long time = date.getTime();
                    if (!pattern.contains("H")) {
                        time += DAY_MS - 1000;
                    }
                    return time;
                }
            } catch (Exception ignored) {}
        }
        return null;
    }

    private String formatExpiryToIST(String raw) {
        if (raw == null || raw.isEmpty() || ":NOTLOADED".equals(raw) || "NULL".equals(raw)) return "--";
        try {
            Date date = null;
            for (String pattern : EXPIRY_PATTERNS) {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.US);
                    if (!pattern.contains("X") && !pattern.contains("Z")) {
                        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                    }
                    date = sdf.parse(raw.trim());
                    if (date != null) break;
                } catch (Exception ignored) {}
            }
            if (date == null) return raw;
            SimpleDateFormat out = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US);
            out.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));
            return out.format(date);
        } catch (Exception e) {
            return raw;
        }
    }

    private void setProgressVisible(boolean visible) {
        if (progress != null) progress.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    // -------- Button Handlers (using ApkEnv if available) ----------
    private void handleInstall() {
        Log.i(TAG, "handleInstall");
        setProgressVisible(true);
        if (bottomText != null) bottomText.setText("CLONING GAME...");

        new Thread(() -> {
            boolean success = false;
            try {
                Class<?> apkEnv = Class.forName("com.pubg.libhelper.ApkEnv");
                Object instance = apkEnv.getMethod("getInstance").invoke(null);
                Object appInfo = apkEnv.getMethod("getApplicationInfo", String.class).invoke(instance, TARGET_PKG);
                if (appInfo != null) {
                    success = (boolean) apkEnv.getMethod("installByPackage", String.class).invoke(instance, TARGET_PKG);
                }
                if (success) copyBaseApkToStorage();
            } catch (Exception e) {
                Log.e(TAG, "ApkEnv not available: " + e.getMessage());
            }

            final boolean finalSuccess = success;
            runOnUiThread(() -> {
                setProgressVisible(false);
                if (finalSuccess) {
                    Toast.makeText(HomeActivity.this, "Game cloned! Press LAUNCH to start.", Toast.LENGTH_LONG).show();
                    refreshUI();
                } else {
                    Toast.makeText(HomeActivity.this, "Install failed — ensure PUBG Mobile is installed on this device", Toast.LENGTH_SHORT).show();
                    if (bottomText != null) bottomText.setText("INSTALL FAILED");
                }
            });
        }).start();
    }

    private void handleLaunch() {
        Log.i(TAG, "handleLaunch");
        setProgressVisible(true);
        if (bottomText != null) bottomText.setText("LAUNCHING GAME...");

        new Thread(() -> {
            File baseApk = new File(getFilesDir(), "stored-apk/for-ac/base.apk");
            if (!baseApk.exists()) {
                copyBaseApkToStorage();
            }

            runOnUiThread(() -> {
                if (bottomText != null) bottomText.setText("PREPARING GAME DATA...");
            });

            // Mirror OBBs if ApkEnv available
            try {
                Class<?> apkEnv = Class.forName("com.pubg.libhelper.ApkEnv");
                Object instance = apkEnv.getMethod("getInstance").invoke(null);
                apkEnv.getMethod("ensureObbMirrored", String.class).invoke(instance, TARGET_PKG);
            } catch (Exception e) {
                Log.d(TAG, "OBB mirroring skipped (ApkEnv not available)");
            }

            runOnUiThread(() -> {
                if (bottomText != null) bottomText.setText("LAUNCHING GAME...");
                try {
                    Class<?> apkEnv = Class.forName("com.pubg.libhelper.ApkEnv");
                    Object instance = apkEnv.getMethod("getInstance").invoke(null);
                    apkEnv.getMethod("launchApk", String.class).invoke(instance, TARGET_PKG);
                } catch (Exception e) {
                    Log.e(TAG, "Launch failed: " + e.getMessage());
                    Toast.makeText(HomeActivity.this, "Launch failed: ApkEnv not available", Toast.LENGTH_SHORT).show();
                }
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    setProgressVisible(false);
                    finish();
                }, 1500L);
            });
        }).start();
    }

    private void handleFbFix() {
        Log.i(TAG, "handleFbFix");
        Toast.makeText(this, "Facebook fix requires ApkEnv", Toast.LENGTH_SHORT).show();
    }

    // -------- Helper: Copy Base APK ----------
    private void copyBaseApkToStorage() {
        try {
            Class<?> apkEnv = Class.forName("com.pubg.libhelper.ApkEnv");
            Object instance = apkEnv.getMethod("getInstance").invoke(null);
            ApplicationInfo info = (ApplicationInfo) apkEnv.getMethod("getApplicationInfo", String.class).invoke(instance, TARGET_PKG);
            if (info == null) return;
            File src = new File(info.sourceDir);
            if (!src.exists()) return;

            File destDir = new File(getFilesDir(), "stored-apk/for-ac");
            destDir.mkdirs();
            File dest = new File(destDir, "base.apk");
            try (FileInputStream fis = new FileInputStream(src);
                 FileOutputStream fos = new FileOutputStream(dest)) {
                byte[] buffer = new byte[8192];
                int len;
                while ((len = fis.read(buffer)) != -1) {
                    fos.write(buffer, 0, len);
                }
                fos.flush();
            }
            Log.i(TAG, "base.apk saved to " + dest.getAbsolutePath());
        } catch (Exception e) {
            Log.e(TAG, "copyBaseApkToStorage failed: " + e.getMessage());
        }
    }
}