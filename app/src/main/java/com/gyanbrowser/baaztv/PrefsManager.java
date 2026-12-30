package com.gyanbrowser.baaztv;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Lightweight SharedPreferences wrapper for BaazTV Launcher state.
 */
public final class PrefsManager {

    private static final String PREFS_NAME = "baaztv_prefs";

    private static final String KEY_THEME_ID = "theme_id";
    private static final String KEY_PINNED_APPS = "pinned_apps";
    private static final String KEY_PINNED_INIT = "pinned_initialized";
    private static final String KEY_HIDDEN_APPS = "hidden_apps";
    private static final String KEY_SHOW_BRAND_BADGE = "show_brand_badge";
    private static final String KEY_PARENTAL_PIN = "parental_pin";
    private static final String KEY_PARENTAL_ENABLED = "parental_enabled";
    private static final String KEY_BOOT_ENABLED = "boot_enabled";
    private static final String KEY_BOOT_TARGET_PKG = "boot_target_pkg";
    private static final String KEY_ACTIVE_INPUT_LABEL = "active_input_label";
    private static final String KEY_HIDDEN_INPUTS = "hidden_inputs";
    private static final String KEY_INPUT_NAME_PREFIX = "input_name_";

    private final SharedPreferences prefs;

    public PrefsManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public String getThemeId() {
        return prefs.getString(KEY_THEME_ID, ThemeManager.THEME_CLASSIC);
    }

    public void setThemeId(String themeId) {
        prefs.edit().putString(KEY_THEME_ID, themeId).apply();
    }

    public boolean isShowBrandBadge() {
        return prefs.getBoolean(KEY_SHOW_BRAND_BADGE, true);
    }

    public void setShowBrandBadge(boolean show) {
        prefs.edit().putBoolean(KEY_SHOW_BRAND_BADGE, show).apply();
    }

    public boolean isPinnedInitialized() {
        return prefs.getBoolean(KEY_PINNED_INIT, false);
    }

    public List<String> getPinnedPackages() {
        String raw = prefs.getString(KEY_PINNED_APPS, "");
        List<String> list = new ArrayList<>();
        if (!TextUtils.isEmpty(raw)) {
            for (String item : raw.split(",")) {
                if (!TextUtils.isEmpty(item)) {
                    list.add(item);
                }
            }
        }
        return list;
    }

    public void setPinnedPackages(List<String> packages) {
        prefs.edit()
                .putString(KEY_PINNED_APPS, TextUtils.join(",", packages))
                .putBoolean(KEY_PINNED_INIT, true)
                .apply();
    }

    public void resetPinnedPackages() {
        prefs.edit()
                .remove(KEY_PINNED_APPS)
                .putBoolean(KEY_PINNED_INIT, false)
                .apply();
    }

    public boolean togglePinnedPackage(String pkg, int maxCount) {
        List<String> pinned = getPinnedPackages();
        if (pinned.contains(pkg)) {
            pinned.remove(pkg);
            setPinnedPackages(pinned);
            return false;
        } else {
            if (pinned.size() >= maxCount) {
                pinned.remove(pinned.size() - 1);
            }
            pinned.add(pkg);
            setPinnedPackages(pinned);
            return true;
        }
    }

    public Set<String> getHiddenPackages() {
        return new HashSet<>(prefs.getStringSet(KEY_HIDDEN_APPS, new HashSet<>()));
    }

    public void setHiddenPackages(Set<String> hidden) {
        prefs.edit().putStringSet(KEY_HIDDEN_APPS, new HashSet<>(hidden)).apply();
    }

    public String getParentalPin() {
        return prefs.getString(KEY_PARENTAL_PIN, "");
    }

    public void setParentalPin(String pin) {
        prefs.edit().putString(KEY_PARENTAL_PIN, pin).apply();
    }

    public boolean isParentalEnabled() {
        return prefs.getBoolean(KEY_PARENTAL_ENABLED, false) && !TextUtils.isEmpty(getParentalPin());
    }

    public void setParentalEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_PARENTAL_ENABLED, enabled).apply();
    }

    public boolean isBootEnabled() {
        return prefs.getBoolean(KEY_BOOT_ENABLED, false);
    }

    public void setBootEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_BOOT_ENABLED, enabled).apply();
    }

    public String getBootTargetPackage() {
        return prefs.getString(KEY_BOOT_TARGET_PKG, "");
    }

    public void setBootTargetPackage(String pkg) {
        prefs.edit().putString(KEY_BOOT_TARGET_PKG, pkg).apply();
    }

    public String getActiveInputLabel() {
        return prefs.getString(KEY_ACTIVE_INPUT_LABEL, "HDMI 1 • Ready");
    }

    public void setActiveInputLabel(String label) {
        prefs.edit().putString(KEY_ACTIVE_INPUT_LABEL, label).apply();
    }

    public Set<String> getHiddenInputs() {
        return new HashSet<>(prefs.getStringSet(KEY_HIDDEN_INPUTS, new HashSet<>()));
    }

    public void hideInput(String inputId) {
        Set<String> set = getHiddenInputs();
        set.add(inputId);
        prefs.edit().putStringSet(KEY_HIDDEN_INPUTS, set).apply();
    }

    public void unhideAllInputs() {
        prefs.edit().remove(KEY_HIDDEN_INPUTS).apply();
    }

    public String getCustomInputName(String inputId, String fallback) {
        return prefs.getString(KEY_INPUT_NAME_PREFIX + inputId, fallback);
    }

    public void setCustomInputName(String inputId, String customName) {
        prefs.edit().putString(KEY_INPUT_NAME_PREFIX + inputId, customName).apply();
    }
}
