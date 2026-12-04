package com.pubg.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

public class Prefs {
    private SharedPreferences prefs;
    private static Prefs instance;

    private Prefs(Context context) {
        prefs = PreferenceManager.getDefaultSharedPreferences(context);
    }

    public static Prefs with(Context context) {
        if (instance == null) instance = new Prefs(context);
        return instance;
    }

    // ----- Companion (for original syntax) -----
    public static class Companion {
        public static final Companion INSTANCE = new Companion();
        public Prefs with(Context context, boolean force) { return Prefs.with(context); }
        public Prefs with$default(Companion self, Context context, boolean force, int mask, Object obj) {
            return with(context, force);
        }
    }
    public static final Companion Companion = new Companion();

    public String read(String key, String def) { return prefs.getString(key, def); }
    public boolean readBoolean(String key, boolean def) { return prefs.getBoolean(key, def); }
    public void write(String key, String val) { prefs.edit().putString(key, val).apply(); }
    public void writeBoolean(String key, boolean val) { prefs.edit().putBoolean(key, val).apply(); }
}