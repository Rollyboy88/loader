package com.pubg.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;

import java.util.Random;

public class LiquidGlassCard extends FrameLayout {

    // ---- Static helper (Companion) ----
    public static class Companion {
        private static final Companion INSTANCE = new Companion();

        private Companion() {}

        // Fast blur using stack blur algorithm
        public Bitmap fastBlur(Bitmap bitmap, float scale, int radius) {
            if (radius < 1) return null;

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
            return output;
        }
    }

    // ---- Instance fields ----
    private final Paint glassPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint noisePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint baseTintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint depthTintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edgeGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint backdropPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF rectF = new RectF();
    private final RectF insetRectF = new RectF();
    private final RectF edgeRectF = new RectF();
    private final Path clipPath = new Path();

    private float density;
    private float cornerRadius;
    private Bitmap blurredBackgroundBitmap;

    // ---- Constructors ----
    public LiquidGlassCard(Context context) {
        this(context, null, 0);
    }

    public LiquidGlassCard(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public LiquidGlassCard(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        this.density = getResources().getDisplayMetrics().density;
        this.cornerRadius = density * 20.0f;

        // border paint
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(density * 1.0f);

        // base tint
        baseTintPaint.setColor(Color.argb(6, 255, 255, 255));

        // edge glow
        edgeGlowPaint.setStyle(Paint.Style.STROKE);
        edgeGlowPaint.setStrokeWidth(density * 4.0f);
        edgeGlowPaint.setColor(Color.argb(25, 255, 70, 90));
        edgeGlowPaint.setMaskFilter(new BlurMaskFilter(density * 4.0f, BlurMaskFilter.Blur.NORMAL));

        // shadow
        shadowPaint.setStyle(Paint.Style.FILL);
        shadowPaint.setColor(Color.argb(76, 0, 0, 0));
        shadowPaint.setMaskFilter(new BlurMaskFilter(density * 16.0f, BlurMaskFilter.Blur.NORMAL));

        // backdrop
        backdropPaint.setFilterBitmap(true);

        setWillNotDraw(false);

        generateNoiseTexture();
        postCaptureBackground();
    }

    // ---- Private helpers ----
    private void generateNoiseTexture() {
        Bitmap noise = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
        Random random = new Random();
        for (int x = 0; x < 64; x++) {
            for (int y = 0; y < 64; y++) {
                int v = random.nextInt(256);
                int alpha = random.nextInt(2) + 1;
                int color = (v > 128)
                        ? Color.argb(alpha, 255, 255, 255)
                        : Color.argb(alpha, 0, 0, 0);
                noise.setPixel(x, y, color);
            }
        }
        noisePaint.setShader(new BitmapShader(noise, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
    }

    private void postCaptureBackground() {
        post(new Runnable() {
            @Override
            public void run() {
                captureAndBlurBackground();
                invalidate();
            }
        });
    }

    private void captureAndBlurBackground() {
        Bitmap captured = captureCardBackground();
        if (captured != null) {
            if (blurredBackgroundBitmap != null) {
                blurredBackgroundBitmap.recycle();
            }
            blurredBackgroundBitmap = Companion.INSTANCE.fastBlur(captured, 0.09f, 12);
            captured.recycle();
        }
    }

    private Bitmap captureCardBackground() {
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
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void disableParentClipping() {
        ViewParent parent = getParent();
        int depth = 0;
        while (parent instanceof ViewGroup && depth < 3) {
            ViewGroup vg = (ViewGroup) parent;
            vg.setClipChildren(false);
            vg.setClipToPadding(false);
            parent = vg.getParent();
            depth++;
        }
    }

    private void updateShaders(float w, float h) {
        if (w <= 0 || h <= 0) return;

        int[] glassColors = {
                Color.argb(40, 255, 255, 255),
                Color.argb(15, 245, 245, 255),
                Color.argb(7, 235, 235, 245)
        };
        float[] glassPos = {0f, 0.45f, 1f};
        Shader.TileMode mode = Shader.TileMode.CLAMP;

        glassPaint.setShader(new LinearGradient(0, 0, 0, h, glassColors, glassPos, mode));

        depthTintPaint.setShader(new LinearGradient(0, 0, 0, h,
                new int[]{
                        Color.argb(132, 26, 8, 14),
                        Color.argb(158, 16, 5, 9),
                        Color.argb(198, 8, 3, 6)
                },
                new float[]{0f, 0.55f, 1f}, mode));

        glowPaint.setShader(new LinearGradient(0, h * 0.55f, 0, h,
                new int[]{
                        0,
                        Color.argb(25, 255, 31, 58),
                        Color.argb(51, 255, 31, 58)
                },
                new float[]{0f, 0.6f, 1f}, mode));

        sheenPaint.setShader(new LinearGradient(0, 0, 0, h * 0.28f,
                new int[]{Color.argb(12, 255, 255, 255), 0},
                new float[]{0f, 1f}, mode));

        borderPaint.setShader(new LinearGradient(0, 0, 0, h,
                new int[]{
                        Color.argb(40, 255, 255, 255),
                        Color.argb(12, 255, 255, 255),
                        Color.argb(25, 255, 70, 90)
                },
                new float[]{0f, 0.5f, 1f}, mode));
    }

    // ---- Overrides ----
    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        disableParentClipping();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (blurredBackgroundBitmap != null) {
            blurredBackgroundBitmap.recycle();
            blurredBackgroundBitmap = null;
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        if (w <= 0 || h <= 0) return;

        rectF.set(0, 0, w, h);
        float halfStroke = borderPaint.getStrokeWidth() / 2f;
        insetRectF.set(halfStroke, halfStroke, w - halfStroke, h - halfStroke);
        float inset = density * 2.5f;
        edgeRectF.set(inset, inset, w - inset, h - inset);

        updateShaders(w, h);
        postCaptureBackground();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (blurredBackgroundBitmap != null) {
            canvas.drawBitmap(blurredBackgroundBitmap, null, rectF, backdropPaint);
        } else {
            canvas.drawRoundRect(rectF, cornerRadius, cornerRadius, glassPaint);
        }

        canvas.drawRoundRect(rectF, cornerRadius, cornerRadius, depthTintPaint);
        canvas.drawRoundRect(rectF, cornerRadius, cornerRadius, glowPaint);
        canvas.drawRoundRect(rectF, cornerRadius, cornerRadius, baseTintPaint);
        canvas.drawRoundRect(rectF, cornerRadius, cornerRadius, sheenPaint);
        canvas.drawRoundRect(rectF, cornerRadius, cornerRadius, noisePaint);
    }

    @Override
    public void draw(Canvas canvas) {
        if (getWidth() > 0 && getHeight() > 0) {
            canvas.save();
            canvas.translate(0, density * 5f);
            canvas.drawRoundRect(insetRectF, cornerRadius, cornerRadius, shadowPaint);
            canvas.restore();
        }

        int save = canvas.save();
        clipPath.reset();
        clipPath.addRoundRect(rectF, cornerRadius, cornerRadius, Path.Direction.CW);
        canvas.clipPath(clipPath);
        super.draw(canvas);
        canvas.restoreToCount(save);

        // Edge glow
        float edgeRadius = cornerRadius - (density * 2.5f);
        canvas.drawRoundRect(edgeRectF, edgeRadius, edgeRadius, edgeGlowPaint);

        // Border
        float borderRadius = cornerRadius - (density * 0.5f);
        canvas.drawRoundRect(insetRectF, borderRadius, borderRadius, borderPaint);
    }
}