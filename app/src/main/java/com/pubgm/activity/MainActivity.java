package com.pubgm.activity;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.net.Uri;
import android.view.View;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import android.widget.ProgressBar;
import com.pubgm.Login;
import com.pubgm.Config;
import com.pubgm.R;
import com.pubgm.adapter.RecyclerViewAdapter;
import com.pubgm.libhelper.ApkEnv;
import com.pubgm.utils.ActivityCompat;
import com.pubgm.utils.FPrefs;

import org.lsposed.lsparanoid.Obfuscate;

import java.util.ArrayList;
import java.util.Locale;

@Obfuscate
public class MainActivity extends ActivityCompat {

    // ================= EDIT GITHUB URL HERE =================
    public static final String GITHUB_DOWNLOAD_URL =
            "https://github.com/Rollyboy88/Codexmaster/releases/download/loader-v1/Saved.zip";
    // =========================================================

    public static MainActivity instance;
    public String CURRENT_PACKAGE = "";
    private LinearProgressIndicator progress;
    private RecyclerView recyclerView;
    private RecyclerViewAdapter adapter;
    private TextView txtDay, txtHour, txtMin, txtSec;
    private TextView selectedGameTitle, selectedGameVersion, selectedGameDescription;
    private ImageView selectedGameIcon;
    private long expiryTimeMillis = 0;
    private Handler timerHandler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;
    private Dialog permissionDialog;
    private boolean permissionRouting = false;
    private boolean launchWithFloatingMenu = false;

    public static MainActivity get() {
        return instance;
    }

    public static void goMain(Context context) {
        Intent i = new Intent(context, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(i);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        instance = this;
        setContentView(R.layout.activity_main);

        // Safely call FixCrash
        try {
            Login.safeFixCrash();
        } catch (Exception ignored) {}

        progress = findViewById(R.id.progress);
        recyclerView = findViewById(R.id.recyclerview);
        txtDay = findViewById(R.id.txtDay);
        txtHour = findViewById(R.id.txtHour);
        txtMin = findViewById(R.id.txtMin);
        txtSec = findViewById(R.id.txtSec);
        selectedGameTitle = findViewById(R.id.selectedGameTitle);
        selectedGameVersion = findViewById(R.id.selectedGameVersion);
        selectedGameDescription = findViewById(R.id.selectedGameDescription);
        selectedGameIcon = findViewById(R.id.selectedGameIcon);

        View changeVersion = findViewById(R.id.changeVersion);
        if (changeVersion != null) {
            changeVersion.setOnClickListener(v -> { clickSound(); showGameSelector(); });
        }

        SwitchCompat switchHideEsp = findViewById(R.id.switchHideEsp);
        if (switchHideEsp != null) {
            FPrefs settings = FPrefs.with(this);
            // First-run default is always OFF. Older builds may have stored ON by default,
            // so migrate that state once; after that, only the user's manual toggle is used.
            boolean initialized = settings.readBoolean("anti_recorder_initialized", false);
            if (!initialized) {
                settings.writeBoolean("anti_recorder", false);
                settings.writeBoolean("anti_recorder_initialized", true);
            }
            switchHideEsp.setChecked(settings.readBoolean("anti_recorder", false));
            switchHideEsp.setOnCheckedChangeListener((buttonView, isChecked) -> {
                clickSound();
                settings.writeBoolean("anti_recorder", isChecked);
                Toast.makeText(this, isChecked ? "Hide ESP Enabled" : "Hide ESP Disabled", Toast.LENGTH_SHORT).show();
            });
        }

        View btnAuto = findViewById(R.id.btnAuto);
        View btnAutoMenu = findViewById(R.id.btnAutoMenu);
        TextView txtSelectedMode = findViewById(R.id.txtSelectedMode);
        if (btnAuto != null && btnAutoMenu != null) {
            btnAuto.setOnClickListener(v -> {
                clickSound();
                launchWithFloatingMenu = false;
                btnAuto.setBackgroundResource(R.drawable.bg_mode_selected);
                btnAutoMenu.setBackgroundResource(R.drawable.bg_mode_unselected);
                if (txtSelectedMode != null) txtSelectedMode.setText("Auto Selected");
                Toast.makeText(this, "Auto Selected", Toast.LENGTH_SHORT).show();
            });
            btnAutoMenu.setOnClickListener(v -> {
                clickSound();
                launchWithFloatingMenu = true;
                btnAuto.setBackgroundResource(R.drawable.bg_mode_unselected);
                btnAutoMenu.setBackgroundResource(R.drawable.bg_mode_selected);
                if (txtSelectedMode != null) txtSelectedMode.setText("Mod Menu Selected");
                Toast.makeText(this, "Mod Menu Selected", Toast.LENGTH_SHORT).show();
            });
        }

        View btnStartGame = findViewById(R.id.btnStartGame);
        if (btnStartGame != null) {
            btnStartGame.setOnClickListener(v -> {
                clickSound();
                if (adapter != null) {
                    adapter.launchSelectedGame();
                    Intent floating = new Intent(this, com.pubgm.floating.SafeFloatingMenuService.class);
                    if (launchWithFloatingMenu) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:" + getPackageName())));
                            Toast.makeText(this, "Allow overlay permission, then launch Auto Menu again", Toast.LENGTH_LONG).show();
                        } else {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(floating);
                            else startService(floating);
                        }
                    } else {
                        stopService(floating);
                    }
                } else {
                    Toast.makeText(this, "Please wait for games to load", Toast.LENGTH_SHORT).show();
                }
            });
        }

        View btnStopGame = findViewById(R.id.btnStopGame);
        if (btnStopGame != null) {
            btnStopGame.setOnClickListener(v -> {
                clickSound();
                if (!CURRENT_PACKAGE.isEmpty()) {
                    ApkEnv.getInstance().stopRunningApp(CURRENT_PACKAGE);
                    Toast.makeText(this, "Game Stopped", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "No game selected", Toast.LENGTH_SHORT).show();
                }
            });
        }

        View btnSettings = findViewById(R.id.btnSettings);
        if (btnSettings != null) btnSettings.setOnClickListener(v -> clickSound());

        View btnClearLogin = findViewById(R.id.btnClearLogin);
        if (btnClearLogin != null) {
            btnClearLogin.setOnClickListener(v -> {
                SharedPreferences prefs = getSharedPreferences("auth_pref", MODE_PRIVATE);
                prefs.edit().clear().apply();
                FPrefs.with(this).write("USER", "");
                LoginActivity.goLogin(this);
                finish();
            });
        }

        loadExpiryAndStartTimer();
        checkStoragePermissions();
        
        // Setup adapter logic (minimal implementation for build)
        setupGameAdapter();
    }

    private void clickSound() {
        try {
            ToneGenerator tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 100);
            tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 120);
            new Handler(Looper.getMainLooper()).postDelayed(tone::release, 140);
        } catch (Exception ignored) {}
    }

    private void setupGameAdapter() {
        ArrayList<Integer> icons = new ArrayList<>();
        ArrayList<String> packages = new ArrayList<>();
        ArrayList<String> titles = new ArrayList<>();
        for (int i = 0; i < Config.GAME_LIST_PKG.length; i++) {
            icons.add(Config.GAME_LIST_ICON[i]);
            packages.add(Config.GAME_LIST_PKG[i]);
            titles.add(Config.GAME_LIST_TITLE[i]);
        }

        adapter = new RecyclerViewAdapter(this, icons, titles, new ArrayList<>(), new ArrayList<>(), packages, new ArrayList<>(), new ArrayList<>());
        if (recyclerView != null) {
            recyclerView.setAdapter(adapter);
        }
        updateSelectedGameUI(0);
    }

    public void updateSelectedGameUI(int position) {
        if (position < 0 || position >= Config.GAME_LIST_PKG.length) return;
        if (selectedGameTitle != null) selectedGameTitle.setText(Config.GAME_LIST_TITLE[position]);
        if (selectedGameVersion != null) selectedGameVersion.setText(Config.GAME_LIST_VERSION[position]);
        if (selectedGameDescription != null) selectedGameDescription.setText(Config.GAME_LIST_DESCRIPTION[position]);
        if (selectedGameIcon != null) selectedGameIcon.setImageResource(Config.GAME_LIST_ICON[position]);
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable roundedBackground(int color, int strokeColor, int strokeWidth, float radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(radius));
        if (strokeWidth > 0) background.setStroke(dp(strokeWidth), strokeColor);
        return background;
    }

    private void showGameSelector() {
        if (Config.GAME_LIST_TITLE.length == 0) return;

        final Dialog selectorDialog = new Dialog(this);
        selectorDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(18), dp(20), dp(12));
        root.setBackground(roundedBackground(Color.parseColor("#0B1726"), Color.parseColor("#167EA8"), 1, 18));

        TextView title = new TextView(this);
        title.setText("ALL VERSIONS");
        title.setTextColor(Color.WHITE);
        title.setTextSize(21);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setLetterSpacing(0.08f);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView subtitle = new TextView(this);
        subtitle.setText("SELECT YOUR GAME REGION");
        subtitle.setTextColor(Color.parseColor("#00D1FF"));
        subtitle.setTextSize(9);
        subtitle.setTypeface(null, android.graphics.Typeface.BOLD);
        subtitle.setLetterSpacing(0.14f);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(-1, -2);
        subtitleParams.topMargin = dp(4);
        root.addView(subtitle, subtitleParams);

        View divider = new View(this);
        divider.setBackgroundColor(Color.parseColor("#24506B"));
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(-1, dp(1));
        dividerParams.topMargin = dp(14);
        dividerParams.bottomMargin = dp(10);
        root.addView(divider, dividerParams);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout choices = new LinearLayout(this);
        choices.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(choices, new ScrollView.LayoutParams(-1, -2));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        int selected = adapter == null ? 0 : adapter.getSelectedPosition();
        int[][] radioStates = new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}};
        int[] radioColors = new int[]{Color.parseColor("#00D1FF"), Color.parseColor("#55758B")};
        for (int i = 0; i < Config.GAME_LIST_TITLE.length; i++) {
            final int position = i;
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10), dp(8), dp(8), dp(8));
            row.setBackground(roundedBackground(position == selected ? Color.parseColor("#142D43") : Color.parseColor("#0E2031"), position == selected ? Color.parseColor("#00BDEB") : Color.parseColor("#1C4964"), 1, 13));

            ImageView icon = new ImageView(this);
            icon.setImageResource(Config.GAME_LIST_ICON[i]);
            icon.setScaleType(ImageView.ScaleType.CENTER_CROP);
            icon.setBackground(roundedBackground(Color.parseColor("#07111D"), Color.parseColor("#2B7091"), 1, 10));
            icon.setPadding(dp(3), dp(3), dp(3), dp(3));
            row.addView(icon, new LinearLayout.LayoutParams(dp(48), dp(48)));

            LinearLayout labels = new LinearLayout(this);
            labels.setOrientation(LinearLayout.VERTICAL);
            labels.setPadding(dp(12), 0, dp(4), 0);
            TextView game = new TextView(this);
            game.setText(Config.GAME_LIST_TITLE[i]);
            game.setTextColor(Color.WHITE);
            game.setTextSize(13);
            game.setTypeface(null, android.graphics.Typeface.BOLD);
            game.setMaxLines(1);
            game.setEllipsize(android.text.TextUtils.TruncateAt.END);
            labels.addView(game, new LinearLayout.LayoutParams(-1, -2));
            TextView version = new TextView(this);
            version.setText("VERSION  " + Config.GAME_LIST_VERSION[i]);
            version.setTextColor(Color.parseColor("#77A5BC"));
            version.setTextSize(9);
            version.setLetterSpacing(0.08f);
            labels.addView(version, new LinearLayout.LayoutParams(-1, -2));
            row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1));

            RadioButton radio = new RadioButton(this);
            radio.setChecked(position == selected);
            radio.setButtonTintList(new ColorStateList(radioStates, radioColors));
            radio.setClickable(false);
            row.addView(radio, new LinearLayout.LayoutParams(dp(40), dp(40)));

            row.setOnClickListener(v -> {
                if (adapter != null) adapter.selectGame(position);
                updateSelectedGameUI(position);
                selectorDialog.dismiss();
            });
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, -2);
            rowParams.bottomMargin = dp(8);
            choices.addView(row, rowParams);
        }

        Button cancel = new Button(this);
        cancel.setText("CANCEL");
        cancel.setTextColor(Color.parseColor("#00D1FF"));
        cancel.setTextSize(11);
        cancel.setTypeface(null, android.graphics.Typeface.BOLD);
        cancel.setAllCaps(false);
        cancel.setBackground(roundedBackground(Color.TRANSPARENT, Color.parseColor("#1C4964"), 1, 12));
        cancel.setOnClickListener(v -> selectorDialog.dismiss());
        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(-1, dp(44));
        cancelParams.topMargin = dp(8);
        root.addView(cancel, cancelParams);

        selectorDialog.setContentView(root);
        Window window = selectorDialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams params = window.getAttributes();
            params.dimAmount = 0.78f;
            window.setAttributes(params);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }
        selectorDialog.show();
        if (selectorDialog.getWindow() != null) {
            selectorDialog.getWindow().setLayout((int) (getResources().getDisplayMetrics().widthPixels * 0.90f), dp(520));
        }
    }

    private void loadExpiryAndStartTimer() {
        SharedPreferences prefs = getSharedPreferences("auth_pref", MODE_PRIVATE);
        expiryTimeMillis = prefs.getLong("expiry_time", 0);
        
        if (expiryTimeMillis > System.currentTimeMillis()) {
            startTimer();
        } else {
            updateTimerUI(0);
        }
    }

    private void startTimer() {
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                long currentTime = System.currentTimeMillis();
                long diff = expiryTimeMillis - currentTime;
                
                if (diff > 0) {
                    updateTimerUI(diff);
                    timerHandler.postDelayed(this, 1000);
                } else {
                    updateTimerUI(0);
                    Toast.makeText(MainActivity.this, "License Expired", Toast.LENGTH_LONG).show();
                    LoginActivity.goLogin(MainActivity.this);
                    finish();
                }
            }
        };
        timerHandler.post(timerRunnable);
    }

    private void updateTimerUI(long diffMillis) {
        long seconds = diffMillis / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (txtDay != null) txtDay.setText(String.format(Locale.getDefault(), "%02d", days));
        if (txtHour != null) txtHour.setText(String.format(Locale.getDefault(), "%02d", hours % 24));
        if (txtMin != null) txtMin.setText(String.format(Locale.getDefault(), "%02d", minutes % 60));
        if (txtSec != null) txtSec.setText(String.format(Locale.getDefault(), "%02d", seconds % 60));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isFinishing()) return;
        if (hasAllRequiredPermissions()) {
            permissionRouting = false;
            dismissPermissionDialog();
        } else if (!permissionRouting) {
            permissionRouting = true;
            requestNextRequiredPermission();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        permissionRouting = false;
    }

    private boolean hasAllRequiredPermissions() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !android.provider.Settings.canDrawOverlays(this)) {
                return false;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !getPackageManager().canRequestPackageInstalls()) {
                return false;
            }
            return isPermissionGranted();
        } catch (Exception ignored) {
            return false;
        }
    }

    private void requestNextRequiredPermission() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !android.provider.Settings.canDrawOverlays(this)) {
                OverlayPermision();
                return;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !getPackageManager().canRequestPackageInstalls()) {
                InstllUnknownApp();
                return;
            }
            if (!isPermissionGranted()) {
                takeFilePermissions();
                return;
            }
            dismissPermissionDialog();
        } catch (Exception ignored) {}
    }

    private void showRequiredPermissionsDialog() {
        if (permissionDialog != null && permissionDialog.isShowing()) return;
        permissionDialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        permissionDialog.setCancelable(false);
        permissionDialog.setCanceledOnTouchOutside(false);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dpPermission(18), dpPermission(18), dpPermission(18), dpPermission(18));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dpPermission(22), dpPermission(22), dpPermission(22), dpPermission(20));
        card.setBackground(permissionBackground("#081725", "#1C8DC2", 28));
        card.setElevation(dpPermission(14));
        root.addView(card, new LinearLayout.LayoutParams(-1, -2));

        TextView eyebrow = new TextView(this);
        eyebrow.setText("CODEXMASTER  /  FIRST-TIME SETUP");
        eyebrow.setTextColor(Color.parseColor("#83A8C5"));
        eyebrow.setTextSize(10);
        eyebrow.setLetterSpacing(0.08f);
        card.addView(eyebrow);

        TextView title = new TextView(this);
        title.setText("ALLOW REQUIRED ACCESS");
        title.setTextColor(Color.parseColor("#00D1FF"));
        title.setTextSize(20);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setPadding(0, dpPermission(8), 0, dpPermission(5));
        card.addView(title);

        TextView message = new TextView(this);
        message.setText("Grant the permissions below once to prepare the loader. Android will open each official settings screen for confirmation.");
        message.setTextColor(Color.parseColor("#D9F5FF"));
        message.setTextSize(12);
        message.setLineSpacing(0, 1.15f);
        card.addView(message);

        TextView status = new TextView(this);
        status.setText(buildPermissionStatus());
        status.setTextColor(Color.parseColor("#83A8C5"));
        status.setTextSize(12);
        status.setLineSpacing(0, 1.2f);
        status.setBackground(permissionBackground("#0C2234", "#174D6B", 16));
        status.setPadding(dpPermission(14), dpPermission(13), dpPermission(14), dpPermission(13));
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, -2);
        statusParams.setMargins(0, dpPermission(18), 0, dpPermission(16));
        card.addView(status, statusParams);

        Button allow = new Button(this);
        allow.setText("ALLOW REQUIRED ACCESS");
        allow.setTextColor(Color.WHITE);
        allow.setTextSize(13);
        allow.setAllCaps(false);
        allow.setTypeface(null, android.graphics.Typeface.BOLD);
        allow.setPadding(dpPermission(12), 0, dpPermission(12), 0);
        allow.setBackground(permissionBackground("#087DDA", "#46DFFF", 16));
        allow.setOnClickListener(v -> {
            dismissPermissionDialog();
            requestNextRequiredPermission();
        });
        card.addView(allow, new LinearLayout.LayoutParams(-1, dpPermission(52)));

        TextView note = new TextView(this);
        note.setText("You can review these permissions any time in Android Settings.");
        note.setTextColor(Color.parseColor("#52718B"));
        note.setTextSize(10);
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, dpPermission(13), 0, 0);
        card.addView(note);

        permissionDialog.setContentView(root);
        permissionDialog.show();
        Window window = permissionDialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams params = window.getAttributes();
            params.width = WindowManager.LayoutParams.MATCH_PARENT;
            params.height = WindowManager.LayoutParams.MATCH_PARENT;
            params.dimAmount = 0.82f;
            window.setAttributes(params);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }
    }

    private String buildPermissionStatus() {
        String overlay = Build.VERSION.SDK_INT < Build.VERSION_CODES.M || android.provider.Settings.canDrawOverlays(this) ? "✓ Overlay access: Allowed" : "○ Overlay access: Required";
        String install = Build.VERSION.SDK_INT < Build.VERSION_CODES.O || getPackageManager().canRequestPackageInstalls() ? "✓ Install unknown apps: Allowed" : "○ Install unknown apps: Required";
        String storage = isPermissionGranted() ? "✓ File access: Allowed" : "○ File access: Required";
        return overlay + "\\n" + install + "\\n" + storage;
    }

    private void dismissPermissionDialog() {
        try {
            if (permissionDialog != null && permissionDialog.isShowing()) permissionDialog.dismiss();
        } catch (Exception ignored) {}
        permissionDialog = null;
    }

    private GradientDrawable permissionBackground(String fill, String stroke, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.parseColor(fill));
        drawable.setCornerRadius(dpPermission(radius));
        drawable.setStroke(dpPermission(1), Color.parseColor(stroke));
        return drawable;
    }

    private int dpPermission(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void checkStoragePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                // ManageFiles(); // Assuming this is defined in ActivityCompat
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timerHandler != null && timerRunnable != null) {
            timerHandler.removeCallbacks(timerRunnable);
        }
    }

    public LinearProgressIndicator getProgresBar() {
        return progress;
    }

    public void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
    
    public void startPatcher() {}
    public void launchGame(String pkg) {
        ApkEnv.getInstance().launchApk(pkg);
    }

    public void doShowProgress(boolean show) {
        runOnUiThread(() -> {
            if (progress != null) {
                progress.setVisibility(show ? View.VISIBLE : View.GONE);
                progress.setIndeterminate(true);
            }
        });
    }

    public void doHideProgress() {
        runOnUiThread(() -> {
            if (progress != null) {
                progress.setVisibility(View.GONE);
            }
        });
    }

    public void doInitRecycler() {
        runOnUiThread(() -> {
            setupGameAdapter();
        });
    }
}
