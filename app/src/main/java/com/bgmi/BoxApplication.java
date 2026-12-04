package com.bgmi;

import android.app.Application;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.util.Log;

import com.bgmi.utils.Prefs;

import java.io.File;

import top.niunaijun.blackbox.BlackBoxCore;
import top.niunaijun.blackbox.app.configuration.AppLifecycleCallback;
import top.niunaijun.blackbox.app.configuration.ClientConfiguration;
import top.niunaijun.blackbox.core.NativeCore;

public class BoxApplication extends Application {

    static {
        System.loadLibrary("PRIVATE_SRC_FILES");
    }

    public static native String getSdkKey();
    private static final String TAG = "BoxApplication";

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        Log.d(TAG, "BoxApplication attachBaseContext started");
        new Prefs(base);

        try {
            BlackBoxCore.get().closeCodeInit();
        } catch (Throwable t) {
            Log.w(TAG, "closeCodeInit error", t);
        }

        try {
            BlackBoxCore.get().onBeforeMainApplicationAttach(this, base);
        } catch (Throwable t) {
            Log.w(TAG, "onBeforeMainApplicationAttach error", t);
        }

        try {
            Log.d(TAG, "Initializing BlackBoxCore...");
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
            Log.d(TAG, "BlackBoxCore initialization completed");
            checkAppName(base);
            Log.d(TAG, "App name check completed");
        } catch (Exception e) {
            Log.e(TAG, "Error in attachBaseContext", e);
        }

        try {
            BlackBoxCore.get().onAfterMainApplicationAttach(this, base);
        } catch (Throwable t) {
            Log.w(TAG, "onAfterMainApplicationAttach error", t);
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        BlackBoxCore.get().doCreate();
        BlackBoxCore.get().addAppLifecycleCallback(new AppLifecycleCallback() {
            @Override
            public void beforeCreateApplication(String packageName, String processName, Context context, int userId) {
                try {
                    if (packageName != null) {
                        NativeCore.cacheRealUid(packageName);
                    }
                    if ("com.pubg.imobile".equals(packageName)) {
                        File hostFilesDir = BlackBoxCore.getContext().getFilesDir();
                        File libFile = new File(hostFilesDir, "loader/libbgmi.so");
                        if (libFile.exists()) {
                            System.load(libFile.getAbsolutePath());
                            Log.d(TAG, "Loaded libbgmi.so from " + libFile.getAbsolutePath());
                        } else {
                            Log.w(TAG, "libbgmi.so not found at " + libFile.getAbsolutePath());
                        }
                    }
                } catch (Throwable t) {
                    Log.e(TAG, "Error in beforeCreateApplication", t);
                }
            }

            @Override
            public void beforeApplicationOnCreate(String packageName, String processName, Application application, int userId) {
                // Handle before application onCreate
            }

            @Override
            public void afterApplicationOnCreate(String packageName, String processName, Application application, int userId) {
                // Handle after application onCreate
            }
        });
    }

    private void checkAppName(Context context) {
        String expectedAppName = "Codexmaster";
        try {
            ApplicationInfo appInfo = context.getPackageManager().getApplicationInfo(context.getPackageName(), 0);
            String appName = context.getPackageManager().getApplicationLabel(appInfo).toString();

            if (!expectedAppName.equals(appName)) {
                Log.e(TAG, "App name tampered! Expected: " + expectedAppName + ", Found: " + appName);
                throw new SecurityException("App name has been tampered! Expected: " + expectedAppName + ", Found: " + appName);
            }
        } catch (PackageManager.NameNotFoundException e) {
            throw new RuntimeException("Failed to verify app name", e);
        }
    }
}
