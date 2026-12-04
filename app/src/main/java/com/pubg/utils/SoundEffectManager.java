package com.pubg.utils;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SoundEffectManager {

    private static final String TAG = "SoundEffectManager";
    private static final String PREF_SFX_ENABLED = "ui_sound_effects_enabled";
    private static final String SOUND_DIR = "ui_sfx";
    private static final int SAMPLE_RATE = 22050;

    private static Context appContext;
    private static boolean initialized;
    private static volatile boolean soundDisabled;
    private static SoundPool soundPool;
    private static boolean generationQueued;

    private static final Object lock = new Object();
    private static final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();
    private static final EnumMap<Effect, Integer> soundIds = new EnumMap<>(Effect.class);
    private static final EnumMap<Effect, String> loadedPaths = new EnumMap<>(Effect.class);
    private static long lastTypingMs = 0;

    // ---- Enum (Inner class) ----
    public enum Effect {
        CLICK("click.wav"),
        SUCCESS("success.wav"),
        ERROR("error.wav"),
        TYPING("typing.wav");

        private final String fileName;
        Effect(String fileName) { this.fileName = fileName; }
        public String getFileName() { return fileName; }
    }

    // ---- Public APIs ----
    public static void init(Context context) {
        if (context == null || soundDisabled) return;
        if (!isMainProcess(context)) {
            soundDisabled = true;
            return;
        }
        synchronized (lock) {
            if (initialized) return;
            appContext = context.getApplicationContext();
            try {
                AudioAttributes attrs = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build();
                soundPool = new SoundPool.Builder()
                        .setAudioAttributes(attrs)
                        .setMaxStreams(4)
                        .build();
                initialized = true;
                ensureGeneratedAsync();
            } catch (Throwable th) {
                Log.w(TAG, "SoundPool init failed — disabling sound", th);
                soundDisabled = true;
                soundPool = null;
            }
        }
    }

    public static boolean isEnabled(Context context) {
        if (context == null) return true;
        return Prefs.with(context).readBoolean(PREF_SFX_ENABLED, true);
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context != null) {
            Prefs.with(context).writeBoolean(PREF_SFX_ENABLED, enabled);
        }
    }

    public static void playClick(Context context) {
        INSTANCE.play(context, Effect.CLICK, false);
    }

    public static void playSuccess(Context context) {
        INSTANCE.play(context, Effect.SUCCESS, true);
    }

    public static void playError(Context context) {
        INSTANCE.play(context, Effect.ERROR, true);
    }

    public static void playTyping(Context context) {
        long now = SystemClock.elapsedRealtime();
        if (now - lastTypingMs < 50) return;
        lastTypingMs = now;
        INSTANCE.play(context, Effect.TYPING, false);
    }

    // ---- Singleton Instance ----
    private static final SoundEffectManager INSTANCE = new SoundEffectManager();
    private SoundEffectManager() {}

    // ---- Core Logic ----
    private void play(Context context, Effect effect, boolean fallback) {
        if (context == null || soundDisabled) return;
        init(context);
        if (soundDisabled || !isEnabled(context)) return;

        Integer soundId;
        SoundPool pool;
        synchronized (lock) {
            soundId = soundIds.get(effect);
            if (soundId == null && fallback) {
                soundId = soundIds.get(Effect.CLICK);
            }
            pool = soundPool;
        }

        if (soundId == null || pool == null) {
            ensureGeneratedAsync();
            return;
        }

        try {
            float vol = getVolume(effect);
            pool.play(soundId, vol, vol, 1, 0, 1.0f);
        } catch (Throwable th) {
            Log.w(TAG, "SoundPool.play failed — disabling sound", th);
            soundDisabled = true;
            releaseQuietly();
        }
    }

    private float getVolume(Effect effect) {
        switch (effect) {
            case CLICK: return 0.2f;
            case SUCCESS: return 0.22f;
            case ERROR: return 0.14f;
            case TYPING: return 0.06f;
            default: return 0.1f;
        }
    }

    // ---- Generation ----
    private static void ensureGeneratedAsync() {
        Context ctx = appContext;
        if (ctx == null) return;
        synchronized (lock) {
            if (generationQueued) return;
            generationQueued = true;
        }
        ioExecutor.execute(() -> generateAllSounds(ctx));
    }

    private static void generateAllSounds(Context context) {
        try {
            File dir = new File(context.getFilesDir(), SOUND_DIR);
            if (!dir.exists() && !dir.mkdirs()) {
                Log.w(TAG, "Unable to create sound directory");
                synchronized (lock) { generationQueued = false; }
                return;
            }

            for (Effect effect : Effect.values()) {
                File file = new File(dir, effect.getFileName());
                try {
                    INSTANCE.synthesizeEffect(effect, file);
                    INSTANCE.loadEffect(effect, file);
                } catch (Throwable th) {
                    Log.w(TAG, "Failed to synthesize " + effect.name(), th);
                }
            }
        } finally {
            synchronized (lock) { generationQueued = false; }
        }
    }

    private void loadEffect(Effect effect, File file) {
        if (soundDisabled || !file.exists()) return;
        String path = file.getAbsolutePath();
        synchronized (lock) {
            if (soundPool == null) return;
            if (path.equals(loadedPaths.get(effect)) && soundIds.containsKey(effect)) return;
            int id = soundPool.load(path, 1);
            soundIds.put(effect, id);
            loadedPaths.put(effect, path);
        }
    }

    // ---- Synthesis ----
    private void synthesizeEffect(Effect effect, File file) {
        float[] samples;
        switch (effect) {
            case CLICK: samples = synthClick(); break;
            case SUCCESS: samples = synthSuccess(); break;
            case ERROR: samples = synthError(); break;
            case TYPING: samples = synthTyping(); break;
            default: throw new RuntimeException("Unknown effect");
        }
        writeWav(file, samples);
    }

    private float[] synthClick() {
        float[] out = new float[2094];
        for (int i = 0; i < 2094; i++) {
            float t = i / 22050.0f;
            float val = (sine(920, t) * 0.16f + sine(680, t) * 0.45f + sine(510, t)) / 1.61f;
            out[i] = lowPass(val, 0, 0.24f) * adsr(i, 2094, 0.003f, 0.02f, 0.22f, 0.03f) * 0.58f;
        }
        for (int i = 1; i < 2094; i++) {
            out[i] = lowPass(out[i], out[i-1], 0.24f) * adsr(i, 2094, 0.003f, 0.02f, 0.22f, 0.03f) * 0.58f;
        }
        return out;
    }

    private float[] synthSuccess() {
        float[] out = new float[3969];
        for (int i = 0; i < 3969; i++) {
            float t = i / 22050.0f;
            float d = (float) i / 3969.0f;
            float val = (sine(780 + d * 180, t) * 0.28f) + (sine(520 + d * 120, t) * 0.72f);
            out[i] = val * adsr(i, 3969, 0.004f, 0.035f, 0.3f, 0.06f) * 0.45f;
        }
        return applyLowPass(out, 0.18f);
    }

    private float[] synthError() {
        float[] out = new float[2646];
        for (int i = 0; i < 2646; i++) {
            float t = i / 22050.0f;
            float d = 1.0f - ((float) i / 2646.0f);
            float val = (sine(240 + d * 50, t) * 0.35f) + (sine(360 + d * 90, t) * 0.65f);
            out[i] = val * adsr(i, 2646, 0.003f, 0.025f, 0.18f, 0.04f) * 0.38f;
        }
        return applyLowPass(out, 0.16f);
    }

    private float[] synthTyping() {
        float[] out = new float[1102];
        for (int i = 0; i < 1102; i++) {
            float t = i / 22050.0f;
            float val = (sine(980, t) * 0.25f) + (sine(740, t) * 0.75f);
            out[i] = val * adsr(i, 1102, 0.0015f, 0.01f, 0.12f, 0.02f) * 0.26f;
        }
        return applyLowPass(out, 0.14f);
    }

    // ---- DSP Helpers ----
    private float sine(float freq, float time) {
        return (float) Math.sin(2.0 * Math.PI * freq * time);
    }

    private float adsr(int i, int total, float attack, float decay, float sustain, float release) {
        int a = Math.max(1, (int)(attack * SAMPLE_RATE));
        int d = Math.max(1, (int)(decay * SAMPLE_RATE));
        int r = Math.max(1, (int)(release * SAMPLE_RATE));
        int s = total - r;
        if (s < a + d) s = a + d;
        if (i < a) return (float) i / a;
        if (i < a + d) return 1.0f + ((float)(i - a) / d) * (sustain - 1.0f);
        if (i < s) return sustain;
        return sustain * (1.0f - ((float)(i - s) / (total - s)));
    }

    private float lowPass(float current, float prev, float alpha) {
        return (current - prev) * alpha + prev;
    }

    private float[] applyLowPass(float[] data, float alpha) {
        for (int i = 1; i < data.length; i++) {
            data[i] = lowPass(data[i], data[i-1], alpha);
        }
        return data;
    }

    // ---- WAV Writer ----
    private void writeWav(File file, float[] samples) {
        try {
            if (file.getParentFile() != null) file.getParentFile().mkdirs();
            int dataLen = samples.length * 2;
            int totalLen = dataLen + 36;
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write("RIFF".getBytes(StandardCharsets.US_ASCII));
                writeIntLE(fos, totalLen);
                fos.write("WAVE".getBytes(StandardCharsets.US_ASCII));
                fos.write("fmt ".getBytes(StandardCharsets.US_ASCII));
                writeIntLE(fos, 16);
                writeShortLE(fos, 1);
                writeShortLE(fos, 1);
                writeIntLE(fos, SAMPLE_RATE);
                writeIntLE(fos, 44100);
                writeShortLE(fos, 2);
                writeShortLE(fos, 16);
                fos.write("data".getBytes(StandardCharsets.US_ASCII));
                writeIntLE(fos, dataLen);
                for (float s : samples) {
                    short val = (short) (Math.max(-1f, Math.min(1f, s)) * 32767f);
                    fos.write(val & 0xFF);
                    fos.write((val >> 8) & 0xFF);
                }
                fos.flush();
            }
        } catch (IOException e) {
            Log.e(TAG, "Write WAV failed: " + e.getMessage());
        }
    }

    private void writeIntLE(FileOutputStream fos, int val) throws IOException {
        fos.write(val & 0xFF);
        fos.write((val >> 8) & 0xFF);
        fos.write((val >> 16) & 0xFF);
        fos.write((val >> 24) & 0xFF);
    }

    private void writeShortLE(FileOutputStream fos, int val) throws IOException {
        fos.write(val & 0xFF);
        fos.write((val >> 8) & 0xFF);
    }

    // ---- Process Check ----
    private static boolean isMainProcess(Context context) {
        String pkg = context.getPackageName();
        String processName = null;
        if (Build.VERSION.SDK_INT >= 28) {
            processName = android.os.Process.myProcessName();
        } else {
            try (BufferedReader br = new BufferedReader(new FileReader("/proc/self/cmdline"))) {
                processName = br.readLine();
                if (processName != null) {
                    processName = processName.replace("\0", "");
                }
            } catch (Exception ignored) {}
        }
        return processName == null || processName.equals(pkg);
    }

    private void releaseQuietly() {
        synchronized (lock) {
            try { if (soundPool != null) soundPool.release(); } catch (Throwable ignored) {}
            soundPool = null;
            soundIds.clear();
            loadedPaths.clear();
            initialized = false;
        }
    }
}