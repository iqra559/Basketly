package com.example.basketly.util;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.AnimRes;
import androidx.core.app.ActivityOptionsCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.example.basketly.R;

/**
 * Small helpers shared by all screens: dp conversion, edge-to-edge insets and screen transitions.
 */
public final class UiUtils {

    private UiUtils() {
    }

    public static int dp(Context context, float dp) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp,
                context.getResources().getDisplayMetrics()));
    }

    /**
     * Draws the app behind the system bars. The status bar icons are white because every screen
     * starts with a warm gradient header; navigation bar icons follow light/dark mode.
     */
    public static void setupEdgeToEdge(Activity activity) {
        WindowCompat.enableEdgeToEdge(activity.getWindow());
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(activity.getWindow(), activity.getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(!ThemeManager.isDarkActive(activity));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // No grey scrim behind 3-button navigation; our screens already handle insets.
            activity.getWindow().setNavigationBarContrastEnforced(false);
        }
    }

    /** Adds the status bar height to the view's original top padding. */
    public static void applyTopInset(View view) {
        final int start = view.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), start + bars.top, v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });
    }

    /** Adds the navigation bar height to the view's original bottom padding. */
    public static void applyBottomInset(View view) {
        final int start = view.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.ime());
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), start + bars.bottom);
            return insets;
        });
    }

    /** Adds the navigation bar height to the view's original bottom margin. */
    public static void applyBottomInsetMargin(View view) {
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        final int start = lp.bottomMargin;
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            p.bottomMargin = start + bars.bottom;
            v.setLayoutParams(p);
            return insets;
        });
    }

    /** Opens a screen with a soft slide-in from the right. */
    public static void startWithSlide(Activity from, Intent intent) {
        startWith(from, intent, R.anim.slide_in_right, R.anim.slide_out_left);
    }

    public static void startWith(Activity from, Intent intent, @AnimRes int enter, @AnimRes int exit) {
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(from, enter, exit);
        from.startActivity(intent, options.toBundle());
    }
}
