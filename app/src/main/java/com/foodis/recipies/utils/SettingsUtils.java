package com.foodis.recipies.utils;

import android.content.Context;
import android.content.Intent;
import android.provider.Settings;

public final class SettingsUtils {   // one job open settings so the user can fix their connection we try the dedicated wifi settings screen first and fall back to the main settings app on devices that dont expose ACTION_WIFI_SETTINGS some custom oems and tablets the FLAG_ACTIVITY_NEW_TASK is required cuz were launching from a non activity context

    private SettingsUtils() {
    }// static only utility never instantiated

    public static void openWifiSettings(Context context) {   // open wifi settings or fall back to top level settings if wifi screen isnt available
        Intent intent = new Intent(Settings.ACTION_WIFI_SETTINGS);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
        } catch (android.content.ActivityNotFoundException e) {
            context.startActivity(new Intent(Settings.ACTION_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));// ACTION_WIFI_SETTINGS missing on this device open main settings instead
        }
    }
}
