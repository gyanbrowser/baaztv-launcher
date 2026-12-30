package com.gyanbrowser.baaztv;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;

import java.util.Arrays;
import java.util.List;

/**
 * Manages the 5 built-in lightweight themes with WebP wallpapers,
 * genuine frosted-glass styling, and fast GPU focus animations.
 */
public final class ThemeManager {

    public static final String THEME_CLASSIC = "classic";
    public static final String THEME_MIDNIGHT = "midnight";
    public static final String THEME_NORDIC = "nordic";
    public static final String THEME_CYBERPUNK = "cyberpunk";
    public static final String THEME_AUTUMN = "autumn";

    public static final class ThemeSpec {
        public final String id;
        public final String name;
        public final int backdropRes;
        public final int scrimColor;
        public final int dockBgColor;
        public final int popupBgColor;
        public final int cardBgColor;
        public final int cardFocusedBgColor;
        public final int borderColor;
        public final int focusRingColor;
        public final int controlFocusRingColor;
        public final int textColor;
        public final int subtextColor;
        public final boolean isLight;

        public ThemeSpec(
                String id,
                String name,
                int backdropRes,
                int scrimColor,
                int dockBgColor,
                int popupBgColor,
                int cardBgColor,
                int cardFocusedBgColor,
                int borderColor,
                int focusRingColor,
                int controlFocusRingColor,
                int textColor,
                int subtextColor,
                boolean isLight) {
            this.id = id;
            this.name = name;
            this.backdropRes = backdropRes;
            this.scrimColor = scrimColor;
            this.dockBgColor = dockBgColor;
            this.popupBgColor = popupBgColor;
            this.cardBgColor = cardBgColor;
            this.cardFocusedBgColor = cardFocusedBgColor;
            this.borderColor = borderColor;
            this.focusRingColor = focusRingColor;
            this.controlFocusRingColor = controlFocusRingColor;
            this.textColor = textColor;
            this.subtextColor = subtextColor;
            this.isLight = isLight;
        }
    }

    private static final List<ThemeSpec> THEMES = Arrays.asList(
            new ThemeSpec(
                    THEME_CLASSIC,
                    "tvOS Light",
                    R.drawable.wp_classic,
                    Color.parseColor("#18FFFFFF"),
                    Color.parseColor("#A6FFFFFF"),
                    Color.parseColor("#EDF4F8FC"),
                    Color.parseColor("#14000000"),
                    Color.parseColor("#24000000"),
                    Color.parseColor("#55FFFFFF"),
                    Color.parseColor("#FFFFFFFF"),
                    Color.parseColor("#FF007AFF"),
                    Color.parseColor("#FF1C1C1E"),
                    Color.parseColor("#B31C1C1E"),
                    true
            ),
            new ThemeSpec(
                    THEME_MIDNIGHT,
                    "Midnight Dark",
                    R.drawable.wp_midnight,
                    Color.parseColor("#26000000"),
                    Color.parseColor("#990B111C"),
                    Color.parseColor("#E60D1420"),
                    Color.parseColor("#24FFFFFF"),
                    Color.parseColor("#3D60A5FA"),
                    Color.parseColor("#44FFFFFF"),
                    Color.parseColor("#FFFFFFFF"),
                    Color.parseColor("#FF60A5FA"),
                    Color.parseColor("#FFFFFFFF"),
                    Color.parseColor("#B3CBD5E1"),
                    false
            ),
            new ThemeSpec(
                    THEME_NORDIC,
                    "Nordic Minimal",
                    R.drawable.wp_nordic,
                    Color.parseColor("#26000000"),
                    Color.parseColor("#9926323D"),
                    Color.parseColor("#E6222C36"),
                    Color.parseColor("#22E2E8F0"),
                    Color.parseColor("#3D93C5FD"),
                    Color.parseColor("#44CBD5E1"),
                    Color.parseColor("#FF93C5FD"),
                    Color.parseColor("#FF93C5FD"),
                    Color.parseColor("#FFF1F5F9"),
                    Color.parseColor("#B394A3B8"),
                    false
            ),
            new ThemeSpec(
                    THEME_CYBERPUNK,
                    "Cyberpunk",
                    R.drawable.wp_cyberpunk,
                    Color.parseColor("#22000000"),
                    Color.parseColor("#99160A2B"),
                    Color.parseColor("#E61A0D33"),
                    Color.parseColor("#2AA855F7"),
                    Color.parseColor("#4422D3EE"),
                    Color.parseColor("#66A855F7"),
                    Color.parseColor("#FF22D3EE"),
                    Color.parseColor("#FF22D3EE"),
                    Color.parseColor("#FFF8FAFC"),
                    Color.parseColor("#CC22D3EE"),
                    false
            ),
            new ThemeSpec(
                    THEME_AUTUMN,
                    "Warm Autumn",
                    R.drawable.wp_autumn,
                    Color.parseColor("#26000000"),
                    Color.parseColor("#992B160D"),
                    Color.parseColor("#E6331B10"),
                    Color.parseColor("#2AF59E0B"),
                    Color.parseColor("#44FBBF24"),
                    Color.parseColor("#55F59E0B"),
                    Color.parseColor("#FFFBBF24"),
                    Color.parseColor("#FFFBBF24"),
                    Color.parseColor("#FFFFF7ED"),
                    Color.parseColor("#CCFDBA74"),
                    false
            )
    );

    private static final DecelerateInterpolator FOCUS_INTERPOLATOR = new DecelerateInterpolator();

    private ThemeManager() {}

    public static List<ThemeSpec> getAllThemes() {
        return THEMES;
    }

    public static ThemeSpec getThemeById(String id) {
        for (ThemeSpec spec : THEMES) {
            if (spec.id.equals(id)) {
                return spec;
            }
        }
        return THEMES.get(0); // tvOS Light default
    }

    public static GradientDrawable createGlassShape(Context ctx, int fillColor, int strokeColor, float radiusDp, float strokeDp) {
        float density = ctx.getResources().getDisplayMetrics().density;
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(fillColor);
        d.setCornerRadius(radiusDp * density);
        if (strokeDp > 0f && strokeColor != Color.TRANSPARENT) {
            d.setStroke(Math.max(1, Math.round(strokeDp * density)), strokeColor);
        }
        return d;
    }

    public static void clipToRoundedCorners(View view, float radiusDp) {
        view.setClipToOutline(true);
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View v, Outline outline) {
                float radiusPx = radiusDp * v.getResources().getDisplayMetrics().density;
                outline.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radiusPx);
            }
        });
    }

    /**
     * Attaches fast GPU-only scale (1.0f -> 1.08f, 120ms) and crisp focus ring for UI controls/tabs.
     */
    public static void attachFocusAnimation(View view, ThemeSpec theme, float cornerRadiusDp, boolean borderlessWhenUnfocused) {
        updateCardBackground(view, theme, view.hasFocus(), cornerRadiusDp, borderlessWhenUnfocused);
        view.setOnFocusChangeListener((v, hasFocus) -> {
            updateCardBackground(v, theme, hasFocus, cornerRadiusDp, borderlessWhenUnfocused);
            v.animate()
                    .scaleX(hasFocus ? 1.08f : 1.0f)
                    .scaleY(hasFocus ? 1.08f : 1.0f)
                    .setDuration(120)
                    .setInterpolator(FOCUS_INTERPOLATOR)
                    .start();
        });
    }

    /**
     * Attaches tvOS-style app tile focus animation: borderless unfocused, 1.10f scale + 2.5dp bright focus ring.
     */
    public static void attachTileFocusAnimation(View rootView, View focusRingView, TextView labelView, ThemeSpec theme) {
        updateTileFocusVisuals(focusRingView, labelView, theme, rootView.hasFocus());
        rootView.setOnFocusChangeListener((v, hasFocus) -> {
            updateTileFocusVisuals(focusRingView, labelView, theme, hasFocus);
            v.animate()
                    .scaleX(hasFocus ? 1.10f : 1.0f)
                    .scaleY(hasFocus ? 1.10f : 1.0f)
                    .setDuration(120)
                    .setInterpolator(FOCUS_INTERPOLATOR)
                    .start();
        });
    }

    private static void updateTileFocusVisuals(View focusRingView, TextView labelView, ThemeSpec theme, boolean hasFocus) {
        if (hasFocus) {
            focusRingView.setBackground(createGlassShape(
                    focusRingView.getContext(),
                    Color.parseColor("#1AFFFFFF"),
                    theme.focusRingColor,
                    16f,
                    2.5f));
            if (labelView != null) {
                labelView.setAlpha(1.0f);
            }
        } else {
            focusRingView.setBackground(null);
            if (labelView != null) {
                labelView.setAlpha(0.76f);
            }
        }
    }

    private static void updateCardBackground(View view, ThemeSpec theme, boolean hasFocus, float cornerRadiusDp, boolean borderlessWhenUnfocused) {
        if (hasFocus) {
            view.setBackground(createGlassShape(
                    view.getContext(),
                    theme.cardFocusedBgColor,
                    theme.controlFocusRingColor,
                    cornerRadiusDp,
                    2.5f));
        } else if (borderlessWhenUnfocused) {
            view.setBackground(null);
        } else {
            view.setBackground(createGlassShape(
                    view.getContext(),
                    theme.cardBgColor,
                    Color.TRANSPARENT,
                    cornerRadiusDp,
                    0f));
        }
    }
}
