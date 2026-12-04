package com.pubg.Component;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.text.Html;
import android.util.Log;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;

import com.pubg.R;
import com.pubg.utils.SoundEffectManager;
import com.pubg.utils.UiEffectHelper;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HxcFloatingService extends Service {

    private static final String CHANNEL_ID = "hxc_floating_service";
    private static final String CONFIG_FILE = "SettingConfig.json";
    private static final String TAG = "FLOATING_SERVICE";
    private static final int NOTIFICATION_ID = 1002;

    // ---------- Service fields ----------
    private final Handler gameHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService persistExecutor = Executors.newSingleThreadExecutor();
    private String lastSavedSettingsJson = "";

    private IpcBridge ipcBridge;
    private WindowManager windowManager;
    private EspSettings settings;

    // Views
    private View logoFloatingView, menuFloatingView, popupView, logoView;
    private View closeButton, layout1, layout2, layout3, layout4;
    private LinearLayout menuLayout, button1, button2, button3, button4;
    private ImageView img1, img2, img3, img4;
    private CompoundButton cbLine, cbHealth, cbName, cbBox, cbDistance, cbSkeleton, cbVehicles, cbItems;
    private CompoundButton cbGrenade, cbLegitTrack, cbAimbot, cbTimeLimit, cbIpadView, cb120Fps;
    private CompoundButton cbSmallCrosshair, cbLessRecoil, cbFastFire, cbInstantHit;
    private TextView tvIgnoreBot, tvIgnoreKnocked, tvSoundEffects, tvAimDistance, tvAimHit, tvIpadViewRange;
    private TextView tvAimDistanceWarning, tvAimHitWarning;
    private SeekBar sbAimDistance, sbAimHit, sbIpadViewRange;

    private WindowManager.LayoutParams logoParams, menuParams, popupParams;
    private boolean isMenuOpen, isAimHitConfirmed;
    private long lastIpcFrameAtMs;

    // ---------- Service lifecycle ----------
    @Override
    public void onCreate() {
        super.onCreate();
        Log.i(TAG, "onCreate: starting floating service");
        this.settings = loadSettings();
        normalizeSettings();
        ensureForegroundService();
        this.windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        setupFloatingView();
        startIpcBridge();
        syncTimeFixerVpn();
        Log.i(TAG, "onCreate: floating service ready");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.i(TAG, "onStartCommand: flags=" + flags + " startId=" + startId);
        ensureForegroundService();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        Log.w(TAG, "onDestroy: stopping floating service");
        super.onDestroy();
        if (ipcBridge != null) ipcBridge.stop();
        FilterVpnController.stop(this);
        gameHandler.removeCallbacksAndMessages(null);
        teardownFloatingViews();
        saveSettings();
        persistExecutor.shutdownNow();
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        Log.w(TAG, "onTaskRemoved: recents swipe detected, stopping floating service");
        if (ipcBridge != null) ipcBridge.stop();
        FilterVpnController.stop(this);
        gameHandler.removeCallbacksAndMessages(null);
        teardownFloatingViews();
        saveSettings();
        persistExecutor.shutdownNow();
        stopForeground(true);
        stopSelf();
        super.onTaskRemoved(rootIntent);
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }

    // ---------- Foreground service ----------
    private void ensureForegroundService() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Floating Menu", NotificationManager.IMPORTANCE_LOW
            );
            channel.setSound(null, null);
            nm.createNotificationChannel(channel);
        }
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher)
                .setContentTitle("TRX PREMIUM")
                .setContentText("TRX PREMIUM floating menu active")
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_LOW);
        startForeground(NOTIFICATION_ID, builder.build());
        Log.d(TAG, "ensureForegroundService: foreground started");
    }

    // ---------- Setup floating views ----------
    private void setupFloatingView() {
        Log.d(TAG, "setupFloatingView: inflating floating views");
        LayoutInflater inflater = LayoutInflater.from(new ContextThemeWrapper(this, R.style.AppTheme));
        logoFloatingView = inflater.inflate(R.layout.hxc_logo_layout, null);
        menuFloatingView = inflater.inflate(R.layout.activity_floating, null);

        logoParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
                PixelFormat.TRANSLUCENT
        );
        logoParams.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE;
        logoParams.gravity = Gravity.TOP | Gravity.START;
        logoParams.x = 0;
        logoParams.y = 100;
        if (Build.VERSION.SDK_INT >= 26) logoParams.preferredRefreshRate = 120;

        menuParams = new WindowManager.LayoutParams(
                getPxFromDp(380),
                getPxFromDp(250),
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
        );
        menuParams.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE;
        menuParams.gravity = Gravity.CENTER;
        if (Build.VERSION.SDK_INT >= 26) menuParams.preferredRefreshRate = 120;

        initViews();
        syncCheckboxes();
        setListeners();
        windowManager.addView(logoFloatingView, logoParams);
        isMenuOpen = false;
        Log.i(TAG, "setupFloatingView: logo attached");
        startVisibilityPoll();
    }

    private void initViews() {
        if (menuFloatingView == null) return;
        menuLayout = menuFloatingView.findViewById(R.id.hxc_menuLayout);
        button1 = menuFloatingView.findViewById(R.id.hxc_button1);
        button2 = menuFloatingView.findViewById(R.id.hxc_button2);
        button3 = menuFloatingView.findViewById(R.id.hxc_button3);
        button4 = menuFloatingView.findViewById(R.id.hxc_button4);
        layout1 = menuFloatingView.findViewById(R.id.hxc_layout1);
        layout2 = menuFloatingView.findViewById(R.id.hxc_layout2);
        layout3 = menuFloatingView.findViewById(R.id.hxc_layout3);
        layout4 = menuFloatingView.findViewById(R.id.hxc_layout4);
        img1 = menuFloatingView.findViewById(R.id.hxc_img_1);
        img2 = menuFloatingView.findViewById(R.id.hxc_img_2);
        img3 = menuFloatingView.findViewById(R.id.hxc_img_3);
        img4 = menuFloatingView.findViewById(R.id.hxc_img_4);
        closeButton = menuFloatingView.findViewById(R.id.hxc_closehxcpng);
        if (logoFloatingView != null) {
            logoView = logoFloatingView.findViewById(R.id.hxc_floating_logo);
        }
        cbLine = menuFloatingView.findViewById(R.id.hxc_isLine);
        cbHealth = menuFloatingView.findViewById(R.id.hxc_isHealth);
        cbName = menuFloatingView.findViewById(R.id.hxc_isName);
        cbBox = menuFloatingView.findViewById(R.id.hxc_isBox);
        cbDistance = menuFloatingView.findViewById(R.id.hxc_isDistance);
        cbSkeleton = menuFloatingView.findViewById(R.id.hxc_isSkeleton);
        cbVehicles = menuFloatingView.findViewById(R.id.hxc_isVehicles);
        cbItems = menuFloatingView.findViewById(R.id.hxc_isItems);
        cbGrenade = menuFloatingView.findViewById(R.id.hxc_isGrenade);
        cbLegitTrack = menuFloatingView.findViewById(R.id.hxc_isLegitTrack);
        cbAimbot = menuFloatingView.findViewById(R.id.hxc_isAimbot);
        cbTimeLimit = menuFloatingView.findViewById(R.id.hxc_isTimeLimit);
        cbIpadView = menuFloatingView.findViewById(R.id.hxc_isIpadView);
        cb120Fps = menuFloatingView.findViewById(R.id.hxc_is120Fps);
        cbSmallCrosshair = menuFloatingView.findViewById(R.id.hxc_isSmallCrosshair);
        cbLessRecoil = menuFloatingView.findViewById(R.id.hxc_isLessRecoil);
        cbFastFire = menuFloatingView.findViewById(R.id.hxc_isFastFire);
        cbInstantHit = menuFloatingView.findViewById(R.id.hxc_isInstantHit);
        tvIgnoreBot = menuFloatingView.findViewById(R.id.hxc_isIgnoreBot);
        tvIgnoreKnocked = menuFloatingView.findViewById(R.id.hxc_isIgnoreKnocked);
        tvSoundEffects = menuFloatingView.findViewById(R.id.hxc_isSoundEffects);
        tvAimDistanceWarning = menuFloatingView.findViewById(R.id.hxc_aimDistanceWarning);
        tvAimHitWarning = menuFloatingView.findViewById(R.id.hxc_aimHitWarning);
        tvAimDistance = menuFloatingView.findViewById(R.id.hxc_txtAimDistance);
        tvAimHit = menuFloatingView.findViewById(R.id.hxc_txtAimHit);
        tvIpadViewRange = menuFloatingView.findViewById(R.id.hxc_textIpadViewRange);
        sbAimDistance = menuFloatingView.findViewById(R.id.hxc_aimDistance);
        sbAimHit = menuFloatingView.findViewById(R.id.hxc_aimHitSeekBar);
        sbIpadViewRange = menuFloatingView.findViewById(R.id.hxc_isIpadViewRange);
    }

    // ---------- Set listeners ----------
    private void setListeners() {
        if (logoFloatingView != null) {
            logoFloatingView.setOnTouchListener(new View.OnTouchListener() {
                private long downTime;
                private float initialTouchX, initialTouchY;
                private int initialX, initialY;

                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    if (logoParams == null) return false;
                    int action = event.getAction();
                    if (action == MotionEvent.ACTION_DOWN) {
                        initialX = logoParams.x;
                        initialY = logoParams.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        downTime = System.currentTimeMillis();
                        return true;
                    } else if (action == MotionEvent.ACTION_MOVE) {
                        logoParams.x = initialX + (int)(event.getRawX() - initialTouchX);
                        logoParams.y = initialY + (int)(event.getRawY() - initialTouchY);
                        if (windowManager != null && logoFloatingView != null) {
                            windowManager.updateViewLayout(logoFloatingView, logoParams);
                        }
                        return true;
                    } else if (action == MotionEvent.ACTION_UP) {
                        long dt = System.currentTimeMillis() - downTime;
                        float dx = Math.abs(event.getRawX() - initialTouchX);
                        float dy = Math.abs(event.getRawY() - initialTouchY);
                        if (dt < 200 && dx < 10 && dy < 10) {
                            UiEffectHelper.applyClickEffect(v, false);
                            toggleMenu();
                        }
                        return true;
                    }
                    return false;
                }
            });
        }

        if (closeButton != null) {
            closeButton.setOnClickListener(v -> { UiEffectHelper.applyClickEffect(v, false); toggleMenu(); });
        }

        if (menuFloatingView != null) {
            View closeMenu = menuFloatingView.findViewById(R.id.hxc_closeButton);
            if (closeMenu != null) {
                closeMenu.setOnClickListener(v -> { UiEffectHelper.applyClickEffect(v, false); toggleMenu(); });
            }
        }

        if (button1 != null) button1.setOnClickListener(v -> { UiEffectHelper.applyClickEffect(v, false); switchTab(1); });
        if (button2 != null) button2.setOnClickListener(v -> { UiEffectHelper.applyClickEffect(v, false); switchTab(2); });
        if (button3 != null) button3.setOnClickListener(v -> { UiEffectHelper.applyClickEffect(v, false); switchTab(3); });
        if (button4 != null) button4.setOnClickListener(v -> { UiEffectHelper.applyClickEffect(v, false); switchTab(4); });

        // ESP checkboxes
        if (cbLine != null) cbLine.setOnCheckedChangeListener((btn, checked) -> { if (settings != null) { settings.setLine(checked); persistAndSync(); } });
        if (cbHealth != null) cbHealth.setOnCheckedChangeListener((btn, checked) -> { if (settings != null) { settings.setHealth(checked); persistAndSync(); } });
        if (cbName != null) cbName.setOnCheckedChangeListener((btn, checked) -> { if (settings != null) { settings.setName(checked); settings.setDistance(checked); persistAndSync(); } });
        if (cbBox != null) cbBox.setOnCheckedChangeListener((btn, checked) -> { if (settings != null) { settings.setBox(checked); persistAndSync(); } });
        if (cbDistance != null) cbDistance.setOnCheckedChangeListener((btn, checked) -> { if (settings != null) { settings.setDistance(checked); persistAndSync(); } });
        if (cbSkeleton != null) cbSkeleton.setOnCheckedChangeListener((btn, checked) -> { if (settings != null) { settings.setSkeleton(checked); persistAndSync(); } });
        if (cbVehicles != null) cbVehicles.setOnCheckedChangeListener((btn, checked) -> { if (settings != null) { settings.setVehicles(checked); persistAndSync(); } });
        if (cbItems != null) cbItems.setOnCheckedChangeListener((btn, checked) -> { if (settings != null) { settings.setItems(checked); persistAndSync(); } });
        if (cbGrenade != null) cbGrenade.setOnCheckedChangeListener((btn, checked) -> { if (settings != null) { settings.setGrenade(checked); persistAndSync(); } });

        if (cbLegitTrack != null) {
            cbLegitTrack.setOnCheckedChangeListener((btn, checked) -> {
                if (settings != null && settings.isLegitTrack() != checked) {
                    settings.setLegitTrack(checked);
                    if (checked && settings.isAimbot()) {
                        settings.setAimbot(false);
                        if (cbAimbot != null) cbAimbot.setChecked(false);
                    }
                    persistAndSync();
                }
            });
        }

        if (cbAimbot != null) {
            cbAimbot.setOnCheckedChangeListener((btn, checked) -> {
                if (settings != null && settings.isAimbot() != checked) {
                    settings.setAimbot(checked);
                    if (checked && settings.isLegitTrack()) {
                        settings.setLegitTrack(false);
                        if (cbLegitTrack != null) cbLegitTrack.setChecked(false);
                    }
                    persistAndSync();
                }
            });
        }

        if (cbTimeLimit != null) {
            cbTimeLimit.setOnCheckedChangeListener((btn, checked) -> {
                if (btn.isPressed()) {
                    Toast.makeText(HxcFloatingService.this, "This Feature will be soon available.", Toast.LENGTH_SHORT).show();
                }
                if (settings != null && checked != settings.isTimeLimit()) {
                    btn.setChecked(settings.isTimeLimit());
                }
            });
        }

        if (cbIpadView != null) cbIpadView.setOnCheckedChangeListener((btn, checked) -> { if (settings != null) { settings.setIpadView(checked); persistAndSync(); } });
        if (cb120Fps != null) cb120Fps.setOnCheckedChangeListener((btn, checked) -> { if (settings != null) { settings.set120Fps(checked); persistAndSync(); } });

        // Disabled features
        if (cbSmallCrosshair != null) cbSmallCrosshair.setOnCheckedChangeListener((btn, checked) -> { if (checked) btn.setChecked(false); if (settings != null) { settings.setSmallCrosshair(false); persistAndSync(); } });
        if (cbLessRecoil != null) cbLessRecoil.setOnCheckedChangeListener((btn, checked) -> { if (checked) btn.setChecked(false); if (settings != null) { settings.setLessRecoil(false); persistAndSync(); } });
        if (cbFastFire != null) cbFastFire.setOnCheckedChangeListener((btn, checked) -> { if (checked) btn.setChecked(false); if (settings != null) { settings.setFastFire(false); persistAndSync(); } });
        if (cbInstantHit != null) cbInstantHit.setOnCheckedChangeListener((btn, checked) -> { if (checked) btn.setChecked(false); if (settings != null) { settings.setInstantHit(false); persistAndSync(); } });

        // Toggle buttons (click to toggle)
        if (tvIgnoreBot != null) {
            tvIgnoreBot.setOnClickListener(v -> {
                UiEffectHelper.applyClickEffect(v, false);
                if (settings != null) {
                    boolean old = settings.isIgnoreBot();
                    settings.setIgnoreBot(!old);
                    tvIgnoreBot.setBackgroundResource(!old ? R.drawable.hxc_toggle_on : R.drawable.hxc_toggle_off);
                    tvIgnoreBot.setText("Ignore Bot");
                    persistAndSync();
                }
            });
        }

        if (tvIgnoreKnocked != null) {
            tvIgnoreKnocked.setOnClickListener(v -> {
                UiEffectHelper.applyClickEffect(v, false);
                if (settings != null) {
                    boolean old = settings.isIgnoreKnocked();
                    settings.setIgnoreKnocked(!old);
                    tvIgnoreKnocked.setBackgroundResource(!old ? R.drawable.hxc_toggle_on : R.drawable.hxc_toggle_off);
                    tvIgnoreKnocked.setText("Ignore Knocked");
                    persistAndSync();
                }
            });
        }

        if (tvSoundEffects != null) {
            tvSoundEffects.setOnClickListener(v -> {
                UiEffectHelper.applyClickEffect(v, false);
                if (settings != null) {
                    boolean old = settings.isSoundEffectsEnabled();
                    settings.setSoundEffectsEnabled(!old);
                    SoundEffectManager.setEnabled(HxcFloatingService.this, !old);
                    tvSoundEffects.setBackgroundResource(!old ? R.drawable.hxc_toggle_on : R.drawable.hxc_toggle_off);
                    tvSoundEffects.setText("Sound Effects");
                    persistAndSync();
                }
            });
        }

        // SeekBars
        if (sbAimDistance != null) {
            sbAimDistance.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                    if (tvAimDistance != null) tvAimDistance.setText(String.valueOf(progress));
                    if (tvAimDistanceWarning != null) tvAimDistanceWarning.setVisibility(progress > 120 ? View.VISIBLE : View.GONE);
                }
                @Override public void onStartTrackingTouch(SeekBar sb) {}
                @Override public void onStopTrackingTouch(SeekBar sb) {
                    UiEffectHelper.applyClickEffect(sb, false);
                    int progress = sb.getProgress();
                    if (progress > 120 && settings != null && !settings.isAimDistanceConfirmed()) {
                        showConfirmationPopup("aimDistance", progress);
                        return;
                    }
                    if (settings != null) { settings.setAimDistance(progress); persistAndSync(); }
                }
            });
        }

        if (sbAimHit != null) {
            sbAimHit.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                    if (tvAimHit != null) tvAimHit.setText(String.valueOf(progress));
                }
                @Override public void onStartTrackingTouch(SeekBar sb) {}
                @Override public void onStopTrackingTouch(SeekBar sb) {
                    UiEffectHelper.applyClickEffect(sb, false);
                    int progress = sb.getProgress();
                    if (!isAimHitConfirmed) {
                        showConfirmationPopup("aimHit", progress);
                        return;
                    }
                    if (settings != null) { settings.setAimHit(progress); persistAndSync(); }
                    isAimHitConfirmed = false;
                }
            });
        }

        if (sbIpadViewRange != null) {
            sbIpadViewRange.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                    if (tvIpadViewRange != null) tvIpadViewRange.setText("120");
                    if (settings != null) settings.setIpadViewRange(120);
                }
                @Override public void onStartTrackingTouch(SeekBar sb) {}
                @Override public void onStopTrackingTouch(SeekBar sb) {
                    UiEffectHelper.applyClickEffect(sb, false);
                }
            });
        }
    }

    // ---------- Business logic ----------
    private void normalizeSettings() {
        if (settings == null) return;
        settings.setDistance(settings.isName());
        settings.setSmallCrosshair(false);
        settings.setLessRecoil(false);
        settings.setFastFire(false);
        settings.setInstantHit(false);
        settings.setIpadViewRange(120);
        if (settings.isLegitTrack() && settings.isAimbot()) {
            settings.setAimbot(false);
        }
    }

    private EspSettings loadSettings() {
        File configFile = getConfigFile();
        EspSettings s = new EspSettings();
        if (configFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(configFile))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                String json = sb.toString();
                // Manual JSON parse (since no Gson)
                s = parseSettingsFromJson(json);
                Log.d(TAG, "Settings loaded from " + configFile.getAbsolutePath());
            } catch (Exception e) {
                Log.e(TAG, "Failed to load settings", e);
            }
        }
        return s;
    }

    private EspSettings parseSettingsFromJson(String json) {
        EspSettings s = new EspSettings();
        try {
            if (json.contains("\"line\":true")) s.setLine(true);
            else if (json.contains("\"line\":false")) s.setLine(false);
            if (json.contains("\"health\":true")) s.setHealth(true);
            else if (json.contains("\"health\":false")) s.setHealth(false);
            if (json.contains("\"name\":true")) s.setName(true);
            else if (json.contains("\"name\":false")) s.setName(false);
            if (json.contains("\"box\":true")) s.setBox(true);
            else if (json.contains("\"box\":false")) s.setBox(false);
            if (json.contains("\"distance\":true")) s.setDistance(true);
            else if (json.contains("\"distance\":false")) s.setDistance(false);
            if (json.contains("\"skeleton\":true")) s.setSkeleton(true);
            else if (json.contains("\"skeleton\":false")) s.setSkeleton(false);
            if (json.contains("\"vehicles\":true")) s.setVehicles(true);
            else if (json.contains("\"vehicles\":false")) s.setVehicles(false);
            if (json.contains("\"items\":true")) s.setItems(true);
            else if (json.contains("\"items\":false")) s.setItems(false);
            if (json.contains("\"grenade\":true")) s.setGrenade(true);
            else if (json.contains("\"grenade\":false")) s.setGrenade(false);
            if (json.contains("\"legitTrack\":true")) s.setLegitTrack(true);
            else if (json.contains("\"legitTrack\":false")) s.setLegitTrack(false);
            if (json.contains("\"aimbot\":true")) s.setAimbot(true);
            else if (json.contains("\"aimbot\":false")) s.setAimbot(false);
            if (json.contains("\"timeLimit\":true")) s.setTimeLimit(true);
            else if (json.contains("\"timeLimit\":false")) s.setTimeLimit(false);
            if (json.contains("\"ipadView\":true")) s.setIpadView(true);
            else if (json.contains("\"ipadView\":false")) s.setIpadView(false);
            if (json.contains("\"ignoreBot\":true")) s.setIgnoreBot(true);
            else if (json.contains("\"ignoreBot\":false")) s.setIgnoreBot(false);
            if (json.contains("\"ignoreKnocked\":true")) s.setIgnoreKnocked(true);
            else if (json.contains("\"ignoreKnocked\":false")) s.setIgnoreKnocked(false);
            if (json.contains("\"120Fps\":true")) s.set120Fps(true);
            else if (json.contains("\"120Fps\":false")) s.set120Fps(false);
            // Parse numbers
            int aimDist = extractInt(json, "aimDistance");
            if (aimDist > 0) s.setAimDistance(aimDist);
            int aimHit = extractInt(json, "aimHit");
            if (aimHit > 0) s.setAimHit(aimHit);
        } catch (Exception e) {
            Log.e(TAG, "Failed to parse settings JSON", e);
        }
        return s;
    }

    private int extractInt(String json, String key) {
        String search = "\"" + key + "\":";
        int idx = json.indexOf(search);
        if (idx < 0) return -1;
        int start = idx + search.length();
        int end = json.indexOf(',', start);
        if (end < 0) end = json.indexOf('}', start);
        if (end < 0) return -1;
        try {
            return Integer.parseInt(json.substring(start, end).trim());
        } catch (NumberFormatException e) { return -1; }
    }

    private void saveSettings() {
        if (settings == null) return;
        saveSettingsSnapshot(settings.copy());
    }

    private void saveSettingsSnapshot(EspSettings snapshot) {
        File configFile = getConfigFile();
        // Build JSON manually
        String json = "{" +
                "\"line\":" + snapshot.isLine() +
                ",\"health\":" + snapshot.isHealth() +
                ",\"name\":" + snapshot.isName() +
                ",\"box\":" + snapshot.isBox() +
                ",\"distance\":" + snapshot.isDistance() +
                ",\"skeleton\":" + snapshot.isSkeleton() +
                ",\"vehicles\":" + snapshot.isVehicles() +
                ",\"items\":" + snapshot.isItems() +
                ",\"grenade\":" + snapshot.isGrenade() +
                ",\"legitTrack\":" + snapshot.isLegitTrack() +
                ",\"aimbot\":" + snapshot.isAimbot() +
                ",\"timeLimit\":" + snapshot.isTimeLimit() +
                ",\"ipadView\":" + snapshot.isIpadView() +
                ",\"ignoreBot\":" + snapshot.isIgnoreBot() +
                ",\"ignoreKnocked\":" + snapshot.isIgnoreKnocked() +
                ",\"120Fps\":" + snapshot.is120Fps() +
                ",\"aimDistance\":" + snapshot.getAimDistance() +
                ",\"aimHit\":" + snapshot.getAimHit() +
                "}";
        try (FileWriter writer = new FileWriter(configFile)) {
            writer.write(json);
            writer.flush();
            Log.d(TAG, "Settings saved to " + configFile.getAbsolutePath());
        } catch (IOException e) {
            Log.e(TAG, "Failed to save settings", e);
        }
    }

    private File getConfigFile() {
        File dir = getFilesDir();
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, CONFIG_FILE);
    }

    private void persistAndSync() {
        if (settings == null) return;
        final EspSettings snapshot = settings.copy();
        persistExecutor.execute(() -> {
            saveSettingsSnapshot(snapshot);
            if (ipcBridge != null) ipcBridge.sendSettings(snapshot);
        });
    }

    private void startIpcBridge() {
        IpcBridge bridge = new IpcBridge(obj -> {
            lastIpcFrameAtMs = System.currentTimeMillis();
        });
        bridge.start();
        if (settings != null) bridge.sendSettings(settings);
        this.ipcBridge = bridge;
        Log.i(TAG, "startIpcBridge: initial settings queued");
    }

    private void syncTimeFixerVpn() {
        if (settings == null) return;
        if (!settings.isTimeLimit()) {
            FilterVpnController.stop(this);
            return;
        }
        if (FilterVpnController.isPermissionGranted(this)) {
            FilterVpnController.start(this);
        } else {
            settings.setTimeLimit(false);
            saveSettings();
        }
    }

    private void toggleMenu() {
        if (menuFloatingView == null || windowManager == null || menuParams == null) return;
        if (menuFloatingView.getParent() != null) {
            Log.i(TAG, "toggleMenu: closing menu window");
            windowManager.removeView(menuFloatingView);
            if (logoFloatingView != null) logoFloatingView.setVisibility(View.VISIBLE);
            isMenuOpen = false;
        } else {
            Log.i(TAG, "toggleMenu: opening menu window");
            menuParams.flags &= ~WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
            windowManager.addView(menuFloatingView, menuParams);
            if (logoFloatingView != null) logoFloatingView.setVisibility(View.GONE);
            isMenuOpen = true;
        }
    }

    private void switchTab(int tab) {
        if (layout1 != null) layout1.setVisibility(tab == 1 ? View.VISIBLE : View.GONE);
        if (layout2 != null) layout2.setVisibility(tab == 2 ? View.VISIBLE : View.GONE);
        if (layout3 != null) layout3.setVisibility(tab == 3 ? View.VISIBLE : View.GONE);
        if (layout4 != null) layout4.setVisibility(tab == 4 ? View.VISIBLE : View.GONE);
        if (button1 != null) button1.setBackgroundResource(tab == 1 ? R.drawable.hxc_tab_active : R.drawable.hxc_tab_inactive);
        if (button2 != null) button2.setBackgroundResource(tab == 2 ? R.drawable.hxc_tab_active : R.drawable.hxc_tab_inactive);
        if (button3 != null) button3.setBackgroundResource(tab == 3 ? R.drawable.hxc_tab_active : R.drawable.hxc_tab_inactive);
        if (button4 != null) button4.setBackgroundResource(tab == 4 ? R.drawable.hxc_tab_active : R.drawable.hxc_tab_inactive);
        if (img1 != null) img1.setBackgroundResource(tab == 1 ? R.drawable.hxc_icon_bg_active : 0);
        if (img2 != null) img2.setBackgroundResource(tab == 2 ? R.drawable.hxc_icon_bg_active : 0);
        if (img3 != null) img3.setBackgroundResource(tab == 3 ? R.drawable.hxc_icon_bg_active : 0);
        if (img4 != null) img4.setBackgroundResource(tab == 4 ? R.drawable.hxc_icon_bg_active : 0);
        if (img1 != null) img1.setColorFilter(Color.WHITE);
        if (img2 != null) img2.setColorFilter(Color.WHITE);
        if (img3 != null) img3.setColorFilter(Color.WHITE);
        if (img4 != null) img4.setColorFilter(Color.WHITE);
        if (button1 != null) updateTabTextColor(button1, tab == 1);
        if (button2 != null) updateTabTextColor(button2, tab == 2);
        if (button3 != null) updateTabTextColor(button3, tab == 3);
        if (button4 != null) updateTabTextColor(button4, tab == 4);
    }

    private void updateTabTextColor(LinearLayout ll, boolean active) {
        int color = Color.rgb(23, 23, 23);
        for (int i = 0; i < ll.getChildCount(); i++) {
            View child = ll.getChildAt(i);
            if (child instanceof TextView) {
                ((TextView) child).setTextColor(color);
            }
        }
    }

    private void syncCheckboxes() {
        if (settings == null) return;
        if (cbLine != null) cbLine.setChecked(settings.isLine());
        if (cbHealth != null) cbHealth.setChecked(settings.isHealth());
        if (cbName != null) cbName.setChecked(settings.isName());
        if (cbBox != null) cbBox.setChecked(settings.isBox());
        if (cbDistance != null) cbDistance.setChecked(settings.isDistance());
        if (cbSkeleton != null) cbSkeleton.setChecked(settings.isSkeleton());
        if (cbVehicles != null) cbVehicles.setChecked(settings.isVehicles());
        if (cbItems != null) cbItems.setChecked(settings.isItems());
        if (cbGrenade != null) cbGrenade.setChecked(settings.isGrenade());
        if (cbLegitTrack != null) cbLegitTrack.setChecked(settings.isLegitTrack());
        if (cbAimbot != null) cbAimbot.setChecked(settings.isAimbot());
        if (cbTimeLimit != null) cbTimeLimit.setChecked(settings.isTimeLimit());
        if (cbIpadView != null) cbIpadView.setChecked(settings.isIpadView());
        if (cb120Fps != null) cb120Fps.setChecked(settings.is120Fps());
        if (cbSmallCrosshair != null) cbSmallCrosshair.setChecked(false);
        if (cbLessRecoil != null) cbLessRecoil.setChecked(false);
        if (cbFastFire != null) cbFastFire.setChecked(false);
        if (cbInstantHit != null) cbInstantHit.setChecked(false);

        if (sbAimDistance != null) sbAimDistance.setProgress(settings.getAimDistance());
        if (sbAimHit != null) sbAimHit.setProgress(settings.getAimHit());
        if (sbIpadViewRange != null) sbIpadViewRange.setProgress(settings.isIpadViewRange());

        if (tvAimDistance != null) tvAimDistance.setText(String.valueOf(settings.getAimDistance()));
        if (tvAimHit != null) tvAimHit.setText(String.valueOf(settings.getAimHit()));
        if (tvIpadViewRange != null) tvIpadViewRange.setText("120");

        if (tvAimDistanceWarning != null) tvAimDistanceWarning.setVisibility(settings.getAimDistance() > 120 ? View.VISIBLE : View.GONE);
        if (tvAimHitWarning != null) tvAimHitWarning.setVisibility(settings.getAimHit() > 100 ? View.VISIBLE : View.GONE);

        if (tvIgnoreBot != null) {
            tvIgnoreBot.setBackgroundResource(settings.isIgnoreBot() ? R.drawable.hxc_toggle_on : R.drawable.hxc_toggle_off);
            tvIgnoreBot.setText("Ignore Bot");
        }
        if (tvIgnoreKnocked != null) {
            tvIgnoreKnocked.setBackgroundResource(settings.isIgnoreKnocked() ? R.drawable.hxc_toggle_on : R.drawable.hxc_toggle_off);
            tvIgnoreKnocked.setText("Ignore Knocked");
        }
        if (tvSoundEffects != null) {
            tvSoundEffects.setBackgroundResource(settings.isSoundEffectsEnabled() ? R.drawable.hxc_toggle_on : R.drawable.hxc_toggle_off);
            tvSoundEffects.setText("Sound Effects");
        }
    }

    private void showConfirmationPopup(String settingName, int value) {
        if (windowManager == null) return;
        if (popupView != null) {
            try { windowManager.removeView(popupView); } catch (Exception ignored) {}
        }
        popupView = LayoutInflater.from(new ContextThemeWrapper(this, R.style.AppTheme))
                .inflate(R.layout.hxc_popup_confirm, null);
        popupParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
        popupParams.gravity = Gravity.CENTER;

        TextView msg = popupView.findViewById(R.id.hxc_popup_message);
        String text;
        if ("aimDistance".equals(settingName)) {
            text = "Exceeding limit may Flag your id for 7 Day Ban.";
        } else {
            text = "Apply <b>" + settingName + "</b> = " + value + '?';
        }
        msg.setText(Html.fromHtml(text));

        Button confirmBtn = popupView.findViewById(R.id.hxc_popup_confirm);
        Button cancelBtn = popupView.findViewById(R.id.hxc_popup_cancel);
        confirmBtn.setEnabled(false);
        new CountDownTimer(10000, 1000) {
            @Override public void onFinish() { confirmBtn.setEnabled(true); confirmBtn.setText("Confirm"); }
            @Override public void onTick(long millis) { confirmBtn.setText("Confirm (" + (millis / 1000) + ')'); }
        }.start();

        confirmBtn.setOnClickListener(v -> {
            UiEffectHelper.applyClickEffect(v, false);
            if ("aimDistance".equals(settingName)) {
                if (settings != null) { settings.setAimDistanceConfirmed(true); settings.setAimDistance(value); }
            } else if ("aimHit".equals(settingName)) {
                isAimHitConfirmed = true;
                if (settings != null) settings.setAimHit(value);
            }
            persistAndSync();
            gameHandler.postDelayed(() -> {
                try { if (popupView != null) windowManager.removeView(popupView); } catch (Exception ignored) {}
                popupView = null;
            }, 150);
        });

        cancelBtn.setOnClickListener(v -> {
            UiEffectHelper.applyClickEffect(v, false);
            syncCheckboxes();
            gameHandler.postDelayed(() -> {
                try { if (popupView != null) windowManager.removeView(popupView); } catch (Exception ignored) {}
                popupView = null;
            }, 150);
        });

        windowManager.addView(popupView, popupParams);
    }

    private void ensureFloatingAttached() {
        try {
            if (!isMenuOpen) {
                if (logoFloatingView != null && logoFloatingView.getParent() == null) {
                    Log.w(TAG, "ensureFloatingAttached: logo detached, reattaching");
                    windowManager.addView(logoFloatingView, logoParams);
                }
                if (logoFloatingView != null) logoFloatingView.setVisibility(View.VISIBLE);
            } else {
                if (menuFloatingView != null && menuFloatingView.getParent() == null) {
                    Log.w(TAG, "ensureFloatingAttached: menu detached, reattaching");
                    if (menuParams != null) menuParams.flags &= ~WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
                    windowManager.addView(menuFloatingView, menuParams);
                }
                if (logoFloatingView != null) logoFloatingView.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            Log.w(TAG, "Failed to reattach floating view", e);
        }
    }

    private void startVisibilityPoll() {
        gameHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                ensureFloatingAttached();
                gameHandler.postDelayed(this, 5000);
            }
        }, 5000);
    }

    private void teardownFloatingViews() {
        try {
            if (logoFloatingView != null && logoFloatingView.getParent() != null)
                windowManager.removeView(logoFloatingView);
            if (menuFloatingView != null && menuFloatingView.getParent() != null)
                windowManager.removeView(menuFloatingView);
            if (popupView != null && popupView.getParent() != null)
                windowManager.removeView(popupView);
        } catch (Exception ignored) {}
    }

    private int getPxFromDp(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}