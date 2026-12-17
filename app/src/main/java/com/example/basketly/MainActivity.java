package com.example.basketly;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.basketly.ui.favorites.FavoritesFragment;
import com.example.basketly.ui.grocery.GroceryListFragment;
import com.example.basketly.ui.meals.MealPlannerFragment;
import com.example.basketly.ui.profile.ProfileFragment;
import com.example.basketly.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.badge.BadgeUtils;
import com.google.android.material.badge.ExperimentalBadgeUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;

/**
 * Home screen: custom toolbar, a floating bottom navigation dock and four tabs (fragments).
 */
public class MainActivity extends AppCompatActivity {

    private static final String KEY_TAB = "current_tab";
    /** Optional int extra: bottom-nav item id to open, e.g. R.id.nav_profile. */
    public static final String EXTRA_OPEN_TAB = "open_tab";

    private MaterialToolbar toolbar;
    private TextView toolbarSubtitle;
    private BottomNavigationView bottomNav;
    private MaterialCardView bottomNavCard;
    @IdRes
    private int currentTab = R.id.nav_grocery;
    private BadgeDrawable badge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UiUtils.setupEdgeToEdge(this);
        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.toolbar);
        toolbarSubtitle = findViewById(R.id.toolbar_subtitle);
        bottomNav = findViewById(R.id.bottom_nav);
        bottomNavCard = findViewById(R.id.bottom_nav_card);

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayShowTitleEnabled(false);

        UiUtils.applyTopInset(toolbar);
        UiUtils.applyBottomInsetMargin(bottomNavCard);
        // The dock floats above the gesture bar, so its contents must not pad themselves again.
        ViewCompat.setOnApplyWindowInsetsListener(bottomNav, (v, insets) -> WindowInsetsCompat.CONSUMED);

        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() != currentTab) showTab(item.getItemId(), true);
            return true;
        });

        if (savedInstanceState == null) {
            int requested = getIntent().getIntExtra(EXTRA_OPEN_TAB, R.id.nav_grocery);
            showTab(requested, false);
            bottomNav.getMenu().findItem(requested).setChecked(true);
        } else {
            currentTab = savedInstanceState.getInt(KEY_TAB, R.id.nav_grocery);
            updateSubtitle(currentTab);
        }

        // Back from any tab returns to the Grocery tab first.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (currentTab != R.id.nav_grocery) {
                    bottomNav.setSelectedItemId(R.id.nav_grocery);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        int requested = intent.getIntExtra(EXTRA_OPEN_TAB, 0);
        if (requested != 0) bottomNav.setSelectedItemId(requested);
    }

    /** Lets fragments switch tabs (e.g. "Plan a meal" buttons). */
    public void selectTab(@IdRes int tabId) {
        bottomNav.setSelectedItemId(tabId);
    }

    /** Snackbars float just above the navigation dock. */
    public Snackbar snackbar(CharSequence text) {
        return Snackbar.make(findViewById(R.id.main), text, Snackbar.LENGTH_SHORT)
                .setAnchorView(bottomNavCard);
    }

    private void showTab(@IdRes int tabId, boolean animate) {
        Fragment fragment;
        if (tabId == R.id.nav_meals) {
            fragment = new MealPlannerFragment();
        } else if (tabId == R.id.nav_favorites) {
            fragment = new FavoritesFragment();
        } else if (tabId == R.id.nav_profile) {
            fragment = new ProfileFragment();
        } else {
            fragment = new GroceryListFragment();
        }
        currentTab = tabId;
        updateSubtitle(tabId);

        androidx.fragment.app.FragmentTransaction tx = getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true);
        if (animate) tx.setCustomAnimations(R.anim.fragment_enter, R.anim.fragment_exit);
        tx.replace(R.id.fragment_container, fragment).commit();
    }

    private void updateSubtitle(@IdRes int tabId) {
        int title;
        if (tabId == R.id.nav_meals) title = R.string.title_meal_planner;
        else if (tabId == R.id.nav_favorites) title = R.string.nav_favorites;
        else if (tabId == R.id.nav_profile) title = R.string.nav_profile;
        else title = R.string.title_grocery_list;
        toolbarSubtitle.setText(title);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        toolbar.post(this::attachNotificationBadge);
        return true;
    }

    /** Re-attached every time the menu is rebuilt (tabs add their own menu items). */
    @OptIn(markerClass = ExperimentalBadgeUtils.class)
    private void attachNotificationBadge() {
        if (toolbar.getMenu().findItem(R.id.action_notifications) == null) return;
        if (badge != null) BadgeUtils.detachBadgeDrawable(badge, toolbar, R.id.action_notifications);
        badge = BadgeDrawable.create(this);
        badge.setNumber(3);
        badge.setBackgroundColor(ContextCompat.getColor(this, R.color.golden_yellow));
        badge.setBadgeTextColor(ContextCompat.getColor(this, R.color.deep_cocoa));
        BadgeUtils.attachBadgeDrawable(badge, toolbar, R.id.action_notifications);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_notifications) {
            snackbar(getString(R.string.notifications_message)).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_TAB, currentTab);
    }
}
