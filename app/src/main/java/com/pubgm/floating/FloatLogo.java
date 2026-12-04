package com.pubgm.floating;

import android.annotation.SuppressLint;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.SwitchCompat;

import com.pubgm.R;
import com.pubgm.utils.Animations;
import com.pubgm.utils.FLog;
import com.pubgm.utils.FPrefs;

import static java.lang.System.exit;

public class FloatLogo extends Service implements View.OnClickListener {

    private WindowManager mWindowManager;
    private View mFloatingView;
    private View espView, logoView;
    private boolean isDragging = false;

    private Handler colorHandler = new Handler(Looper.getMainLooper());
    private Runnable colorRunnable;
    private int currentColorIndex = 0;
    private boolean isColorAnimating = false;

    private int[] colorPalette = {
        Color.parseColor("#C9A84C"),
        Color.parseColor("#FF4444"),
        Color.parseColor("#4CAF50"),
        Color.parseColor("#2196F3"),
        Color.parseColor("#FF9800"),
        Color.parseColor("#9C27B0"),
        Color.parseColor("#00BCD4"),
        Color.parseColor("#E91E63"),
        Color.parseColor("#FFEB3B"),
        Color.parseColor("#FFFFFF"),
    };

    static {
        try {
            System.loadLibrary("NexoraLoader");
        } catch (UnsatisfiedLinkError w) {
            FLog.error(w.getMessage());
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    public FPrefs getPref() {
        return FPrefs.with(this);
    }

    @SuppressLint("CutPasteId")
    @Override
    public void onCreate() {
        super.onCreate();
        try {
            createOver();
            logoView = mFloatingView.findViewById(R.id.relativeLayoutParent);
            if (logoView != null) logoView.setVisibility(View.GONE);
            espView = mFloatingView.findViewById(R.id.espView);
            Init();
            startAutoColorCycle();
            Toast.makeText(this, "⚡ Floating Started", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            FLog.error("FloatLogo onCreate error: " + e.getMessage());
            stopSelf();
        }
    }

    private native void setAimCircleColor(int color);
    private native void setFeature(String name, boolean active);
    private native void setRange(int value);
    private native void setWideView(int value);
    private native void setRecoil(int value);
    private native void setDistance(int value);

    @SuppressLint("InflateParams")
    void createOver() {
        try {
            mFloatingView = LayoutInflater.from(this).inflate(R.layout.float_logo, null);

            int LAYOUT_FLAG;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
            } else {
                LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_PHONE;
            }

            final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                1, 1,
                LAYOUT_FLAG,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.RGBA_8888
            );

            mWindowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
            mWindowManager.addView(mFloatingView, params);

            TextView closeBtn = mFloatingView.findViewById(R.id.closeBtn);
            if (closeBtn != null) {
                closeBtn.setOnClickListener(v -> {
                    if (espView != null) espView.setVisibility(View.GONE);
                    params.width = 1;
                    params.height = 1;
                    mWindowManager.updateViewLayout(mFloatingView, params);
                });
            }

            setupTabButtons();

        } catch (Exception e) {
            FLog.error("createOver error: " + e.getMessage());
            stopSelf();
        }
    }

    private void setupTabButtons() {
        try {
            final LinearLayout players = mFloatingView.findViewById(R.id.players);
            final LinearLayout aimbots = mFloatingView.findViewById(R.id.aimbots);
            final LinearLayout memory = mFloatingView.findViewById(R.id.memory);
            final TextView playerBtn = mFloatingView.findViewById(R.id.playerBtn);
            final TextView aimbotBtn = mFloatingView.findViewById(R.id.aimbotBtn);
            final TextView otherBtn = mFloatingView.findViewById(R.id.otherBtn);

            playerBtn.setOnClickListener(v -> {
                players.setVisibility(View.VISIBLE);
                aimbots.setVisibility(View.GONE);
                memory.setVisibility(View.GONE);
            });

            aimbotBtn.setOnClickListener(v -> {
                players.setVisibility(View.GONE);
                aimbots.setVisibility(View.VISIBLE);
                memory.setVisibility(View.GONE);
            });

            otherBtn.setOnClickListener(v -> {
                players.setVisibility(View.GONE);
                aimbots.setVisibility(View.GONE);
                memory.setVisibility(View.VISIBLE);
            });

        } catch (Exception e) {}
    }

    private void Init() {
        // Setup all switches and seekbars here to prevent null pointers
        try {
            setupSwitch(R.id.isBox, "isBox");
            setupSwitch(R.id.isLine, "isLine");
            setupSwitch(R.id.isDist, "isDist");
            setupSwitch(R.id.isHealth, "isHealth");
            setupSwitch(R.id.isName, "isName");
            setupSwitch(R.id.isHead, "isHead");
            setupSwitch(R.id.is360Alert, "is360Alert");
            setupSwitch(R.id.isSkeleton, "isSkeleton");
            setupSwitch(R.id.isGrenadeWarning, "isGrenadeWarning");
            setupSwitch(R.id.isPlayerWeapon, "isPlayerWeapon");
            setupSwitch(R.id.isLootItems, "isLootItems");
            setupSwitch(R.id.isPlayerNation, "isPlayerNation");
            setupSwitch(R.id.isPlayerTeamID, "isPlayerTeamID");
            setupSwitch(R.id.isVehicles, "isVehicles");
            setupSwitch(R.id.isHideBot, "isHideBot");
            setupSwitch(R.id.isItems, "isItems");

            setupSwitch(R.id.aimbot_switch, "aimbot_switch");
            setupSwitch(R.id.bullet_track_switch, "bullet_track_switch");

            setupSeekBar(R.id.range, 0, 300, "range");
            setupSeekBar(R.id.wideview, 0, 120, "wideview");
            setupSeekBar(R.id.AimRecoilCompe, 0, 100, "recoil");
            setupSeekBar(R.id.distances, 0, 400, "distances");
        } catch (Exception e) {}
    }

    private void setupSwitch(int id, String name) {
        SwitchCompat sw = mFloatingView.findViewById(id);
        if (sw != null) {
            sw.setOnCheckedChangeListener((buttonView, isChecked) -> setFeature(name, isChecked));
        }
    }

    private void setupSeekBar(int id, int min, int max, String type) {
        SeekBar sb = mFloatingView.findViewById(id);
        if (sb != null) {
            sb.setMax(max);
            sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (type.equals("range")) setRange(progress);
                    else if (type.equals("wideview")) setWideView(progress);
                    else if (type.equals("recoil")) setRecoil(progress);
                    else if (type.equals("distances")) setDistance(progress);
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {}
            });
        }
    }

    private void startAutoColorCycle() {
        if (isColorAnimating) return;
        isColorAnimating = true;
        colorRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isColorAnimating) return;
                int color = colorPalette[currentColorIndex % colorPalette.length];
                currentColorIndex++;
                setAimCircleColor(color);
                colorHandler.postDelayed(this, 2000);
            }
        };
        colorHandler.post(colorRunnable);
    }

    @Override
    public void onClick(View v) {}

    @Override
    public void onDestroy() {
        super.onDestroy();
        isColorAnimating = false;
        colorHandler.removeCallbacks(colorRunnable);
        if (mFloatingView != null) mWindowManager.removeView(mFloatingView);
    }

    private class SingleTapConfirm extends GestureDetector.SimpleOnGestureListener {
        @Override
        public boolean onSingleTapUp(MotionEvent e) {
            return true;
        }
    }
}
