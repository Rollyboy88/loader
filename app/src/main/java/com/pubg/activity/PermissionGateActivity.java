package com.pubg.activity;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.pubg.R;

public class PermissionGateActivity extends Activity {

    private static final String TAG = "process_plugin";
    private static final int REQ_FILES = 101;
    private static final int REQ_INSTALL = 102;
    private static final int REQ_OVERLAY = 103;
    private static final long DELAY_BEFORE_SETTINGS = 2000;

    private int currentStep;
    private boolean hasPrompted;
    private boolean isLaunching;
    private boolean promptScheduled;
    private final Handler handler = new Handler(Looper.getMainLooper());

    // ---------- Lifecycle ----------
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "PermissionGateActivity: onCreate");
        if (allGranted()) {
            launchLogin();
        } else {
            evaluate();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume step=" + currentStep + " scheduled=" + promptScheduled);
        evaluate();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "onActivityResult: req=" + requestCode + " result=" + resultCode);
        // result handled in onResume
    }

    // ---------- Permission checks ----------
    private boolean allGranted() {
        return hasAllFilesAccess() && hasInstallUnknownApps() && hasOverlay();
    }

    private boolean hasAllFilesAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return android.os.Environment.isExternalStorageManager();
        }
        return true;
    }

    private boolean hasInstallUnknownApps() {
        return getPackageManager().canRequestPackageInstalls();
    }

    private boolean hasOverlay() {
        return Settings.canDrawOverlays(this);
    }

    // ---------- Evaluation ----------
    private void evaluate() {
        if (isLaunching || promptScheduled) return;

        boolean hasFiles = hasAllFilesAccess();
        boolean hasInstall = hasInstallUnknownApps();
        boolean hasOverlay = hasOverlay();

        if (hasFiles && hasInstall && hasOverlay) {
            if (hasPrompted) {
                allPermissionsGranted();
            } else {
                launchLogin();
            }
            return;
        }

        int step = !hasFiles ? REQ_FILES : (!hasInstall ? REQ_INSTALL : REQ_OVERLAY);
        String message = step == REQ_FILES ? "All Files Access Required"
                : step == REQ_INSTALL ? "Install Unknown Apps Permission Required"
                : "Floating Overlay Permission Required";

        currentStep = step;
        hasPrompted = true;
        promptScheduled = true;
        showPermissionBanner(message);

        handler.postDelayed(() -> {
            promptScheduled = false;
            if (isLaunching) return;
            openSettingsFor(step);
        }, DELAY_BEFORE_SETTINGS);
    }

    // ---------- Open Settings ----------
    private void openSettingsFor(int request) {
        if (request == REQ_FILES) {
            openAllFilesSettings();
        } else if (request == REQ_INSTALL) {
            openInstallUnknownSettings();
        } else if (request == REQ_OVERLAY) {
            openOverlaySettings();
        }
    }

    private void openAllFilesSettings() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return;
        try {
            Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, REQ_FILES);
        } catch (Exception e) {
            try {
                startActivityForResult(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION), REQ_FILES);
            } catch (Exception ex) {
                Log.e(TAG, "openAllFilesSettings failed: " + ex.getMessage());
            }
        }
    }

    private void openInstallUnknownSettings() {
        try {
            Intent intent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, REQ_INSTALL);
        } catch (Exception e) {
            Log.e(TAG, "openInstallUnknownSettings failed: " + e.getMessage());
        }
    }

    private void openOverlaySettings() {
        try {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, REQ_OVERLAY);
        } catch (Exception e) {
            Log.e(TAG, "openOverlaySettings failed: " + e.getMessage());
        }
    }

    // ---------- UI Helpers ----------
    private void showPermissionBanner(String message) {
        Log.i(TAG, "showPermissionBanner: " + message);
        try {
            View view = LayoutInflater.from(getApplicationContext())
                    .inflate(R.layout.toast_permission_banner, null);
            int iconRes = getResources().getIdentifier("ic_warning_badge", "drawable", getPackageName());
            ImageView icon = view.findViewById(R.id.toast_icon);
            if (icon != null && iconRes != 0) {
                icon.setImageResource(iconRes);
            }
            TextView tvMessage = view.findViewById(R.id.toast_message);
            if (tvMessage != null) {
                tvMessage.setText(message);
            }
            Toast toast = new Toast(getApplicationContext());
            toast.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.setDuration(Toast.LENGTH_LONG);
            toast.setView(view);
            toast.show();
        } catch (Throwable ignored) {
            Toast.makeText(getApplicationContext(), message, Toast.LENGTH_LONG).show();
        }
    }

    private void allPermissionsGranted() {
        if (isLaunching) return;
        isLaunching = true;
        handler.removeCallbacksAndMessages(null);
        Log.i(TAG, "allPermissionsGranted — auto-restarting into LoginActivity");

        try {
            View view = LayoutInflater.from(getApplicationContext())
                    .inflate(R.layout.toast_permission_banner, null);
            int iconRes = getResources().getIdentifier("ic_check_badge", "drawable", getPackageName());
            ImageView icon = view.findViewById(R.id.toast_icon);
            if (icon != null && iconRes != 0) {
                icon.setImageResource(iconRes);
            }
            int stripeId = getResources().getIdentifier("toast_stripe", "id", getPackageName());
            if (stripeId != 0) {
                View stripe = view.findViewById(stripeId);
                if (stripe != null) {
                    stripe.setBackgroundColor(0xFF00E676);
                }
            }
            view.setBackgroundColor(0xED000000);
            TextView tvMessage = view.findViewById(R.id.toast_message);
            if (tvMessage != null) {
                tvMessage.setText("All permissions granted! Starting TRX PREMIUM...");
            }
            Toast toast = new Toast(getApplicationContext());
            toast.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 0);
            toast.setDuration(Toast.LENGTH_LONG);
            toast.setView(view);
            toast.show();
        } catch (Throwable ignored) {
            Toast.makeText(getApplicationContext(), "All permissions granted!", Toast.LENGTH_SHORT).show();
        }

        handler.postDelayed(this::launchLogin, 700);
    }

    // ---------- Navigation ----------
    private void launchLogin() {
        if (isLaunching) return;
        isLaunching = true;
        handler.removeCallbacksAndMessages(null);
        navigateToLogin();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}