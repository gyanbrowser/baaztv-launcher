package com.gyanbrowser.baaztv;

/**
 * Lightweight model representing an installed TV or sideloaded Android application.
 */
public final class AppInfo {
    public final String packageName;
    public final String label;
    public final boolean isTvApp;

    public AppInfo(String packageName, String label, boolean isTvApp) {
        this.packageName = packageName;
        this.label = label;
        this.isTvApp = isTvApp;
    }
}
