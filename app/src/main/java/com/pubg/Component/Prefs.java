package com.pubg.Component;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Set;

public class Prefs {

    private static final String LENGTH = "_length";
    private static Prefs instance;
    private final SharedPreferences sharedPreferences;

    // -------- Private constructors --------
    private Prefs(Context context, String preferencesName) {
        if (preferencesName != null) {
            this.sharedPreferences = context.getApplicationContext()
                    .getSharedPreferences(preferencesName, Context.MODE_PRIVATE);
        } else {
            this.sharedPreferences = context.getApplicationContext()
                    .getSharedPreferences(context.getPackageName() + "_preferences", Context.MODE_PRIVATE);
        }
    }

    // -------- Static factory methods (singleton) --------
    public static Prefs with(Context context) {
        return with(context, false);
    }

    public static Prefs with(Context context, boolean forceNewInstance) {
        if (forceNewInstance || instance == null) {
            instance = new Prefs(context, null);
        }
        return instance;
    }

    public static Prefs with(Context context, String preferencesName) {
        return with(context, preferencesName, false);
    }

    public static Prefs with(Context context, String preferencesName, boolean forceNewInstance) {
        if (forceNewInstance || instance == null) {
            instance = new Prefs(context, preferencesName);
        }
        return instance;
    }

    // -------- Companion class (for compatibility) --------
    public static class Companion {
        private static final Companion INSTANCE = new Companion();

        private Companion() {}

        public Prefs with(Context context, boolean useDefault) {
            return Prefs.with(context, useDefault);
        }

        public Prefs with(Context context, String name, boolean useDefault) {
            return Prefs.with(context, name, useDefault);
        }

        public Prefs with$default(Companion self, Context context, boolean useDefault, int mask, Object obj) {
            return Prefs.with(context, useDefault);
        }

        public Prefs with$default(Companion self, Context context, String name, boolean useDefault, int mask, Object obj) {
            return Prefs.with(context, name, useDefault);
        }
    }

    public static final Companion Companion = new Companion();

    // -------- Read methods --------
    public String read(String key, String defaultValue) {
        String value = sharedPreferences.getString(key, defaultValue);
        return value != null ? value : defaultValue;
    }

    public boolean readBoolean(String key, boolean defaultValue) {
        return sharedPreferences.getBoolean(key, defaultValue);
    }

    public int readInt(String key, int defaultValue) {
        return sharedPreferences.getInt(key, defaultValue);
    }

    public long readLong(String key, long defaultValue) {
        return sharedPreferences.getLong(key, defaultValue);
    }

    public float readFloat(String key, float defaultValue) {
        return sharedPreferences.getFloat(key, defaultValue);
    }

    public double readDouble(String key, double defaultValue) {
        if (!contains(key)) return defaultValue;
        return Double.longBitsToDouble(readLong(key, 0L));
    }

    public Set<String> getStringSet(String key, Set<String> defaultValue) {
        Set<String> value = sharedPreferences.getStringSet(key, defaultValue);
        return value != null ? value : defaultValue;
    }

    // -------- Write methods --------
    public void write(String key, String value) {
        sharedPreferences.edit().putString(key, value).apply();
    }

    public void writeBoolean(String key, boolean value) {
        sharedPreferences.edit().putBoolean(key, value).apply();
    }

    public void writeInt(String key, int value) {
        sharedPreferences.edit().putInt(key, value).apply();
    }

    public void writeLong(String key, long value) {
        sharedPreferences.edit().putLong(key, value).apply();
    }

    public void writeFloat(String key, float value) {
        sharedPreferences.edit().putFloat(key, value).apply();
    }

    public void writeDouble(String key, double value) {
        writeLong(key, Double.doubleToRawLongBits(value));
    }

    public void putStringSet(String key, Set<String> value) {
        sharedPreferences.edit().putStringSet(key, value).apply();
    }

    // -------- Utility methods --------
    public boolean contains(String key) {
        return sharedPreferences.contains(key);
    }

    public void remove(String key) {
        // Handle StringSet cleanup (compatibility for older Android)
        String lengthKey = key + LENGTH;
        if (contains(lengthKey)) {
            int length = readInt(lengthKey, -1);
            if (length >= 0) {
                sharedPreferences.edit().remove(lengthKey).apply();
                for (int i = 0; i < length; i++) {
                    sharedPreferences.edit().remove(key + '[' + i + ']').apply();
                }
            }
        }
        sharedPreferences.edit().remove(key).apply();
    }

    public void clear() {
        sharedPreferences.edit().clear().apply();
    }

    // -------- Default read methods (for original decompiled compatibility) --------
    public static String read$default(Prefs prefs, String key, String def, int mask, Object obj) {
        if ((mask & 2) != 0) def = "";
        return prefs.read(key, def);
    }

    public static boolean readBoolean$default(Prefs prefs, String key, boolean def, int mask, Object obj) {
        if ((mask & 2) != 0) def = false;
        return prefs.readBoolean(key, def);
    }

    public static int readInt$default(Prefs prefs, String key, int def, int mask, Object obj) {
        if ((mask & 2) != 0) def = -1;
        return prefs.readInt(key, def);
    }

    public static long readLong$default(Prefs prefs, String key, long def, int mask, Object obj) {
        if ((mask & 2) != 0) def = -1L;
        return prefs.readLong(key, def);
    }

    public static float readFloat$default(Prefs prefs, String key, float def, int mask, Object obj) {
        if ((mask & 2) != 0) def = -1.0f;
        return prefs.readFloat(key, def);
    }

    public static double readDouble$default(Prefs prefs, String key, double def, int mask, Object obj) {
        if ((mask & 2) != 0) def = -1.0;
        return prefs.readDouble(key, def);
    }
}