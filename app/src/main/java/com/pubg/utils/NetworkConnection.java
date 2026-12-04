package com.pubg.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.util.Log;

import com.pubg.ViralCheatApp;

public class NetworkConnection {

    private static final String TAG = "NetworkConnection";

    private NetworkConnection() {}

    public static void registerNetworkCallback(Context context) {
        if (context == null) return;
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null) {
                cm.registerDefaultNetworkCallback(new ConnectivityManager.NetworkCallback() {
                    @Override
                    public void onAvailable(Network network) {
                        super.onAvailable(network);
                        ViralCheatApp app = ViralCheatApp.getGApp();
                        if (app != null) {
                            app.setInternetAvailable(true);
                            Log.d(TAG, "Network available");
                        }
                    }
                    @Override
                    public void onLost(Network network) {
                        super.onLost(network);
                        ViralCheatApp app = ViralCheatApp.getGApp();
                        if (app != null) {
                            app.setInternetAvailable(false);
                            Log.d(TAG, "Network lost");
                        }
                    }
                });
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to register network callback: " + e.getMessage());
        }
        // initial state
        ViralCheatApp app = ViralCheatApp.getGApp();
        if (app != null) app.setInternetAvailable(false);
    }
}