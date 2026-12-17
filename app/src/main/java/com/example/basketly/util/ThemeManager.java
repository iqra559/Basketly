package com.example.basketly.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Remembers the user's light/dark choice and applies it app-wide.
 */
public final class ThemeManager {

    private static final String PREFS = "basketly_prefs";
    private static final String KEY_NIGHT_MODE = "night_mode";

    private ThemeManager() {
    }

    /** Applies the saved mode. Call once from Application.onCreate(). */
    public static void applySaved(Context context) {
        int mode = prefs(context).getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        AppCompatDelegate.setDefaultNightMode(mode);
    }

    /** Switches between light and dark and remembers the choice. Recreates open activities. */
    public static void setDarkMode(Context context, boolean dark) {
        int mode = dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
        prefs(context).edit().putInt(KEY_NIGHT_MODE, mode).apply();
        AppCompatDelegate.setDefaultNightMode(mode);
    }

    /** True when the screen is currently drawn in dark mode. */
    public static boolean isDarkActive(Context context) {
        int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return night == Configuration.UI_MODE_NIGHT_YES;
    }

    public static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
