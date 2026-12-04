package com.pubgm.activity;

import android.app.Dialog;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.pubgm.BuildConfig;
import com.pubgm.Login;
import com.pubgm.R;
import com.pubgm.license.EliteResetPage;
import com.pubgm.utils.ActivityCompat;
import com.pubgm.utils.FPrefs;
import com.pubgm.utils.IntegrityGuard;

import org.lsposed.lsparanoid.Obfuscate;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

@Obfuscate
public class LoginActivity extends ActivityCompat {

    private View btnSignIn;
    private EditText textUsername;
    private View visPwd;
    private View pasteBtn;
    private TextView versionNameTv;
    private View webViewLayout;
    private Dialog progressDialog;

    public static void goLogin(Context context) {
        Intent intent = new Intent(context, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        initializeUI();
        loadSavedKey();
    }

    private void initializeUI() {
        btnSignIn = findViewById(R.id.btnSignIn);
        textUsername = findViewById(R.id.textUsername);
        visPwd = findViewById(R.id.vis_pwd);
        pasteBtn = findViewById(R.id.btnPaste);
        versionNameTv = findViewById(R.id.VERSION_NAME);
        webViewLayout = findViewById(R.id.webViewLayout);

        setVersionName();

        btnSignIn.setOnClickListener(v -> { clickSound(); handleLoginClick(); });
        pasteBtn.setOnClickListener(v -> { clickSound(); pasteFromClipboard(); });
        visPwd.setOnClickListener(v -> togglePasswordVisibility());
        
        View panelButton = findViewById(R.id.ShowWebView);
        if (BuildConfig.DEBUG || IntegrityGuard.isTrusted(this)) {
            panelButton.setOnClickListener(v -> { clickSound(); showResetLicensePage(); });
        } else {
            // Repacked or re-signed builds do not expose the protected panel.
            panelButton.setVisibility(View.GONE);
            webViewLayout.setVisibility(View.GONE);
        }
        findViewById(R.id.close_button).setOnClickListener(v -> hideWebView());
    }

    private void setVersionName() {
        try {
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            versionNameTv.setText("Version " + pInfo.versionName);
        } catch (Exception e) {
            versionNameTv.setText("Version 1.0.0");
        }
    }

    private void loadSavedKey() {
        String savedKey = FPrefs.with(this).read("USER", "");
        if (!savedKey.isEmpty()) {
            textUsername.setText(savedKey);
        }
    }

    private void handleLoginClick() {
        String userKey = textUsername.getText().toString().trim();
        if (userKey.isEmpty()) {
            Toast.makeText(this, "Please enter license key", Toast.LENGTH_SHORT).show();
            return;
        }
        performLogin(userKey);
    }

    private void clickSound() {
        try {
            ToneGenerator tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 100);
            tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 120);
            new android.os.Handler().postDelayed(tone::release, 140);
        } catch (Exception ignored) {}
    }

    private void pasteFromClipboard() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (clipboard != null && clipboard.hasPrimaryClip()) {
            textUsername.setText(clipboard.getPrimaryClip().getItemAt(0).getText().toString());
        }
    }

    private boolean isPasswordVisible = false;
    private void togglePasswordVisibility() {
        isPasswordVisible = !isPasswordVisible;
        if (isPasswordVisible) {
            textUsername.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
        } else {
            textUsername.setTransformationMethod(PasswordTransformationMethod.getInstance());
        }
        textUsername.setSelection(textUsername.getText().length());
    }

    private void showResetLicensePage() {
        // The old implementation only made an empty layout visible. Open the
        // actual native reset panel and pass the currently entered key to it.
        String currentKey = textUsername.getText().toString().trim();
        new EliteResetPage(this, new EliteResetPage.Callback() {
            @Override public void onResetDone(String key) {
                textUsername.setText(key);
            }
            @Override public void onClose() {
                webViewLayout.setVisibility(View.GONE);
            }
            @Override public void onError(String message) {
                Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        }).open(currentKey);
    }

    private void hideWebView() {
        webViewLayout.setVisibility(View.GONE);
    }

    private void performLogin(String userKey) {
        showProgress();
        new Thread(() -> {
            String result = Login.check(this, userKey);
            runOnUiThread(() -> {
                dismissProgress();
                if ("OK".equals(result)) {
                    // SAVE AUTH DATA
                    SharedPreferences prefs = getSharedPreferences("auth_pref", MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putBoolean("verified", true);
                    
                    // Parse expiry returned by different panel response formats.
                    long expiryTimeMillis = parseExpiryTime(Login.getExpire());
                    
                    editor.putLong("expiry_time", expiryTimeMillis);
                    editor.apply();
                    
                    FPrefs.with(this).write("USER", userKey);
                    MainActivity.goMain(this);
                    finish();
                } else {
                    Toast.makeText(this, result, Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }

    private long parseExpiryTime(String raw) {
        if (raw == null) return 0;
        String value = raw.trim();
        if (value.isEmpty()) return 0;

        try {
            long timestamp = Long.parseLong(value);
            // Small numeric values are treated as a duration in days (for
            // example EXP=7 or EXP=30), while Unix timestamps remain dates.
            if (timestamp > 0 && timestamp < 100000000L) {
                return System.currentTimeMillis() + (timestamp * 24L * 60L * 60L * 1000L);
            }
            return timestamp < 100000000000L ? timestamp * 1000L : timestamp;
        } catch (NumberFormatException ignored) {}

        java.util.regex.Matcher duration = java.util.regex.Pattern
                .compile("^(\\d+)\\s*(d|day|days|hr|hrs|hour|hours|h)$", java.util.regex.Pattern.CASE_INSENSITIVE)
                .matcher(value);
        if (duration.matches()) {
            long amount = Long.parseLong(duration.group(1));
            String unit = duration.group(2).toLowerCase(Locale.US);
            long multiplier = unit.startsWith("h") ? 60L * 60L * 1000L : 24L * 60L * 60L * 1000L;
            return System.currentTimeMillis() + (amount * multiplier);
        }

        String[] formats = {
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd HH:mm",
                "yyyy-MM-dd'T'HH:mm:ss.SSSX",
                "yyyy-MM-dd'T'HH:mm:ssX",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy/MM/dd HH:mm:ss",
                "MM/dd/yyyy HH:mm:ss"
        };
        for (String format : formats) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(format, Locale.US);
                sdf.setLenient(false);
                if (format.endsWith("X") || format.endsWith("'Z'")) {
                    sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                }
                Date date = sdf.parse(value);
                if (date != null) return date.getTime();
            } catch (Exception ignored) {}
        }
        return 0;
    }

    private void showProgress() {
        if (progressDialog == null) {
            progressDialog = new Dialog(this);
            progressDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            progressDialog.setContentView(R.layout.dialog_progress);
            if (progressDialog.getWindow() != null) {
                progressDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }
            progressDialog.setCancelable(false);
        }
        progressDialog.show();
    }

    private void dismissProgress() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }
}
