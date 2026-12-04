package com.pubg.activity;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.pubg.Component.HxcFloatingService;
import com.pubg.R;
import com.pubg.ViralCheatApp;
import com.pubg.libhelper.AppUpdater;
import com.pubg.libhelper.LibraryHelper;
import com.pubg.utils.Prefs;
import com.pubg.utils.UiEffectHelper;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private static final String PREF_USER_KEY = "USER";
    public static String USERKEY = "";

    private EditText etKey;
    private AppCompatButton btnSignIn;
    private ProgressBar pbLogin;
    private SwitchCompat switchIncognito;
    private Prefs prefs;

    private native String native_Check(Context context, String key);
    private native String native_GetLastExpiry();

    static {
        try {
            System.loadLibrary("plugin_manager");
        } catch (UnsatisfiedLinkError e) {
            Log.e(TAG, "loadLibrary plugin_manager failed: " + e.getMessage());
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getWindow().setBackgroundDrawableResource(R.drawable.bg_release_backdrop);
            getWindow().setStatusBarColor(0);
            getWindow().setNavigationBarColor(0);
        }

        setContentView(R.layout.activity_login);

        // Window insets
        View root = findViewById(R.id.root);
        if (root != null) {
            ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
                int navHeight = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;
                View cardLogin = findViewById(R.id.cardLogin);
                if (cardLogin != null) {
                    cardLogin.setPadding(
                            cardLogin.getPaddingLeft(),
                            cardLogin.getPaddingTop(),
                            cardLogin.getPaddingRight(),
                            navHeight + (int) (26 * getResources().getDisplayMetrics().density)
                    );
                }
                return insets;
            });
        }

        initViews();
        checkAppUpdate();
    }

    private void initViews() {
        prefs = Prefs.with(this);
        etKey = findViewById(R.id.et1);
        btnSignIn = findViewById(R.id.btnSignIn);
        pbLogin = findViewById(R.id.pbLogin);
        switchIncognito = findViewById(R.id.switchIncognito);

        String saved = prefs.read(PREF_USER_KEY, "");
        if (etKey != null) etKey.setText(saved);

        UiEffectHelper.applyPopInAnimation(etKey, 200);
        UiEffectHelper.applyPopInAnimation(btnSignIn, 400);
        UiEffectHelper.addTypingSound(etKey);
        UiEffectHelper.applyLiquidGlassTouch(btnSignIn);

        if (btnSignIn != null) {
            btnSignIn.setOnClickListener(v -> {
                UiEffectHelper.applyClickEffect(v);
                UiEffectHelper.performConfirmHaptic(v);

                String key = etKey.getText().toString().trim();
                if (key.isEmpty()) {
                    UiEffectHelper.performErrorHaptic(v);
                    etKey.setError("Enter license key");
                    return;
                }
                prefs.write(PREF_USER_KEY, key);
                USERKEY = key;
                doLogin(key);
            });
        }

        if (switchIncognito != null) {
            UiEffectHelper.applyPopInAnimation(switchIncognito, 600);
            switchIncognito.setOnCheckedChangeListener((buttonView, isChecked) -> {
                UiEffectHelper.applyClickEffect(buttonView);
                if (isChecked) {
                    Toast.makeText(this, "Feature not available", Toast.LENGTH_SHORT).show();
                    buttonView.setChecked(false);
                }
            });
        }
    }

    private void checkAppUpdate() {
        try {
            AppUpdater.gate(this,
                    () -> { /* up-to-date */ },
                    () -> finish()
            );
        } catch (Exception e) {
            Log.d(TAG, "AppUpdater not available");
        }
    }

    private void doLogin(String key) {
        if (pbLogin != null) pbLogin.setVisibility(View.VISIBLE);
        if (btnSignIn != null) {
            btnSignIn.setEnabled(false);
            btnSignIn.setText("Verifying...");
        }

        Log.i(TAG, "LoginActivity: starting login for key=" + maskKey(key));

        new Thread(() -> {
            String result = native_Check(LoginActivity.this, key);
            Log.d(TAG, "native_Check result=" + result);

            // ✅ Initialize expiry with a default value BEFORE using in lambda
            final String expiry;
            if ("OK".equals(result)) {
                String e = native_GetLastExpiry();
                expiry = (e != null) ? e : ":NOTLOADED";
            } else {
                expiry = ":NOTLOADED";
            }

            if ("OK".equals(result)) {
                try {
                    LibraryHelper.fetchAndUpdate(LoginActivity.this, new LibraryHelper.Callback() {
                        @Override
                        public void onProgress(String status) {
                            runOnUiThread(() -> {
                                if (btnSignIn != null) btnSignIn.setText(status);
                            });
                        }

                        @Override
                        public void onDone(boolean success, String message) {
                            Log.d(TAG, "Library update done: ok=" + success);
                            runOnUiThread(() -> {
                                onLoginSuccess(key, expiry);
                            });
                        }
                    });
                } catch (Exception e) {
                    Log.d(TAG, "LibraryHelper not available");
                    runOnUiThread(() -> {
                        onLoginSuccess(key, expiry);
                    });
                }
            } else {
                String error = result != null ? result : "Login Failed";
                runOnUiThread(() -> {
                    onLoginFailed(error);
                });
            }
        }).start();
    }

    private void onLoginSuccess(String key, String expiry) {
        if (pbLogin != null) pbLogin.setVisibility(View.GONE);
        if (btnSignIn != null) {
            btnSignIn.setEnabled(true);
            btnSignIn.setText("Success!");
        }

        UiEffectHelper.applyLoginSuccessEffect(btnSignIn);

        // Save license file
        saveLicenseFile(key);

        // Unlock Mundo
        ViralCheatApp app = (ViralCheatApp) getApplication();
        app.unlockMundoAfterLogin();
        app.grantJniAuthSessionNow(expiry);

        // Start floating service
        try {
            startService(new Intent(this, HxcFloatingService.class));
            Log.i(TAG, "HxcFloatingService started");
        } catch (Exception e) {
            Log.e(TAG, "Failed to start HxcFloatingService: " + e.getMessage());
        }

        // Navigate to Home
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            try {
                overridePendingTransition(R.anim.zoom_in_enter, R.anim.zoom_out_exit);
            } catch (Exception ignored) {}
            finish();
        }, 600);
    }

    private void onLoginFailed(String error) {
        if (pbLogin != null) pbLogin.setVisibility(View.GONE);
        if (btnSignIn != null) {
            btnSignIn.setEnabled(true);
            btnSignIn.setText("Continue");
        }

        Log.e(TAG, "LoginActivity: native_Check FAILED: " + error);
        deleteLicenseFile();
        UiEffectHelper.showButtonError(btnSignIn, error, "Continue");

        ViralCheatApp app = (ViralCheatApp) getApplication();
        app.clearJniAuthSession();
        app.setMundoStatus("Login Failed", false);
    }

    private String maskKey(String key) {
        if (key == null || key.length() < 4) return "***";
        return key.substring(0, 2) + "****" + key.substring(key.length() - 2);
    }

    private void saveLicenseFile(String userKey) {
        try {
            File dir = new File(Environment.getExternalStorageDirectory(), "Android/data/" + getPackageName());
            dir.mkdirs();
            File file = new File(dir, "Licence.txt");
            try (FileWriter writer = new FileWriter(file, false)) {
                writer.write(userKey);
                writer.flush();
            }
        } catch (IOException e) {
            Log.e(TAG, "saveLicenseFile: " + e.getMessage());
        }
    }

    private void deleteLicenseFile() {
        try {
            File file = new File(Environment.getExternalStorageDirectory(), "Android/data/" + getPackageName() + "/Licence.txt");
            if (file.exists()) file.delete();
        } catch (Throwable ignored) {}
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
    }
}