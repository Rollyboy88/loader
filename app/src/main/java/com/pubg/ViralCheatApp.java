package com.pubg;

import android.app.Application;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.util.Log;
import android.widget.Toast;

import com.pubg.utils.Prefs;
import com.pubg.utils.NetworkConnection;
import com.pubg.utils.SoundEffectManager;
import top.niunaijun.blackbox.BlackBoxCore;
import top.niunaijun.blackbox.app.configuration.ClientConfiguration;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

public class ViralCheatApp extends Application {

    private static final String TAG = "ViralCheatApp";
    public static final String TARGET_PKG = "com.pubg.imobile";
    public static final String JNI_AUTH_EXPIRED = "Session Expired. Restart Your Loader.";
    public static final String JNI_AUTH_OK = "AUTH_SUCCESS";
    public static final long JNI_AUTH_WINDOW_MS = 300000;
    public static final String PREF_MUNDO_LOGIN_OK = "mundo_login_ok";

    private static volatile ViralCheatApp gApp;

    private boolean isNetworkConnected;
    private volatile String jniAuthExpiryText = ":NOTLOADED";
    private volatile long jniAuthGrantedAtMs;
    private boolean mundoActivated;

    private native String BoxApp();

    static {
        try { System.loadLibrary("plugin_manager"); }
        catch (Throwable th) { Log.e(TAG, "loadLibrary plugin_manager failed", th); }
    }

    public static ViralCheatApp get() { return gApp; }
    public static ViralCheatApp getGApp() { return gApp; }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        try {
            BlackBoxCore.get().doAttachBaseContext(base, new ClientConfiguration() {
                @Override public String getHostPackageName() { return base.getPackageName(); }
            });
        } catch (Exception e) { e.printStackTrace(); }
        Log.d(TAG, "attachBaseContext: done");
    }

    @Override
    public void onCreate() {
        super.onCreate();
        gApp = this;
        BlackBoxCore.get().doCreate();
        BlackBoxCore.SdkKey("OkAAAAAAAAAAAAN");

        Log.i(TAG, "ViralCheatApp onCreate — SDK=" + Build.VERSION.SDK_INT + " Android=" + Build.VERSION.RELEASE);
        SoundEffectManager.init(this);
        NetworkConnection.registerNetworkCallback(this);

        if (isMundoUnlocked()) {
            Log.d(TAG, "ViralCheatApp: returning user — activating Mundo");
            activateMundoIfNeeded();
        }
    }

    public final synchronized void activateMundoIfNeeded() {
        if (mundoActivated || !isMundoUnlocked()) return;
        try {
            // MetaActivationManager.activateSdk(BoxApp());
            mundoActivated = true;
            Log.i(TAG, "Mundo SDK activated (simulated)");
        } catch (Throwable th) {
            Log.e(TAG, "Mundo activation failed: " + th.getMessage());
        }
    }

    public final boolean isMundoUnlocked() {
        return Prefs.with(this).readBoolean(PREF_MUNDO_LOGIN_OK, false);
    }

    public final void unlockMundoAfterLogin() {
        Prefs.with(this).writeBoolean(PREF_MUNDO_LOGIN_OK, true);
        activateMundoIfNeeded();
        Log.i(TAG, "unlockMundoAfterLogin: Mundo unlocked");
    }

    public final boolean isMundoStatusReady() {
        return isMundoUnlocked(); // && MetaActivationManager.getActivationStatus();
    }

    public final String getMundoStatusText() {
        if (!isMundoUnlocked()) return "Login Required";
        return "Mundo Active";
        // String msg = MetaActivationManager.getActivationMessage();
        // return (msg == null || msg.isEmpty()) ? "Activating..." : msg;
    }

    public final boolean checkRootAccess() {
        if (Process.myUid() == 0) return true;
        String[] paths = System.getenv("PATH").split(":");
        for (String path : paths) {
            if (new File(path, "su").canExecute()) return true;
        }
        return false;
    }

    public final boolean isEngineReady() {
        String[] libs = {"libUE4.so", "libanogs.so", "libtersafe.so", "libtprt.so"};
        try (BufferedReader reader = new BufferedReader(new FileReader("/proc/self/maps"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                for (String lib : libs) {
                    if (line.contains(lib)) return true;
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "isEngineReady: " + e.getMessage());
        }
        return false;
    }

    public final void doExe(String shell) {
        try {
            if (checkRootAccess()) Runtime.getRuntime().exec(new String[]{"su", "-c", shell});
            else Runtime.getRuntime().exec(shell);
        } catch (IOException e) {
            Log.e(TAG, "doExe failed: " + e.getMessage());
        }
    }

    public final void setInternetAvailable(boolean available) { this.isNetworkConnected = available; }
    public final boolean isInternetAvailable() { return this.isNetworkConnected; }

    public final void grantJniAuthSessionNow(String expiryText) {
        this.jniAuthGrantedAtMs = System.currentTimeMillis();
        if (expiryText != null && !expiryText.isEmpty()) this.jniAuthExpiryText = expiryText;
        Log.d(TAG, "grantJniAuthSessionNow: expiry=" + this.jniAuthExpiryText);
    }

    public final boolean isJniAuthWindowActive() {
        long j = this.jniAuthGrantedAtMs;
        return j > 0 && System.currentTimeMillis() - j <= JNI_AUTH_WINDOW_MS;
    }

    public final String getJniAuthMessage() {
        return isJniAuthWindowActive() ? JNI_AUTH_OK : JNI_AUTH_EXPIRED;
    }

    public final void clearJniAuthSession() {
        this.jniAuthGrantedAtMs = 0;
        this.jniAuthExpiryText = ":NOTLOADED";
    }

    public final String getJniAuthExpiryText() { return this.jniAuthExpiryText; }

    public final void toast(CharSequence msg) { Toast.makeText(this, msg, Toast.LENGTH_SHORT).show(); }
    public final void showToastWithImage(int icon, CharSequence msg) { Toast.makeText(this, msg, Toast.LENGTH_SHORT).show(); }

    public void onCreate(String pkg, String processName) {
        if (pkg == null || !TARGET_PKG.equals(pkg)) return;
        if (processName != null && !processName.equals(pkg)) {
            Log.i(TAG, "Mundo: skip non-main process = " + processName);
            return;
        }
        Log.i(TAG, "Mundo: game process detected pkg=" + pkg + " proc=" + processName);
        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!isEngineReady()) {
                    handler.postDelayed(this, 1200);
                    return;
                }
                activateMundoIfNeeded();
                Log.i(TAG, "Game engine ready, Mundo activated.");
            }
        }, 1200);
    }

    public void setMundoStatus(String status, boolean ready) {
        Log.d(TAG, "setMundoStatus: " + status + " ready=" + ready);
    }
}