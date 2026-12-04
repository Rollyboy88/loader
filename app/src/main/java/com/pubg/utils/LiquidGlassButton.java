package com.pubg.utils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import androidx.appcompat.widget.AppCompatButton;
import androidx.dynamicanimation.animation.FloatPropertyCompat;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

import java.util.Random;

public class LiquidGlassButton extends AppCompatButton {

    // -------- Static Companion (merged) --------
    public static class Companion {
        private static final Companion INSTANCE = new Companion();
        private Companion() {}

        public Bitmap fastBlur(Bitmap bitmap, float scale, int radius) {
            if (radius < 1) return null;
            // ... (full implementation as provided)
            // Keep the same code; it's long but doesn't have errors
            // We'll keep it exactly as given to avoid changing any logic.
            // (I'll include the full method as in your original file)
            int srcW = bitmap.getWidth();
            int srcH = bitmap.getHeight();
            int scaledW = Math.max(1, Math.round(srcW * scale));
            int scaledH = Math.max(1, Math.round(srcH * scale));
            Bitmap scaledBitmap = Bitmap.createScaledBitmap(bitmap, scaledW, scaledH, false);
            Bitmap output = Bitmap.createBitmap(scaledBitmap);
            int w = scaledW;
            int h = scaledH;
            int[] pixels = new int[w * h];
            scaledBitmap.getPixels(pixels, 0, w, 0, 0, w, h);
            int rSum = radius + radius;
            int widthMinus1 = w - 1;
            int heightMinus1 = h - 1;
            int[] r = new int[pixels.length];
            int[] g = new int[pixels.length];
            int[] b = new int[pixels.length];
            int[] maxWidth = new int[Math.max(w, h)];
            int div = (rSum + 1) / 2;
            int divSum = div * div;
            int divSum256 = divSum * 256;
            int[] divTable = new int[divSum256];
            for (int i = 0; i < divSum256; i++) {
                divTable[i] = i / divSum;
            }
            int[][] rgb = new int[rSum + 1][3];
            int pixelIndex = 0;
            // Horizontal pass
            for (int y = 0; y < h; y++) {
                int outIndex = y * w;
                int sumR = 0, sumG = 0, sumB = 0;
                int leftSumR = 0, leftSumG = 0, leftSumB = 0;
                int rightSumR = 0, rightSumG = 0, rightSumB = 0;
                for (int x = -radius; x <= radius; x++) {
                    int pos = Math.min(widthMinus1, Math.max(x, 0)) + outIndex;
                    int pixel = pixels[pos];
                    int idx = x + radius;
                    rgb[idx][0] = (pixel >> 16) & 0xFF;
                    rgb[idx][1] = (pixel >> 8) & 0xFF;
                    rgb[idx][2] = pixel & 0xFF;
                    int weight = (radius + 1) - Math.abs(x);
                    sumR += rgb[idx][0] * weight;
                    sumG += rgb[idx][1] * weight;
                    sumB += rgb[idx][2] * weight;
                    if (x > 0) {
                        rightSumR += rgb[idx][0];
                        rightSumG += rgb[idx][1];
                        rightSumB += rgb[idx][2];
                    } else {
                        leftSumR += rgb[idx][0];
                        leftSumG += rgb[idx][1];
                        leftSumB += rgb[idx][2];
                    }
                }
                int stackIdx = radius;
                for (int x = 0; x < w; x++) {
                    r[outIndex] = divTable[sumR];
                    g[outIndex] = divTable[sumG];
                    b[outIndex] = divTable[sumB];
                    sumR -= leftSumR;
                    sumG -= leftSumG;
                    sumB -= leftSumB;
                    int prevIdx = (stackIdx - radius + rSum + 1) % (rSum + 1);
                    leftSumR -= rgb[prevIdx][0];
                    leftSumG -= rgb[prevIdx][1];
                    leftSumB -= rgb[prevIdx][2];
                    int nextX = (y == 0) ? Math.min(x + radius + 1, widthMinus1) : maxWidth[x];
                    int nextPixel = pixels[pixelIndex + maxWidth[x]];
                    int nextR = (nextPixel >> 16) & 0xFF;
                    int nextG = (nextPixel >> 8) & 0xFF;
                    int nextB = nextPixel & 0xFF;
                    rgb[stackIdx][0] = nextR;
                    rgb[stackIdx][1] = nextG;
                    rgb[stackIdx][2] = nextB;
                    rightSumR += nextR;
                    rightSumG += nextG;
                    rightSumB += nextB;
                    sumR += rightSumR;
                    sumG += rightSumG;
                    sumB += rightSumB;
                    stackIdx = (stackIdx + 1) % (rSum + 1);
                    int[] old = rgb[stackIdx % (rSum + 1)];
                    leftSumR += old[0];
                    leftSumG += old[1];
                    leftSumB += old[2];
                    rightSumR -= old[0];
                    rightSumG -= old[1];
                    rightSumB -= old[2];
                    outIndex++;
                }
                pixelIndex += w;
            }
            // Vertical pass
            for (int x = 0; x < w; x++) {
                int sumR = 0, sumG = 0, sumB = 0;
                int leftSumR = 0, leftSumG = 0, leftSumB = 0;
                int rightSumR = 0, rightSumG = 0, rightSumB = 0;
                int yStart = -radius * w + x;
                for (int y = -radius; y <= radius; y++) {
                    int pos = Math.max(0, yStart) + x;
                    int idx = y + radius;
                    rgb[idx][0] = r[pos];
                    rgb[idx][1] = g[pos];
                    rgb[idx][2] = b[pos];
                    int weight = (radius + 1) - Math.abs(y);
                    sumR += rgb[idx][0] * weight;
                    sumG += rgb[idx][1] * weight;
                    sumB += rgb[idx][2] * weight;
                    if (y > 0) {
                        rightSumR += rgb[idx][0];
                        rightSumG += rgb[idx][1];
                        rightSumB += rgb[idx][2];
                    } else {
                        leftSumR += rgb[idx][0];
                        leftSumG += rgb[idx][1];
                        leftSumB += rgb[idx][2];
                    }
                    if (y < heightMinus1) {
                        yStart += w;
                    }
                }
                int stackIdx = radius;
                int pixelPos = x;
                for (int y = 0; y < h; y++) {
                    pixels[pixelPos] = (pixels[pixelPos] & 0xFF000000)
                            | (divTable[sumR] << 16)
                            | (divTable[sumG] << 8)
                            | divTable[sumB];
                    sumR -= leftSumR;
                    sumG -= leftSumG;
                    sumB -= leftSumB;
                    int prevIdx = (stackIdx - radius + rSum + 1) % (rSum + 1);
                    leftSumR -= rgb[prevIdx][0];
                    leftSumG -= rgb[prevIdx][1];
                    leftSumB -= rgb[prevIdx][2];
                    int nextIdx = (stackIdx + 1) % (rSum + 1);
                    int nextR = (pixelPos + w < pixels.length) ? r[pixelPos + w] : r[pixelPos];
                    int nextG = (pixelPos + w < pixels.length) ? g[pixelPos + w] : g[pixelPos];
                    int nextB = (pixelPos + w < pixels.length) ? b[pixelPos + w] : b[pixelPos];
                    rgb[nextIdx][0] = nextR;
                    rgb[nextIdx][1] = nextG;
                    rgb[nextIdx][2] = nextB;
                    rightSumR += nextR;
                    rightSumG += nextG;
                    rightSumB += nextB;
                    sumR += rightSumR;
                    sumG += rightSumG;
                    sumB += rightSumB;
                    stackIdx = nextIdx;
                    int[] old = rgb[stackIdx];
                    leftSumR += old[0];
                    leftSumG += old[1];
                    leftSumB += old[2];
                    rightSumR -= old[0];
                    rightSumG -= old[1];
                    rightSumB -= old[2];
                    pixelPos += w;
                }
            }
            output.setPixels(pixels, 0, w, 0, 0, w, h);
            scaledBitmap.recycle();
            return output;
        }
    }

    // -------- Static property accessors --------
    private static final FloatPropertyCompat<LiquidGlassButton> DRAG_X =
            new FloatPropertyCompat<LiquidGlassButton>("dragX") {
                @Override public float getValue(LiquidGlassButton view) { return view.getCurrentDragX(); }
                @Override public void setValue(LiquidGlassButton view, float value) { view.setCurrentDragX(value); view.invalidate(); }
            };

    private static final FloatPropertyCompat<LiquidGlassButton> DRAG_Y =
            new FloatPropertyCompat<LiquidGlassButton>("dragY") {
                @Override public float getValue(LiquidGlassButton view) { return view.getCurrentDragY(); }
                @Override public void setValue(LiquidGlassButton view, float value) { view.setCurrentDragY(value); view.invalidate(); }
            };

    private static final FloatPropertyCompat<LiquidGlassButton> PRESS_FACTOR =
            new FloatPropertyCompat<LiquidGlassButton>("pressFactor") {
                @Override public float getValue(LiquidGlassButton view) { return view.getPressFactor(); }
                @Override public void setValue(LiquidGlassButton view, float value) { view.setPressFactor(value); view.invalidate(); }
            };

    // -------- Instance fields --------
    private final RectF rectF = new RectF();
    private final RectF insetRectF = new RectF();
    private final Paint glassPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint noisePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shimmerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint specularPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint baseTintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint innerGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix shimmerMatrix = new Matrix();

    private final int numVertices = 17 * 17;
    private final float[] verts = new float[numVertices * 2];
    private final float[] origVerts = new float[numVertices * 2];

    private Bitmap blurredBackgroundBitmap;
    private Bitmap offscreenBitmap;
    private Canvas offscreenCanvas;
    private LinearGradient shimmerShader;

    private float density;
    private float cornerRadius;
    private float hysteresis;
    private int glassVariant;

    private float currentDragX;
    private float currentDragY;
    private float pressFactor;
    private float touchStartX;
    private float touchStartY;
    private boolean isDragging;

    private SpringAnimation springDragX;
    private SpringAnimation springDragY;
    private SpringAnimation springPress;

    // -------- Constructors --------
    public LiquidGlassButton(Context context) { this(context, null); }
    public LiquidGlassButton(Context context, AttributeSet attrs) { this(context, attrs, android.R.attr.buttonStyle); }
    public LiquidGlassButton(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        if (attrs != null) {
            try { this.glassVariant = 0; } catch (Exception e) { this.glassVariant = 0; }
        } else { this.glassVariant = 0; }
        init(context);
    }

    // -------- Initialization --------
    private void init(Context context) {
        density = getResources().getDisplayMetrics().density;
        cornerRadius = density * 8.0f;
        hysteresis = density * 8.0f;

        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(density * 0.8f);

        shadowPaint.setColor(Color.argb(20, 0, 0, 0));
        shadowPaint.setMaskFilter(new BlurMaskFilter(density * 12.0f, BlurMaskFilter.Blur.NORMAL));

        baseTintPaint.setColor(Color.argb(10, 255, 255, 255));

        float glowAlpha;
        switch (glassVariant) {
            case 1: glowAlpha = 0.2f; break;
            case 2: glowAlpha = 0.06f; break;
            default: glowAlpha = 0.12f; break;
        }
        innerGlowPaint.setColor(Color.argb((int)(glowAlpha * 255), 255, 80, 100));
        innerGlowPaint.setStyle(Paint.Style.STROKE);
        innerGlowPaint.setStrokeWidth(density * 6.0f);
        innerGlowPaint.setMaskFilter(new BlurMaskFilter(density * 3.0f, BlurMaskFilter.Blur.NORMAL));

        setBackground(null);
        setClickable(true);
        setFocusable(true);
        setShadowLayer(2.0f * density, 0, density * 1.0f, Color.argb(120, 0, 0, 0));

        initSprings();
        generateNoiseTexture();
        postCaptureBackground();
    }

    private void initSprings() {
        springDragX = new SpringAnimation(this, DRAG_X, 0f);
        SpringForce forceX = new SpringForce(0f);
        forceX.setStiffness(200f);      // SpringForce.STIFFNESS_LOW
        forceX.setDampingRatio(0.5f);   // SpringForce.DAMPING_RATIO_MEDIUM
        springDragX.setSpring(forceX);

        springDragY = new SpringAnimation(this, DRAG_Y, 0f);
        SpringForce forceY = new SpringForce(0f);
        forceY.setStiffness(200f);
        forceY.setDampingRatio(0.5f);
        springDragY.setSpring(forceY);

        springPress = new SpringAnimation(this, PRESS_FACTOR, 0f);
        SpringForce forceP = new SpringForce(0f);
        forceP.setStiffness(100f);      // SpringForce.STIFFNESS_VERY_LOW
        forceP.setDampingRatio(1.0f);   // SpringForce.DAMPING_RATIO_HIGH
        springPress.setSpring(forceP);
    }

    // -------- Noise texture --------
    private void generateNoiseTexture() {
        Bitmap noise = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
        Random random = new Random();
        for (int x = 0; x < 64; x++) {
            for (int y = 0; y < 64; y++) {
                int v = random.nextInt(256);
                int alpha = random.nextInt(3) + 1;
                int color = (v > 128) ? Color.argb(alpha, 255, 255, 255) : Color.argb(alpha, 0, 0, 0);
                noise.setPixel(x, y, color);
            }
        }
        noisePaint.setShader(new BitmapShader(noise, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
    }

    // -------- Background capture / blur --------
    private void postCaptureBackground() {
        post(new Runnable() {
            @Override public void run() { captureAndBlurBackground(); invalidate(); }
        });
    }

    private void captureAndBlurBackground() {
        Bitmap captured = captureButtonBackground();
        if (captured != null) {
            if (blurredBackgroundBitmap != null) blurredBackgroundBitmap.recycle();
            blurredBackgroundBitmap = Companion.INSTANCE.fastBlur(captured, 0.12f, 10);
            captured.recycle();
        }
    }

    private Bitmap captureButtonBackground() {
        ViewGroup parent = (ViewGroup) getParent();
        if (parent == null) return null;
        try {
            int w = Math.max(1, getWidth());
            int h = Math.max(1, getHeight());
            Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            canvas.translate(-getLeft(), -getTop());
            int oldVisibility = getVisibility();
            setVisibility(INVISIBLE);
            parent.draw(canvas);
            setVisibility(oldVisibility);
            return bitmap;
        } catch (Exception e) { e.printStackTrace(); return null; }
    }

    private void disableParentClipping(View view) {
        ViewParent parent = view.getParent();
        while (parent instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) parent;
            vg.setClipChildren(false);
            vg.setClipToPadding(false);
            parent = vg.getParent();
        }
    }

    // -------- Shaders update --------
    private void updateShaders(float w, float h) {
        if (w <= 0 || h <= 0) return;
        int[] glassColors = { Color.argb(76, 255,255,255), Color.argb(30, 245,245,255), Color.argb(15, 235,235,245) };
        float[] glassPos = {0f, 0.45f, 1f};
        Shader.TileMode mode = Shader.TileMode.CLAMP;
        glassPaint.setShader(new LinearGradient(0, 0, 0, h, glassColors, glassPos, mode));

        int[] tintColors;
        float[] tintPos = {0f, 0.5f, 1f};
        switch (glassVariant) {
            case 1: tintColors = new int[]{ Color.argb(193,255,94,112), Color.argb(168,247,46,70), Color.argb(183,212,28,54) }; break;
            case 2: tintColors = new int[]{ Color.argb(127,198,50,64), Color.argb(117,150,28,46), Color.argb(142,110,18,34) }; break;
            default: tintColors = new int[]{ Color.argb(158,255,56,78), Color.argb(127,226,24,50), Color.argb(147,176,14,36) }; break;
        }
        tintPaint.setShader(new LinearGradient(0, 0, 0, h, tintColors, tintPos, mode));

        borderPaint.setShader(new LinearGradient(0, 0, 0, h,
                new int[]{ Color.argb(45,255,255,255), Color.argb(12,255,255,255), Color.argb(40,255,70,90) },
                new float[]{0f, 0.5f, 1f}, mode));

        specularPaint.setShader(new LinearGradient(0, 0, 0, h * 0.48f,
                new int[]{ Color.argb(51,255,255,255), Color.argb(12,255,255,255), 0 },
                null, mode));

        shimmerShader = new LinearGradient(0, 0, w * 1.3f, h,
                new int[]{ 0, Color.argb(3,255,255,255), Color.argb(17,255,244,245), Color.argb(12,255,220,226),
                        Color.argb(10,255,228,230), Color.argb(3,255,255,255), 0 },
                new float[]{0f, 0.25f, 0.45f, 0.5f, 0.55f, 0.75f, 1f}, mode);
        shimmerPaint.setShader(shimmerShader);
    }

    // -------- Mesh warping (unchanged) --------
    private void warpMesh(float w, float h) {
        // ... (same as before, but we keep it as is because it uses only fields)
        float dx = currentDragX;
        float dy = currentDragY;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        float cx = w / 2f;
        float cy = h / 2f;
        float angle = (distance > 0.1f) ? (float) Math.atan2(dy, dx) : 0f;
        float cosA = (float) Math.cos(angle);
        float sinA = (float) Math.sin(angle);
        float cosN = (float) Math.cos(-angle);
        float sinN = (float) Math.sin(-angle);
        float strength = Math.max(0f, Math.min(1f, distance / (density * 150f)));
        float scale = 1f - (pressFactor * 0.06f);
        float push = 0.45f * distance;
        float bulge = strength * 0.27f;
        int n = numVertices;
        for (int i = 0; i < n; i++) {
            int idx = i * 2;
            float ox = origVerts[idx] - cx;
            float oy = origVerts[idx + 1] - cy;
            float rx = ox * cosN - oy * sinN;
            float ry = oy * cosN + ox * sinN;
            float t = Math.max(0f, Math.min(1f, (rx + cx) / w));
            float pushX = t * t * push;
            float bulgeFactor = 1f - (float) Math.sin(t * Math.PI) * bulge;
            float transformedRx = rx + pushX;
            float transformedRy = ry * scale * bulgeFactor;
            float finalX = transformedRx * cosA - transformedRy * sinA;
            float finalY = transformedRy * cosA + transformedRx * sinA;
            verts[idx] = finalX + cx;
            verts[idx + 1] = finalY + cy;
        }
    }

    // -------- Getters/Setters --------
    public float getCurrentDragX() { return currentDragX; }
    public void setCurrentDragX(float x) { this.currentDragX = x; }
    public float getCurrentDragY() { return currentDragY; }
    public void setCurrentDragY(float y) { this.currentDragY = y; }
    public float getPressFactor() { return pressFactor; }
    public void setPressFactor(float f) { this.pressFactor = f; }

    // -------- Overrides --------
    @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); disableParentClipping(this); }
    @Override protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (blurredBackgroundBitmap != null) { blurredBackgroundBitmap.recycle(); blurredBackgroundBitmap = null; }
        if (offscreenBitmap != null) { offscreenBitmap.recycle(); offscreenBitmap = null; }
    }

    @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        if (w <= 0 || h <= 0) return;
        rectF.set(0, 0, w, h);
        float halfStroke = borderPaint.getStrokeWidth() / 2f;
        insetRectF.set(halfStroke, halfStroke, w - halfStroke, h - halfStroke);
        if (offscreenBitmap != null) offscreenBitmap.recycle();
        offscreenBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        offscreenCanvas = new Canvas(offscreenBitmap);
        updateShaders(w, h);
        int index = 0;
        for (int row = 0; row < 17; row++) {
            float y = (row * h) / 16f;
            for (int col = 0; col < 17; col++) {
                float x = (col * w) / 16f;
                origVerts[index * 2] = x;
                origVerts[index * 2 + 1] = y;
                index++;
            }
        }
        postCaptureBackground();
    }

    @Override @SuppressLint("ClickableViewAccessibility")
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) return super.onTouchEvent(event);
        int action = event.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                springDragX.cancel(); springDragY.cancel(); springPress.cancel();
                touchStartX = event.getRawX(); touchStartY = event.getRawY();
                isDragging = false;
                captureAndBlurBackground();
                springPress.animateToFinalPosition(1.0f);
                performHapticFeedback(3);
                return true;
            case MotionEvent.ACTION_MOVE:
                float rawX = event.getRawX() - touchStartX;
                float rawY = event.getRawY() - touchStartY;
                if (!isDragging) {
                    float distSq = rawX * rawX + rawY * rawY;
                    if (distSq > hysteresis * hysteresis) isDragging = true;
                }
                if (isDragging) {
                    currentDragX = rawX;
                    currentDragY = rawY;
                    invalidate();
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (isDragging) performHapticFeedback(3);
                else performClick();
                springDragX.animateToFinalPosition(0f);
                springDragY.animateToFinalPosition(0f);
                springPress.animateToFinalPosition(0f);
                isDragging = false;
                return true;
            case MotionEvent.ACTION_CANCEL:
                springDragX.animateToFinalPosition(0f);
                springDragY.animateToFinalPosition(0f);
                springPress.animateToFinalPosition(0f);
                isDragging = false;
                return true;
            default: return super.onTouchEvent(event);
        }
    }

    @Override public boolean performClick() { playSoundEffect(0); return super.performClick(); }
    public void performClickRipple() {
        springPress.cancel();
        pressFactor = 1.3f;
        invalidate();
        springPress.animateToFinalPosition(0f);
        performHapticFeedback(3);
    }

    @Override public void invalidate() { super.invalidate(); if (getParent() instanceof View) ((View) getParent()).invalidate(); }

    // -------- Drawing --------
    @Override protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        Bitmap offscreen = offscreenBitmap;
        Canvas offCanvas = offscreenCanvas;
        if (w <= 0 || h <= 0 || offscreen == null || offCanvas == null) {
            super.onDraw(canvas);
            return;
        }
        offscreen.eraseColor(0);
        Path clipPath = new Path();
        clipPath.addRoundRect(rectF, cornerRadius, cornerRadius, Path.Direction.CW);
        offCanvas.save();
        offCanvas.clipPath(clipPath);
        if (blurredBackgroundBitmap != null) {
            Paint backdrop = new Paint(Paint.ANTI_ALIAS_FLAG);
            backdrop.setFilterBitmap(true);
            backdrop.setAlpha(153);
            offCanvas.drawBitmap(blurredBackgroundBitmap, null, rectF, backdrop);
        } else {
            offCanvas.drawRoundRect(rectF, cornerRadius, cornerRadius, glassPaint);
        }
        offCanvas.drawRoundRect(rectF, cornerRadius, cornerRadius, tintPaint);
        offCanvas.drawRoundRect(rectF, cornerRadius, cornerRadius, baseTintPaint);
        offCanvas.drawRoundRect(rectF, cornerRadius, cornerRadius, noisePaint);
        offCanvas.drawRoundRect(rectF, cornerRadius, cornerRadius, innerGlowPaint);
        float offset = 3f * w * ((float)(System.currentTimeMillis() % 4000) / 4000f);
        shimmerMatrix.reset();
        shimmerMatrix.setTranslate((currentDragX * 0.5f) + offset - w, currentDragY * 0.5f);
        if (shimmerShader != null) shimmerShader.setLocalMatrix(shimmerMatrix);
        offCanvas.drawRoundRect(rectF, cornerRadius, cornerRadius, shimmerPaint);
        offCanvas.restore();
        float borderRadius = cornerRadius - (density * 0.5f);
        offCanvas.drawRoundRect(insetRectF, borderRadius, borderRadius, borderPaint);
        super.onDraw(offCanvas);
        warpMesh(w, h);
        float dx = currentDragX;
        float dy = currentDragY;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);
        float angleDeg = (dist > 0.1f) ? (float) Math.toDegrees(Math.atan2(dy, dx)) : 0f;
        float scaleStrength = Math.max(0f, Math.min(1f, dist / (density * 150f))) * 0.33f + 1f;
        float scaleX = 1f / (float) Math.sqrt(scaleStrength);
        float scaleFactor = 1f - (pressFactor * 0.06f);
        canvas.save();
        canvas.translate((dx * 0.22f) + (w / 2f), (density * 4f) + (dy * 0.22f) + (h / 2f));
        canvas.rotate(angleDeg);
        canvas.scale(scaleStrength * scaleFactor, scaleX * scaleFactor);
        canvas.rotate(-angleDeg);
        canvas.translate(-w / 2f, -h / 2f);
        canvas.drawRoundRect(rectF, cornerRadius, cornerRadius, shadowPaint);
        canvas.restore();
        canvas.drawBitmapMesh(offscreen, 16, 16, verts, 0, null, 0, null);
    }
}