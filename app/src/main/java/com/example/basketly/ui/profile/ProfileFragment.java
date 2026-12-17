package com.example.basketly.ui.profile;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.core.view.MenuProvider;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;

import com.example.basketly.MainActivity;
import com.example.basketly.R;
import com.example.basketly.SplashActivity;
import com.example.basketly.data.DataRepository;
import com.example.basketly.util.ThemeManager;
import com.example.basketly.util.UiUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;

/** Profile tab: avatar, stats and settings (dark mode really switches the theme). */
public class ProfileFragment extends Fragment {

    private static final String KEY_NOTIFICATIONS = "notifications";
    private static final String KEY_LANGUAGE = "language";

    private NestedScrollView scroll;
    private View settingsTitle;
    private View rowLanguage;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        scroll = view.findViewById(R.id.profile_scroll);
        settingsTitle = view.findViewById(R.id.settings_title);
        UiUtils.applyBottomInset(scroll);

        bindStats(view);
        bindSettings(view);
        addMenu();
    }

    // ---------------------------------------------------------------- stats

    private void bindStats(View view) {
        DataRepository repo = DataRepository.get();
        bindStat(view.findViewById(R.id.stat_bought), R.drawable.ic_cart, repo.checkedCount(), R.string.stat_items_bought);
        bindStat(view.findViewById(R.id.stat_meals), R.drawable.ic_calendar, repo.plannedMealsCount(), R.string.stat_meals_planned);
        bindStat(view.findViewById(R.id.stat_favs), R.drawable.ic_heart_filled, repo.favoritesCount(), R.string.stat_favorites);
    }

    private void bindStat(View card, @DrawableRes int icon, int value, @StringRes int label) {
        ((ImageView) card.findViewById(R.id.stat_icon)).setImageResource(icon);
        ((TextView) card.findViewById(R.id.stat_label)).setText(label);
        TextView number = card.findViewById(R.id.stat_value);
        ValueAnimator anim = ValueAnimator.ofInt(0, value);
        anim.setDuration(800);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.addUpdateListener(a -> number.setText(String.valueOf(a.getAnimatedValue())));
        anim.start();
    }

    // ---------------------------------------------------------------- settings

    private void bindSettings(View view) {
        // Dark mode
        View dark = view.findViewById(R.id.row_dark);
        setupRow(dark, R.drawable.ic_dark_mode, R.string.setting_dark_mode, 0);
        boolean isDark = ThemeManager.isDarkActive(requireContext());
        MaterialSwitch darkSwitch = switchOf(dark);
        darkSwitch.setChecked(isDark);
        subtitleOf(dark).setText(isDark ? R.string.setting_dark_mode_on : R.string.setting_dark_mode_off);
        darkSwitch.setOnCheckedChangeListener((b, checked) -> ThemeManager.setDarkMode(requireContext(), checked));
        dark.setOnClickListener(v -> darkSwitch.toggle());

        // Notifications
        View notif = view.findViewById(R.id.row_notifications);
        setupRow(notif, R.drawable.ic_notifications, R.string.setting_notifications, 0);
        MaterialSwitch notifSwitch = switchOf(notif);
        boolean on = ThemeManager.prefs(requireContext()).getBoolean(KEY_NOTIFICATIONS, true);
        notifSwitch.setChecked(on);
        subtitleOf(notif).setText(on ? R.string.setting_notifications_on : R.string.setting_notifications_off);
        notifSwitch.setOnCheckedChangeListener((b, checked) -> {
            ThemeManager.prefs(requireContext()).edit().putBoolean(KEY_NOTIFICATIONS, checked).apply();
            subtitleOf(notif).setText(checked ? R.string.setting_notifications_on : R.string.setting_notifications_off);
            snackbar(getString(checked ? R.string.notifications_toggled_on : R.string.notifications_toggled_off));
        });
        notif.setOnClickListener(v -> notifSwitch.toggle());

        // Language
        rowLanguage = view.findViewById(R.id.row_language);
        setupRow(rowLanguage, R.drawable.ic_language, R.string.setting_language, 0);
        subtitleOf(rowLanguage).setText(currentLanguage());
        rowLanguage.setOnClickListener(v -> showLanguageDialog());

        // About
        View about = view.findViewById(R.id.row_about);
        setupRow(about, R.drawable.ic_info, R.string.setting_about, R.string.setting_about_sub);
        about.setOnClickListener(v -> showAbout());

        // Logout
        View logout = view.findViewById(R.id.row_logout);
        setupRow(logout, R.drawable.ic_logout, R.string.setting_logout, R.string.setting_logout_sub);
        int error = ContextCompat.getColor(requireContext(), R.color.sb_error);
        ((TextView) logout.findViewById(R.id.row_title)).setTextColor(error);
        ((ImageView) logout.findViewById(R.id.row_icon)).setImageTintList(android.content.res.ColorStateList.valueOf(error));
        logout.findViewById(R.id.row_bubble).setBackgroundTintList(
                android.content.res.ColorStateList.valueOf((error & 0x00FFFFFF) | 0x26000000));
        logout.setOnClickListener(v -> confirmLogout());
    }

    private void setupRow(View row, @DrawableRes int icon, @StringRes int title, @StringRes int subtitle) {
        ((ImageView) row.findViewById(R.id.row_icon)).setImageResource(icon);
        ((TextView) row.findViewById(R.id.row_title)).setText(title);
        TextView sub = subtitleOf(row);
        if (subtitle != 0) sub.setText(subtitle);
        boolean isSwitchRow = row.getId() == R.id.row_dark || row.getId() == R.id.row_notifications;
        row.findViewById(R.id.row_switch).setVisibility(isSwitchRow ? View.VISIBLE : View.GONE);
        row.findViewById(R.id.row_chevron).setVisibility(isSwitchRow ? View.GONE : View.VISIBLE);
    }

    private TextView subtitleOf(View row) {
        return row.findViewById(R.id.row_subtitle);
    }

    private MaterialSwitch switchOf(View row) {
        return row.findViewById(R.id.row_switch);
    }

    // ---------------------------------------------------------------- dialogs

    private String currentLanguage() {
        String[] languages = getResources().getStringArray(R.array.languages);
        int index = ThemeManager.prefs(requireContext()).getInt(KEY_LANGUAGE, 0);
        return languages[Math.max(0, Math.min(index, languages.length - 1))];
    }

    private void showLanguageDialog() {
        String[] languages = getResources().getStringArray(R.array.languages);
        int checked = ThemeManager.prefs(requireContext()).getInt(KEY_LANGUAGE, 0);
        new MaterialAlertDialogBuilder(requireContext())
                .setIcon(R.drawable.ic_language)
                .setTitle(R.string.setting_language)
                .setSingleChoiceItems(languages, checked, (dialog, which) -> {
                    ThemeManager.prefs(requireContext()).edit().putInt(KEY_LANGUAGE, which).apply();
                    subtitleOf(rowLanguage).setText(languages[which]);
                    dialog.dismiss();
                    snackbar(getString(R.string.language_set, languages[which]));
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void showAbout() {
        new MaterialAlertDialogBuilder(requireContext())
                .setIcon(R.drawable.ic_basket)
                .setTitle(R.string.about_title)
                .setMessage(getString(R.string.about_version) + "\n\n" + getString(R.string.about_body))
                .setPositiveButton(R.string.about_close, null)
                .show();
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(requireContext())
                .setIcon(R.drawable.ic_logout)
                .setTitle(R.string.logout_title)
                .setMessage(R.string.logout_message)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.logout_confirm, (d, w) -> {
                    Intent intent = new Intent(requireContext(), SplashActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .show();
    }

    // ---------------------------------------------------------------- toolbar menu

    private void addMenu() {
        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.menu_profile, menu);
                UiUtils.tintMenu(menu, ContextCompat.getColor(requireContext(), R.color.white));
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.action_profile_settings) {
                    scroll.smoothScrollTo(0, settingsTitle.getTop() - UiUtils.dp(requireContext(), 8));
                    return true;
                } else if (item.getItemId() == R.id.action_profile_about) {
                    showAbout();
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    private void snackbar(String text) {
        if (getActivity() instanceof MainActivity) ((MainActivity) getActivity()).snackbar(text).show();
    }
}
