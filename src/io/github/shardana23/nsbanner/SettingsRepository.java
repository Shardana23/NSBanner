package io.github.shardana23.nsbanner;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.provider.Settings;

/**
 * Single point of access to the global heads-up notification setting.
 *
 * The key is the hidden framework constant
 * Settings.Global.HEADS_UP_NOTIFICATIONS_ENABLED:
 *   1 -> system heads-up banners are shown
 *   0 -> system heads-up banners are suppressed
 */
final class SettingsRepository {

    static final String HEADS_UP_KEY = "heads_up_notifications_enabled";

    private SettingsRepository() {
    }

    static boolean hasWritePermission(Context context) {
        return context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS)
                == PackageManager.PERMISSION_GRANTED;
    }

    static boolean areBannersEnabled(Context context) {
        return Settings.Global.getInt(context.getContentResolver(), HEADS_UP_KEY, 1) != 0;
    }

    static boolean setBannersEnabled(Context context, boolean enabled) {
        if (!hasWritePermission(context)) {
            return false;
        }
        try {
            boolean written = Settings.Global.putInt(
                    context.getContentResolver(), HEADS_UP_KEY, enabled ? 1 : 0);
            return written && areBannersEnabled(context) == enabled;
        } catch (SecurityException e) {
            return false;
        }
    }
}
