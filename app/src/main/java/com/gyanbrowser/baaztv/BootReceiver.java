package com.gyanbrowser.baaztv;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;

/**
 * Handles BOOT_COMPLETED to launch BaazTV Launcher or a configured default app on TV startup.
 */
public final class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();
        if (!Intent.ACTION_BOOT_COMPLETED.equals(action)
                && !"android.intent.action.QUICKBOOT_POWERON".equals(action)) {
            return;
        }

        PrefsManager prefs = new PrefsManager(context);
        if (!prefs.isBootEnabled()) {
            return;
        }

        String targetPkg = prefs.getBootTargetPackage();
        Intent launchIntent = null;
        if (!TextUtils.isEmpty(targetPkg)) {
            launchIntent = context.getPackageManager().getLeanbackLaunchIntentForPackage(targetPkg);
            if (launchIntent == null) {
                launchIntent = context.getPackageManager().getLaunchIntentForPackage(targetPkg);
            }
        }
        if (launchIntent == null) {
            launchIntent = new Intent(context, MainActivity.class);
        }
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(launchIntent);
        } catch (Exception ignored) {
        }
    }
}
