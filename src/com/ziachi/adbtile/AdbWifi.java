package com.ziachi.adbtile;

import android.content.Context;
import android.provider.Settings;

/** Helper to read/write Settings.Global "adb_wifi_enabled" (wireless debugging). */
final class AdbWifi {
    static final String KEY = "adb_wifi_enabled";

    private AdbWifi() {}

    static boolean isEnabled(Context ctx) {
        try {
            return Settings.Global.getInt(ctx.getContentResolver(), KEY, 0) == 1;
        } catch (Exception e) {
            return false;
        }
    }

    static boolean setEnabled(Context ctx, boolean enabled) {
        try {
            return Settings.Global.putInt(ctx.getContentResolver(), KEY, enabled ? 1 : 0);
        } catch (Exception e) {
            return false;
        }
    }
}
