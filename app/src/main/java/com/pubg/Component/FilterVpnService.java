package com.pubg.Component;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.VpnService;
import android.os.Build;
import android.os.IBinder;
import android.os.ParcelFileDescriptor;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.pubg.R;
import com.pubg.ViralCheatApp;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

public class FilterVpnService extends VpnService {

    public static final String ACTION_START = "com.pubg.action.START_FILTER_VPN";
    public static final String ACTION_STOP = "com.pubg.action.STOP_FILTER_VPN";

    private static final String TAG = "FilterVpnService";
    private static final String CHANNEL_ID = "filter_vpn_service";
    private static final int NOTIFICATION_ID = 2007;

    private ParcelFileDescriptor vpnInterface;
    private Thread drainThread;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = (intent != null) ? intent.getAction() : ACTION_START;
        if (action == null) action = ACTION_START;

        if (ACTION_STOP.equals(action)) {
            stopVpn();
            stopSelf();
            return START_NOT_STICKY;
        }

        startForeground(NOTIFICATION_ID, buildNotification());
        startVpn();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        stopVpn();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return super.onBind(intent);
    }

    private void startVpn() {
        stopVpn();

        // Get allowed packages from ViralCheatApp or Config
        Set<String> allowedPackages = readProtectedPackages();
        if (allowedPackages.isEmpty()) {
            Log.w(TAG, "No protected packages, stopping service");
            stopSelf();
            return;
        }

        // Correct: use no-arg Builder
        VpnService.Builder builder = new VpnService.Builder();
        builder.setSession("TRX PREMIUM Filter Firewall")
                .setBlocking(true)
                .setMtu(1500)
                .addAddress("10.23.0.1", 32)
                .addDnsServer("1.1.1.1")
                .addRoute("0.0.0.0", 0)
                .addRoute("::", 0);

        for (String pkg : allowedPackages) {
            try {
                builder.addAllowedApplication(pkg);
            } catch (PackageManager.NameNotFoundException ignored) {
                Log.d(TAG, "Package not found: " + pkg);
            }
        }

        try {
            vpnInterface = builder.establish();
            if (vpnInterface == null) {
                Log.e(TAG, "VPN interface establishment failed");
                stopSelf();
                return;
            }

            drainThread = new Thread(this::drainPackets, "FilterVpn-Drain");
            drainThread.start();

        } catch (Exception e) {
            Log.e(TAG, "VPN start error: " + e.getMessage());
            stopSelf();
        }
    }

    private void stopVpn() {
        if (drainThread != null) {
            drainThread.interrupt();
            drainThread = null;
        }
        if (vpnInterface != null) {
            try {
                vpnInterface.close();
            } catch (IOException ignored) {}
            vpnInterface = null;
        }
        stopForeground(true);
    }

    private void drainPackets() {
        if (vpnInterface == null) return;
        byte[] buffer = new byte[32767];
        try (FileInputStream in = new FileInputStream(vpnInterface.getFileDescriptor())) {
            while (!Thread.currentThread().isInterrupted()) {
                int len = in.read(buffer);
                if (len < 0) break;
            }
        } catch (IOException ignored) {}
    }

    private Notification buildNotification() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                    "Filter VPN", NotificationManager.IMPORTANCE_LOW);
            nm.createNotificationChannel(channel);
        }

        Intent intent = new Intent(this, FilterVpnController.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher)
                .setContentTitle("TRX PREMIUM Filter")
                .setContentText("6H Time Fixer firewall active")
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }

    // ---- Simple package list from ViralCheatApp's TARGET_PKG ----
    private Set<String> readProtectedPackages() {
        Set<String> packages = new LinkedHashSet<>();
        String target = ViralCheatApp.TARGET_PKG;
        packages.add(target);
        // You can add more packages like Facebook
        packages.add("com.facebook.katana");
        return packages;
    }
}