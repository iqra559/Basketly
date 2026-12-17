package com.example.basketly;

import android.app.Application;

import com.example.basketly.util.ThemeManager;

public class BasketlyApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        // Restore the light/dark mode the user picked in Profile.
        ThemeManager.applySaved(this);
    }
}
