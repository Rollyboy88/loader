package com.pubg.utils;

public final class FLog {
    public static final FLog INSTANCE = new FLog();
    private static final String simpleName = "FLog";
    private static final String TAG = "FLog";

    private FLog() {
    }

    public final void debug(String str) {
    }

    public final void error(String str) {
    }

    public final String getSimpleName() {
        return simpleName;
    }

    public final String getTAG() {
        return TAG;
    }

    public final void info(String str) {
    }

    public final void warning(String str) {
    }
}
