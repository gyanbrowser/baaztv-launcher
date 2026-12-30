package com.gyanbrowser.baaztv;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

/**
 * Draws lightweight TV display calibration test patterns (RGB bars, grayscale ramp, overscan border).
 */
public final class CalibratorView extends View {

    public static final int PATTERN_RGB_BARS = 0;
    public static final int PATTERN_GRAYSCALE = 1;
    public static final int PATTERN_OVERSCAN = 2;

    private static final int[] RGB_COLORS = {
            Color.WHITE,
            Color.YELLOW,
            Color.CYAN,
            Color.GREEN,
            Color.MAGENTA,
            Color.RED,
            Color.BLUE,
            Color.BLACK
    };

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int pattern = PATTERN_RGB_BARS;

    public CalibratorView(Context context) {
        super(context);
    }

    public CalibratorView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setPattern(int pattern) {
        this.pattern = (pattern + 3) % 3;
        invalidate();
    }

    public int getPattern() {
        return pattern;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        if (pattern == PATTERN_RGB_BARS) {
            paint.setStyle(Paint.Style.FILL);
            float barW = w / (float) RGB_COLORS.length;
            for (int i = 0; i < RGB_COLORS.length; i++) {
                paint.setColor(RGB_COLORS[i]);
                canvas.drawRect(i * barW, 0, (i + 1) * barW, h, paint);
            }
        } else if (pattern == PATTERN_GRAYSCALE) {
            paint.setStyle(Paint.Style.FILL);
            int steps = 16;
            float stepW = w / (float) steps;
            for (int i = 0; i < steps; i++) {
                int v = Math.round((i / (float) (steps - 1)) * 255f);
                paint.setColor(Color.rgb(v, v, v));
                canvas.drawRect(i * stepW, 0, (i + 1) * stepW, h, paint);
            }
        } else {
            // Overscan Border Frame
            canvas.drawColor(Color.parseColor("#FF10141A"));
            paint.setStyle(Paint.Style.STROKE);

            // Outer 0% edge
            paint.setColor(Color.RED);
            paint.setStrokeWidth(6f);
            canvas.drawRect(3f, 3f, w - 3f, h - 3f, paint);

            // 5% Action Safe
            paint.setColor(Color.GREEN);
            paint.setStrokeWidth(3f);
            float inset5X = w * 0.05f;
            float inset5Y = h * 0.05f;
            canvas.drawRect(inset5X, inset5Y, w - inset5X, h - inset5Y, paint);

            // 10% Title Safe
            paint.setColor(Color.CYAN);
            paint.setStrokeWidth(2f);
            float inset10X = w * 0.10f;
            float inset10Y = h * 0.10f;
            canvas.drawRect(inset10X, inset10Y, w - inset10X, h - inset10Y, paint);

            // Center crosshairs
            paint.setColor(Color.WHITE);
            paint.setStrokeWidth(2f);
            canvas.drawLine(w / 2f - 40f, h / 2f, w / 2f + 40f, h / 2f, paint);
            canvas.drawLine(w / 2f, h / 2f - 40f, w / 2f, h / 2f + 40f, paint);
        }
    }
}
