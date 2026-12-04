package com.pubg.Component;

import android.content.Context;
import android.content.Intent;
import android.net.VpnService;

public class FilterVpnController {

    private FilterVpnController() {}

    public static Intent createPermissionIntent(Context context) {
        return VpnService.prepare(context);
    }

    public static boolean isPermissionGranted(Context context) {
        return VpnService.prepare(context) == null;
    }

    public static void start(Context context) {
        Intent intent = new Intent(context, FilterVpnService.class);
        intent.setAction(FilterVpnService.ACTION_START);
        context.startForegroundService(intent);
    }

    public static void stop(Context context) {
        Intent intent = new Intent(context, FilterVpnService.class);
        intent.setAction(FilterVpnService.ACTION_STOP);
        context.startService(intent);
    }
}