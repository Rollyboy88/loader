package com.pubgm.floating;

import android.app.Service;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.pubgm.R;

/** Standalone overlay demo. The Auto button changes local UI state only. */
public class SafeFloatingMenuService extends Service {
    private WindowManager windowManager;
    private View rootView;
    private WindowManager.LayoutParams params;
    private boolean menuOpen;
    private boolean autoEnabled;

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            nm.createNotificationChannel(new NotificationChannel("safe_float", "Floating menu", NotificationManager.IMPORTANCE_LOW));
            startForeground(2201, new Notification.Builder(this, "safe_float")
                    .setContentTitle("Codexmaster floating menu")
                    .setContentText("Local overlay is active")
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setOngoing(true)
                    .build());
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Allow overlay permission first", Toast.LENGTH_LONG).show();
            stopSelf();
            return;
        }
        rootView = LayoutInflater.from(this).inflate(R.layout.safe_floating_menu, null);
        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 24;
        params.y = 180;
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        windowManager.addView(rootView, params);
        bindViews();
    }

    private void bindViews() {
        View logo = rootView.findViewById(R.id.safe_float_logo);
        LinearLayout panel = rootView.findViewById(R.id.safe_float_panel);
        Button auto = rootView.findViewById(R.id.safe_auto_button);
        TextView status = rootView.findViewById(R.id.safe_status);
        TextView close = rootView.findViewById(R.id.safe_close);

        logo.setOnClickListener(v -> {
            menuOpen = !menuOpen;
            logo.setVisibility(menuOpen ? View.GONE : View.VISIBLE);
            panel.setVisibility(menuOpen ? View.VISIBLE : View.GONE);
        });
        close.setOnClickListener(v -> {
            menuOpen = false;
            panel.setVisibility(View.GONE);
            logo.setVisibility(View.VISIBLE);
        });
        auto.setOnClickListener(v -> {
            autoEnabled = !autoEnabled;
            auto.setText(autoEnabled ? "Auto: ON" : "Auto");
            status.setText(autoEnabled ? "Local Auto state enabled" : "Local Auto state disabled");
            auto.setTextColor(autoEnabled ? Color.BLACK : Color.WHITE);
            auto.setBackground(makeBg(autoEnabled ? Color.parseColor("#00D1FF") : Color.parseColor("#183B56")));
        });
        installDrag(logo);
        installDrag(panel.findViewById(R.id.safe_header));
    }

    private void installDrag(View handle) {
        handle.setOnTouchListener(new View.OnTouchListener() {
            private int downX, downY; private float touchX, touchY; private boolean moved;
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    downX = params.x; downY = params.y; touchX = e.getRawX(); touchY = e.getRawY(); moved = false; return true;
                }
                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    moved = moved || Math.abs(e.getRawX() - touchX) > 8 || Math.abs(e.getRawY() - touchY) > 8;
                    params.x = downX + (int) (e.getRawX() - touchX);
                    params.y = downY + (int) (e.getRawY() - touchY);
                    windowManager.updateViewLayout(rootView, params); return true;
                }
                if (e.getAction() == MotionEvent.ACTION_UP) {
                    if (!moved && handle == rootView.findViewById(R.id.safe_float_logo)) handle.performClick();
                    return true;
                }
                return true;
            }
        });
    }

    private GradientDrawable makeBg(int color) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color); bg.setCornerRadius(18); return bg;
    }

    @Override public void onDestroy() {
        if (windowManager != null && rootView != null) {
            try { windowManager.removeView(rootView); } catch (Exception ignored) { }
        }
        super.onDestroy();
    }
}
