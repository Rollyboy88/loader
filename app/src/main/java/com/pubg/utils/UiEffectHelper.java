package com.pubg.utils;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Property;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.EditText;

import androidx.appcompat.widget.AppCompatButton;
import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

public class UiEffectHelper {

    // ---- Public APIs ----

    public static void addTypingSound(EditText editText) {
        if (editText == null) return;
        editText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (count > 0) {
                    SoundEffectManager.playTyping(editText.getContext());
                    editText.performHapticFeedback(3);
                }
            }
        });
    }

    public static void applyClickEffect(View view) {
        applyClickEffect(view, false);
    }

    public static void applyClickEffect(View view, boolean playSound) {
        if (view == null) return;

        // Check for LiquidGlassButton (custom view from original project)
        if (view instanceof LiquidGlassButton) {
            if (playSound) {
                SoundEffectManager.playClick(((LiquidGlassButton) view).getContext());
            }
            ((LiquidGlassButton) view).performClickRipple();
            return;
        }

        if (playSound) {
            SoundEffectManager.playClick(view.getContext());
            view.setHapticFeedbackEnabled(true);
            view.performHapticFeedback(3);
        }

        ObjectAnimator anim = ObjectAnimator.ofPropertyValuesHolder(view,
                PropertyValuesHolder.ofFloat((Property<?, Float>) View.SCALE_X, 1.0f, 0.92f, 1.0f),
                PropertyValuesHolder.ofFloat((Property<?, Float>) View.SCALE_Y, 1.0f, 0.92f, 1.0f)
        );
        anim.setDuration(150);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.start();
    }

    public static void applyPopInAnimation(View view, int startDelay) {
        if (view == null) return;
        view.setScaleX(0.5f);
        view.setScaleY(0.5f);
        view.setAlpha(0.0f);
        view.animate()
                .scaleX(1.0f).scaleY(1.0f).alpha(1.0f)
                .setDuration(500)
                .setStartDelay(startDelay)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    public static void applyLoginSuccessEffect(View view) {
        if (view == null) return;
        SoundEffectManager.playSuccess(view.getContext());
        performSuccessHaptic(view);

        ObjectAnimator anim = ObjectAnimator.ofPropertyValuesHolder(view,
                PropertyValuesHolder.ofFloat((Property<?, Float>) View.SCALE_X, 1.0f, 1.15f, 1.0f),
                PropertyValuesHolder.ofFloat((Property<?, Float>) View.SCALE_Y, 1.0f, 1.15f, 1.0f)
        );
        anim.setDuration(300);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.start();
    }

    public static void applyLiquidGlassTouch(View view) {
        if (view == null || view instanceof LiquidGlassButton) return;

        float density = view.getContext().getResources().getDisplayMetrics().density;
        float dragThreshold = density * 10.0f; // 10dp

        // Spring for Scale Y
        SpringAnimation springScaleY = new SpringAnimation(view, DynamicAnimation.SCALE_Y, 1.0f);
        SpringForce forceY = new SpringForce(1.0f);
        forceY.setStiffness(200f);          // SpringForce.STIFFNESS_LOW
        forceY.setDampingRatio(0.5f);       // SpringForce.DAMPING_RATIO_MEDIUM
        springScaleY.setSpring(forceY);

        // Spring for Scale X
        SpringAnimation springScaleX = new SpringAnimation(view, DynamicAnimation.SCALE_X, 1.0f);
        SpringForce forceX = new SpringForce(1.0f);
        forceX.setStiffness(200f);
        forceX.setDampingRatio(0.5f);
        springScaleX.setSpring(forceX);

        // Spring for Translation Y
        SpringAnimation springTransY = new SpringAnimation(view, DynamicAnimation.TRANSLATION_Y, 0.0f);
        SpringForce forceTrans = new SpringForce(0.0f);
        forceTrans.setStiffness(200f);
        forceTrans.setDampingRatio(0.5f);
        springTransY.setSpring(forceTrans);

        // Mutable state for touch listener
        final float[] touchStartY = {0f};
        final boolean[] isDragging = {false};

        view.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getAction();
                float rawY = event.getRawY();

                switch (action) {
                    case MotionEvent.ACTION_DOWN:
                        springScaleY.cancel();
                        springScaleX.cancel();
                        springTransY.cancel();

                        touchStartY[0] = rawY;
                        isDragging[0] = false;

                        // Quick press animation
                        v.animate()
                                .scaleY(0.93f).scaleX(1.04f)
                                .setDuration(120)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();

                        v.setHapticFeedbackEnabled(true);
                        v.performHapticFeedback(3);
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        float deltaY = rawY - touchStartY[0];
                        if (!isDragging[0] && Math.abs(deltaY) > dragThreshold) {
                            isDragging[0] = true;
                        }

                        if (isDragging[0]) {
                            float height = v.getHeight();
                            if (height < 1.0f) height = 1.0f;

                            float ratio = (deltaY / height) * 0.65f + 1.0f;
                            float scaleY = clamp(ratio, 0.72f, 1.42f);
                            float scaleX = clamp(1.0f / (float) Math.sqrt(scaleY), 0.82f, 1.18f);

                            v.setScaleY(scaleY);
                            v.setScaleX(scaleX);
                            v.setTranslationY(deltaY * 0.15f);
                        }
                        return true;

                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        float endDelta = rawY - touchStartY[0];
                        boolean wasDragging = isDragging[0];

                        if (wasDragging || Math.abs(endDelta) >= dragThreshold) {
                            // Spring back with energy based on drag distance
                            float velocity = endDelta * 8.0f;
                            springScaleY.getSpring().setFinalPosition(1.0f);
                            springScaleX.getSpring().setFinalPosition(1.0f);
                            springTransY.getSpring().setFinalPosition(0.0f);

                            // Apply start velocity
                            springScaleY.setStartVelocity(velocity * 0.01f);
                            springScaleX.setStartVelocity(-velocity * 0.005f);
                            springTransY.setStartVelocity(velocity);

                            springScaleY.start();
                            springScaleX.start();
                            springTransY.start();

                            if (wasDragging) {
                                v.performHapticFeedback(3);
                            }
                        } else {
                            // Small tap - just animate back
                            v.animate()
                                    .scaleY(1.0f).scaleX(1.0f)
                                    .setDuration(180)
                                    .setInterpolator(new OvershootInterpolator(1.8f))
                                    .start();
                        }

                        if (!wasDragging) {
                            v.performClick();
                        }
                        isDragging[0] = false;
                        return true;
                }
                return false;
            }
        });

        // Edge glow pulse (Android 12+ only)
        applyEdgeGlowPulse(view);
    }

    public static void showButtonError(AppCompatButton button, String errorMsg, String originalText) {
        if (button == null) return;
        SoundEffectManager.playError(button.getContext());
        performErrorHaptic(button);

        ObjectAnimator shake = ObjectAnimator.ofFloat(button, "translationX",
                0f, 15f, -15f, 15f, -15f, 8f, -8f, 0f);
        shake.setDuration(400);
        shake.start();

        button.setText(errorMsg);
        button.setTextColor(0xFFFF4444);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            button.setText(originalText);
            button.setTextColor(0xFF8A8A8A);
        }, 2000);
    }

    // ---- Haptic Helpers ----

    public static void performSuccessHaptic(View view) {
        if (view == null) return;
        view.performHapticFeedback(16);
        INSTANCE.vibrateWaveform(view, new long[]{0, 16, 20, 24}, new int[]{0, 55, 0, 90});
    }

    public static void performConfirmHaptic(View view) {
        if (view == null) return;
        view.performHapticFeedback(3);
        INSTANCE.vibrate(view, 18, 70);
    }

    public static void performErrorHaptic(View view) {
        if (view == null) return;
        view.performHapticFeedback(0);
        INSTANCE.vibrateWaveform(view, new long[]{0, 18, 28, 30}, new int[]{0, 85, 0, 115});
    }

    // ---- Private Implementation ----

    private static final UiEffectHelper INSTANCE = new UiEffectHelper();
    private UiEffectHelper() {}

    // -------- Static methods (were instance methods causing errors) --------

    private static void applyEdgeGlowPulse(View view) {
        if (Build.VERSION.SDK_INT < 31) return;

        ValueAnimator glowAnim = ValueAnimator.ofFloat(0.82f, 1.0f);
        glowAnim.setDuration(1800);
        glowAnim.setRepeatCount(ValueAnimator.INFINITE);
        glowAnim.setRepeatMode(ValueAnimator.REVERSE);
        glowAnim.setInterpolator(new DecelerateInterpolator());
        glowAnim.addUpdateListener(animation -> {
            view.setAlpha((Float) animation.getAnimatedValue());
        });

        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) { glowAnim.start(); }
            @Override
            public void onViewDetachedFromWindow(View v) { glowAnim.cancel(); }
        });

        if (view.isAttachedToWindow()) {
            glowAnim.start();
        }
    }

    private void vibrate(View view, int durationMs, int amplitude) {
        Vibrator vibrator = resolveVibrator(view);
        if (vibrator == null || !vibrator.hasVibrator()) return;
        try {
            vibrator.vibrate(VibrationEffect.createOneShot(durationMs, clampAmplitude(amplitude)));
        } catch (Throwable ignored) {}
    }

    private void vibrateWaveform(View view, long[] timings, int[] amplitudes) {
        Vibrator vibrator = resolveVibrator(view);
        if (vibrator == null || !vibrator.hasVibrator()) return;
        try {
            int len = amplitudes.length;
            int[] clamped = new int[len];
            for (int i = 0; i < len; i++) {
                clamped[i] = (amplitudes[i] <= 0) ? 0 : clampAmplitude(amplitudes[i]);
            }
            vibrator.vibrate(VibrationEffect.createWaveform(timings, clamped, -1));
        } catch (Throwable ignored) {}
    }

    private Vibrator resolveVibrator(View view) {
        if (Build.VERSION.SDK_INT >= 31) {
            VibratorManager manager = (VibratorManager) view.getContext().getSystemService(android.content.Context.VIBRATOR_MANAGER_SERVICE);
            if (manager != null) return manager.getDefaultVibrator();
        }
        return (Vibrator) view.getContext().getSystemService(android.content.Context.VIBRATOR_SERVICE);
    }

    private int clampAmplitude(int value) {
        return Math.max(1, Math.min(255, value));
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}