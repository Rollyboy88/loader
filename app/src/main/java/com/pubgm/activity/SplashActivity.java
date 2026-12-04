package com.pubgm.activity;

import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.media.AudioAttributes;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.VideoView;
import android.net.Uri;

import com.pubgm.R;
import com.pubgm.utils.ActivityCompat;
import com.pubgm.utils.FLog;
import org.lsposed.lsparanoid.Obfuscate;
import java.util.Locale;

@Obfuscate
public class SplashActivity extends ActivityCompat {
    private ProgressBar progressIndicator;
    private TextView loadingPercent;
    private View dot1, dot2, dot3;
    private Handler loadingHandler;
    private Runnable loadingRunnable;
    private boolean isActivityDestroyed = false;
    private TextToSpeech textToSpeech;
    private VideoView splashVideo;
    private boolean openedLogin = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_splash);
            initializeViews();
            splashVideo = findViewById(R.id.splashVideo);
            splashVideo.setVideoURI(Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.splash_video));
            splashVideo.setOnCompletionListener(mp -> goToLogin());
            splashVideo.setOnErrorListener((mp, what, extra) -> { goToLogin(); return true; });
            splashVideo.start();
            hideSystemUI();
            speakWelcome();
            startLoadingProcess();
        } catch (Exception e) {
            FLog.error("Splash initialization failed: " + e.getMessage());
            LoginActivity.goLogin(this);
            finish();
        }
    }

    private void initializeViews() {
        progressIndicator = findViewById(R.id.animationView);
        loadingPercent = findViewById(R.id.loadingPercent);
        dot1 = findViewById(R.id.dot1);
        dot2 = findViewById(R.id.dot2);
        dot3 = findViewById(R.id.dot3);
    }

    private void speakWelcome() {
        textToSpeech = new TextToSpeech(getApplicationContext(), status -> {
            if (status == TextToSpeech.SUCCESS && !isActivityDestroyed) {
                int result = textToSpeech.setLanguage(Locale.ENGLISH);
                if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                    textToSpeech.setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build());
                    textToSpeech.setSpeechRate(0.92f);
                    textToSpeech.speak("Welcome to Codexmaster", TextToSpeech.QUEUE_FLUSH, null, "codexmaster_welcome_ready");
                }
            }
        });
    }

    private void startLoadingProcess() {
        loadingHandler = new Handler(Looper.getMainLooper());
        // The supplied splash video is exactly 10 seconds; keep progress and navigation in sync with it.
        final long stepDelay = 100L;
        loadingRunnable = new Runnable() {
            int percent = 1;
            @Override public void run() {
                if (isActivityDestroyed || isFinishing()) return;
                if (progressIndicator != null) progressIndicator.setProgress(percent);
                if (loadingPercent != null) loadingPercent.setText(percent + "%");
                if (percent < 100) {
                    percent++;
                    loadingHandler.postDelayed(this, stepDelay);
                } else {
                    loadingHandler.postDelayed(() -> {
                        if (!isActivityDestroyed && !isFinishing()) {
                            goToLogin();
                        }
                    }, 200L);
                }
            }
        };
        loadingHandler.post(loadingRunnable);
    }

    private void goToLogin() {
        if (openedLogin || isActivityDestroyed || isFinishing()) return;
        openedLogin = true;
        if (loadingHandler != null && loadingRunnable != null) loadingHandler.removeCallbacks(loadingRunnable);
        LoginActivity.goLogin(SplashActivity.this);
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override protected void onDestroy() {
        isActivityDestroyed = true;
        if (loadingHandler != null && loadingRunnable != null) loadingHandler.removeCallbacks(loadingRunnable);
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
            textToSpeech = null;
        }
        super.onDestroy();
    }

    @Override public void onBackPressed() { }

    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && !isActivityDestroyed) hideSystemUI();
    }

    private void hideSystemUI() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowInsetsController controller = getWindow().getInsetsController();
                if (controller != null) {
                    controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                    controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                }
            } else {
                getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN);
            }
        } catch (Exception e) { FLog.error("hideSystemUI error: " + e.getMessage()); }
    }
}
