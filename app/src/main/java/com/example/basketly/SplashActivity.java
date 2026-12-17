package com.example.basketly;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import androidx.appcompat.app.AppCompatActivity;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

import com.example.basketly.util.UiUtils;
import com.google.android.material.progressindicator.LinearProgressIndicator;

/**
 * Animated splash: the logo rises like the morning sun, then the name and tagline fade in.
 * Opens MainActivity after 2 seconds.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DURATION_MS = 2000L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable openMain = this::openMain;
    private ObjectAnimator glowPulse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UiUtils.setupEdgeToEdge(this);
        setContentView(R.layout.activity_splash);
        // Start the 2 second sunrise only once the screen is really visible (slow devices can take a
        // moment to draw the first frame, and the user should still see the whole animation).
        findViewById(R.id.splash_root).post(() -> {
            playSunrise();
            handler.postDelayed(openMain, SPLASH_DURATION_MS);
        });
    }

    private void playSunrise() {
        View logo = findViewById(R.id.splash_logo);
        View glow = findViewById(R.id.splash_glow);
        View title = findViewById(R.id.splash_title);
        View tagline = findViewById(R.id.splash_tagline);
        LinearProgressIndicator progress = findViewById(R.id.splash_progress);
        float rise = UiUtils.dp(this, 120);

        // 1. Sun glow swells up from below.
        glow.setScaleX(0.3f);
        glow.setScaleY(0.3f);
        glow.setTranslationY(rise);
        glow.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                .setDuration(1100).setInterpolator(new DecelerateInterpolator(1.6f))
                .withEndAction(() -> {
                    glowPulse = ObjectAnimator.ofFloat(glow, View.ALPHA, 1f, 0.65f);
                    glowPulse.setDuration(900);
                    glowPulse.setRepeatMode(ValueAnimator.REVERSE);
                    glowPulse.setRepeatCount(ValueAnimator.INFINITE);
                    glowPulse.start();
                })
                .start();

        // 2. Logo rises, scales up and fades in with a gentle overshoot.
        logo.setScaleX(0.45f);
        logo.setScaleY(0.45f);
        logo.setTranslationY(rise);
        logo.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                .setStartDelay(100).setDuration(950)
                .setInterpolator(new OvershootInterpolator(1.1f))
                .start();

        // 3. Name and tagline follow.
        float lift = UiUtils.dp(this, 20);
        title.setTranslationY(lift);
        title.animate().alpha(1f).translationY(0f).setStartDelay(550).setDuration(550)
                .setInterpolator(new FastOutSlowInInterpolator()).start();
        tagline.setTranslationY(lift);
        tagline.animate().alpha(1f).translationY(0f).setStartDelay(750).setDuration(550)
                .setInterpolator(new FastOutSlowInInterpolator()).start();

        // 4. Loading bar fills during the splash.
        ObjectAnimator fill = ObjectAnimator.ofInt(progress, "progress", 0, 100);
        fill.setDuration(SPLASH_DURATION_MS - 150);
        fill.setInterpolator(new FastOutSlowInInterpolator());
        fill.start();
    }

    private void openMain() {
        UiUtils.startWith(this, new Intent(this, MainActivity.class), R.anim.fade_in, R.anim.fade_out);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(openMain);
        if (glowPulse != null) glowPulse.cancel();
        super.onDestroy();
    }
}
