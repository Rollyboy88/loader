package com.pubgm;

import android.app.Application;
import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.color.DynamicColors;
import com.pubgm.utils.FLog;

import org.lsposed.lsparanoid.Obfuscate;

import java.io.File;

import top.niunaijun.blackbox.BlackBoxCore;
import top.niunaijun.blackbox.app.configuration.AppLifecycleCallback;
import top.niunaijun.blackbox.app.configuration.ClientConfiguration;
import top.niunaijun.blackbox.core.NativeCore;

@Obfuscate
public class BoxApplication extends Application {

    public static BoxApplication gApp;

    public static BoxApplication get() {
        return gApp;
    }

    static {
        try {
            System.loadLibrary("NexoraLoader");
        } catch (UnsatisfiedLinkError w) {
            FLog.error("NexoraLoader lib load failed: " + w.getMessage());
        }
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);

        try {
            BlackBoxCore.get().closeCodeInit();
        } catch (Throwable t) {
            Log.w("BoxApp", "closeCodeInit failed: " + t.getMessage());
        }

        try {
            BlackBoxCore.get().onBeforeMainApplicationAttach(this, base);
        } catch (Throwable t) {
            Log.w("BoxApp", "onBeforeMainApplicationAttach failed: " + t.getMessage());
        }

        try {
            BlackBoxCore.get().doAttachBaseContext(base, new ClientConfiguration() {
                @Override
                public String getHostPackageName() {
                    return base.getPackageName();
                }

                @Override
                public boolean isHideRoot() {
                    return true;
                }

                @Override
                public boolean isEnableDaemonService() {
                    return false;
                }

                @Override
                public boolean requestInstallPackage(File file, int userId) {
                    return false;
                }

                @Override
                public String getLogSenderChatId() {
                    return null;
                }
            });
        } catch (Exception e) {
            Log.e("BoxApp", "BlackBox attachBaseContext failed: " + e.getMessage());
        }

        try {
            BlackBoxCore.get().onAfterMainApplicationAttach(this, base);
        } catch (Throwable t) {
            Log.w("BoxApp", "onAfterMainApplicationAttach failed: " + t.getMessage());
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        gApp = this;

        try {
            BlackBoxCore.get().doCreate();
        } catch (Exception e) {
            Log.e("BoxApp", "BlackBox create failed: " + e.getMessage());
        }

        try {
            BlackBoxCore.get().addAppLifecycleCallback(new AppLifecycleCallback() {
                @Override
                public void beforeCreateApplication(String packageName, String processName, Context context, int userId) {
                    try {
                        if (packageName != null) {
                            NativeCore.cacheRealUid(packageName);
                        }
                    } catch (Throwable t) {
                        Log.w("BoxApp", "cacheRealUid failed: " + t.getMessage());
                    }
                }

                @Override
                public void beforeApplicationOnCreate(String packageName, String processName,
                                                       Application application, int userId) {
                    try {
                        if ("com.pubg.imobile".equals(packageName) && "com.pubg.imobile".equals(processName)) {
                            String target = "libbgmi.so";
                            File hostFilesDir = BlackBoxCore.getContext() != null
                                    ? BlackBoxCore.getContext().getFilesDir()
                                    : getFilesDir();
                            File p1 = new File(hostFilesDir, "loader/" + target);
                            if (p1.exists()) {
                                System.load(p1.getAbsolutePath());
                                Log.d("BoxApp", "Loaded " + target + " for BGMI");
                            } else {
                                Log.e("BoxApp", target + " not found at: " + p1.getAbsolutePath());
                            }
                        }
                    } catch (UnsatisfiedLinkError e) {
                        Log.e("BoxApp", "Native lib load failed: " + e.getMessage());
                    } catch (Exception e) {
                        Log.e("BoxApp", "Error in lifecycle callback: " + e.getMessage());
                    }
                }
            });
        } catch (Exception e) {
            Log.e("BoxApp", "addAppLifecycleCallback failed: " + e.getMessage());
        }

        try {
            DynamicColors.applyToActivitiesIfAvailable(this);
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } catch (Exception e) {
            Log.e("BoxApp", "UI config error: " + e.getMessage());
        }
    }

    public void toast(CharSequence msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
