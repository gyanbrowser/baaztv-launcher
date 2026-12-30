package com.gyanbrowser.baaztv;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.view.View;
import android.widget.ImageView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Loads installed TV & sideloaded apps and caches TV banners, scaled icons, and dominant colors.
 */
public final class AppRepository {

    public interface AppsCallback {
        void onAppsLoaded(List<AppInfo> apps);
    }

    private static final class TileData {
        final Bitmap banner;
        final Bitmap icon;
        final int dominantColor;

        TileData(Bitmap banner, Bitmap icon, int dominantColor) {
            this.banner = banner;
            this.icon = icon;
            this.dominantColor = dominantColor;
        }
    }

    private final PackageManager pm;
    private final String selfPackage;
    private final LruCache<String, TileData> tileCache;
    private final Map<String, ActivityInfo> primaryActivityMap = new ConcurrentHashMap<>();
    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final int iconSizePx;
    private final int bannerW;
    private final int bannerH;

    public AppRepository(Context context) {
        Context appCtx = context.getApplicationContext();
        this.pm = appCtx.getPackageManager();
        this.selfPackage = appCtx.getPackageName();
        float density = appCtx.getResources().getDisplayMetrics().density;
        this.iconSizePx = Math.round(48 * density);
        this.bannerW = Math.round(136 * density);
        this.bannerH = Math.round(84 * density);

        // Cap cache to 8MB for banners + icons to keep total launcher RAM under 50MB
        this.tileCache = new LruCache<String, TileData>(8 * 1024) {
            @Override
            protected int sizeOf(String key, TileData value) {
                int kb = 1;
                if (value.banner != null) kb += value.banner.getByteCount() / 1024;
                if (value.icon != null) kb += value.icon.getByteCount() / 1024;
                return kb;
            }
        };
    }

    public void loadInstalledApps(AppsCallback callback) {
        executor.execute(() -> {
            Map<String, AppInfo> map = new LinkedHashMap<>();

            // 1. Leanback TV apps
            Intent tvIntent = new Intent(Intent.ACTION_MAIN);
            tvIntent.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
            List<ResolveInfo> tvApps = pm.queryIntentActivities(tvIntent, 0);
            for (ResolveInfo ri : tvApps) {
                String pkg = ri.activityInfo.packageName;
                if (!selfPackage.equals(pkg) && !map.containsKey(pkg)) {
                    primaryActivityMap.put(pkg, ri.activityInfo);
                    CharSequence label = ri.loadLabel(pm);
                    map.put(pkg, new AppInfo(pkg, label != null ? label.toString() : pkg, true));
                }
            }

            // 2. Standard / sideloaded apps
            Intent stdIntent = new Intent(Intent.ACTION_MAIN);
            stdIntent.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> stdApps = pm.queryIntentActivities(stdIntent, 0);
            for (ResolveInfo ri : stdApps) {
                String pkg = ri.activityInfo.packageName;
                if (!selfPackage.equals(pkg) && !map.containsKey(pkg)) {
                    primaryActivityMap.put(pkg, ri.activityInfo);
                    CharSequence label = ri.loadLabel(pm);
                    map.put(pkg, new AppInfo(pkg, label != null ? label.toString() : pkg, false));
                }
            }

            List<AppInfo> result = new ArrayList<>(map.values());
            Collections.sort(result, (a, b) -> a.label.compareToIgnoreCase(b.label));
            mainHandler.post(() -> callback.onAppsLoaded(result));
        });
    }

    public void loadTileInto(String packageName, ImageView ivBannerBg, ImageView ivAppIcon) {
        ivBannerBg.setTag(packageName);
        TileData cached = tileCache.get(packageName);
        if (cached != null) {
            applyTileData(cached, ivBannerBg, ivAppIcon);
            return;
        }
        ivBannerBg.setImageDrawable(null);
        ivBannerBg.setBackground(null);
        ivAppIcon.setImageDrawable(null);
        ivAppIcon.setVisibility(View.INVISIBLE);

        executor.execute(() -> {
            TileData data = fetchTileData(packageName);
            tileCache.put(packageName, data);
            mainHandler.post(() -> {
                if (packageName.equals(ivBannerBg.getTag())) {
                    applyTileData(data, ivBannerBg, ivAppIcon);
                }
            });
        });
    }

    private void applyTileData(TileData data, ImageView ivBannerBg, ImageView ivAppIcon) {
        if (data.banner != null) {
            ivBannerBg.setBackground(null);
            ivBannerBg.setImageBitmap(data.banner);
            ivAppIcon.setVisibility(View.GONE);
        } else {
            ivBannerBg.setImageDrawable(null);
            ivBannerBg.setBackground(createDominantGradient(data.dominantColor));
            ivAppIcon.setVisibility(View.VISIBLE);
            ivAppIcon.setImageBitmap(data.icon);
        }
    }

    private GradientDrawable createDominantGradient(int baseColor) {
        float[] hsv = new float[3];
        Color.colorToHSV(baseColor, hsv);
        hsv[1] = Math.min(1f, Math.max(0.28f, hsv[1]));
        hsv[2] = Math.min(0.85f, Math.max(0.32f, hsv[2]));
        int startColor = Color.HSVToColor(new float[]{hsv[0], hsv[1] * 0.85f, Math.min(1f, hsv[2] * 1.25f)});
        int endColor = Color.HSVToColor(new float[]{hsv[0], Math.min(1f, hsv[1] * 1.05f), Math.max(0.18f, hsv[2] * 0.65f)});

        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{startColor, endColor});
        gd.setGradientType(GradientDrawable.LINEAR_GRADIENT);
        return gd;
    }

    private TileData fetchTileData(String packageName) {
        Bitmap bannerBmp = loadBannerBitmap(packageName);
        if (bannerBmp != null) {
            return new TileData(bannerBmp, null, Color.DKGRAY);
        }
        Bitmap iconBmp = fetchScaledIcon(packageName);
        int dominant = extractDominantColor(iconBmp);
        return new TileData(null, iconBmp, dominant);
    }

    private Bitmap loadBannerBitmap(String packageName) {
        try {
            Drawable d = null;
            ActivityInfo ai = primaryActivityMap.get(packageName);
            if (ai != null) {
                d = ai.loadBanner(pm);
            }
            if (d == null) {
                ApplicationInfo appInfo = pm.getApplicationInfo(packageName, 0);
                d = appInfo.loadBanner(pm);
            }
            if (d == null) {
                d = pm.getApplicationBanner(packageName);
            }
            if (d == null) {
                return null;
            }
            return drawableToScaledBitmap(d, bannerW, bannerH);
        } catch (Exception ignored) {
            return null;
        }
    }

    private Bitmap fetchScaledIcon(String packageName) {
        try {
            Drawable d = pm.getApplicationIcon(packageName);
            return drawableToScaledBitmap(d, iconSizePx, iconSizePx);
        } catch (Exception ignored) {
            return null;
        }
    }

    private Bitmap drawableToScaledBitmap(Drawable d, int targetW, int targetH) {
        if (d instanceof BitmapDrawable) {
            Bitmap b = ((BitmapDrawable) d).getBitmap();
            if (b != null) {
                return Bitmap.createScaledBitmap(b, targetW, targetH, true);
            }
        }
        Bitmap bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        d.setBounds(0, 0, targetW, targetH);
        d.draw(canvas);
        return bmp;
    }

    /**
     * Lightweight pixel sampling across a 12x12 grid to find the dominant vibrant color.
     */
    private int extractDominantColor(Bitmap bmp) {
        if (bmp == null) return Color.parseColor("#3B5998");
        int w = bmp.getWidth();
        int h = bmp.getHeight();
        int stepX = Math.max(1, w / 12);
        int stepY = Math.max(1, h / 12);

        long sumR = 0, sumG = 0, sumB = 0;
        int count = 0;
        long fallbackR = 0, fallbackG = 0, fallbackB = 0;
        int fallbackCount = 0;

        for (int y = 0; y < h; y += stepY) {
            for (int x = 0; x < w; x += stepX) {
                int c = bmp.getPixel(x, y);
                int a = Color.alpha(c);
                if (a < 180) continue;
                int r = Color.red(c);
                int g = Color.green(c);
                int b = Color.blue(c);

                fallbackR += r;
                fallbackG += g;
                fallbackB += b;
                fallbackCount++;

                // Skip near-white and near-black background pixels when possible
                if ((r > 235 && g > 235 && b > 235) || (r < 20 && g < 20 && b < 20)) {
                    continue;
                }
                sumR += r;
                sumG += g;
                sumB += b;
                count++;
            }
        }
        if (count > 0) {
            return Color.rgb((int) (sumR / count), (int) (sumG / count), (int) (sumB / count));
        }
        if (fallbackCount > 0) {
            return Color.rgb((int) (fallbackR / fallbackCount), (int) (fallbackG / fallbackCount), (int) (fallbackB / fallbackCount));
        }
        return Color.parseColor("#3B5998");
    }

    public Intent getLaunchIntent(String packageName) {
        Intent intent = pm.getLeanbackLaunchIntentForPackage(packageName);
        if (intent == null) {
            intent = pm.getLaunchIntentForPackage(packageName);
        }
        return intent;
    }

    public void shutdown() {
        executor.shutdownNow();
    }
}
