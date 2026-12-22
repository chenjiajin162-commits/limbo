package com.max2idea.android.limbo.ui;

import android.app.Application;
import android.content.Context;

import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.color.DynamicColors;
import com.max2idea.android.limbo.main.LimboSettingsManager;

public class ThemeHelper {

    public static void applyNightMode(Context context) {
        String mode = LimboSettingsManager.getThemeMode(context);
        switch (mode) {
            case "light":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case "dark":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            case "system":
            default:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
        }
    }

    public static void applyDynamicColors(Application application) {
        if (LimboSettingsManager.getDynamicColors(application)) {
            DynamicColors.applyToActivitiesIfAvailable(application);
        }
    }
}
