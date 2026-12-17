package com.example.basketly.ui.meals;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.example.basketly.MainActivity;
import com.example.basketly.R;
import com.example.basketly.data.DataRepository;
import com.example.basketly.data.DayPlan;
import com.example.basketly.util.UiUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.CircularProgressIndicator;

/**
 * Meal Planner tab: week strip, weekly progress, an empty state and one card per day.
 * Tapping a day opens a bottom sheet to plan breakfast, lunch and dinner.
 */
public class MealPlannerFragment extends Fragment {

    private static final int MEALS_PER_WEEK = 21;

    private final DataRepository repo = DataRepository.get();
    private final View[] stripDays = new View[7];
    private DayPlanAdapter adapter;
    private RecyclerView daysList;
    private CircularProgressIndicator progress;
    private TextView percent, count;
    private View emptyState;
    private MaterialButton clearWeek;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_meal_planner, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        progress = view.findViewById(R.id.meals_progress);
        percent = view.findViewById(R.id.meals_percent);
        count = view.findViewById(R.id.meals_count);
        emptyState = view.findViewById(R.id.meals_empty);
        clearWeek = view.findViewById(R.id.clear_week);
        daysList = view.findViewById(R.id.days_list);

        ((TextView) view.findViewById(R.id.hero_range)).setText(getString(R.string.meals_week_range,
                Week.format(0, "MMM d"), Week.format(6, "MMM d")));

        buildWeekStrip(view.findViewById(R.id.week_strip));
        setupEmptyState();

        adapter = new DayPlanAdapter(this::openDay);
        daysList.setLayoutManager(new LinearLayoutManager(requireContext()));
        daysList.setAdapter(adapter);
        if (daysList.getItemAnimator() instanceof SimpleItemAnimator) {
            ((SimpleItemAnimator) daysList.getItemAnimator()).setSupportsChangeAnimations(false);
        }

        clearWeek.setOnClickListener(v -> confirmClearWeek());

        NestedScrollView scroll = view.findViewById(R.id.meals_scroll);
        UiUtils.applyBottomInset(scroll);
        ViewCompat.requestApplyInsets(view);

        refresh(false);
        daysList.scheduleLayoutAnimation();
    }

    private void buildWeekStrip(LinearLayout strip) {
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (int i = 0; i < 7; i++) {
            View day = inflater.inflate(R.layout.item_week_strip_day, strip, false);
            final int index = i;
            ((TextView) day.findViewById(R.id.strip_letter)).setText(Week.format(i, "EEEEE"));
            TextView date = day.findViewById(R.id.strip_date);
            date.setText(Week.format(i, "d"));
            if (i == Week.todayIndex()) {
                date.setBackgroundResource(R.drawable.bg_today_circle);
                date.setTextColor(ContextCompat.getColor(requireContext(), R.color.sunrise_orange_deep));
            }
            day.setContentDescription(Week.format(i, "EEEE d MMMM"));
            day.setOnClickListener(v -> openDay(index));
            strip.addView(day);
            stripDays[i] = day;
        }
    }

    private void setupEmptyState() {
        ((ImageView) emptyState.findViewById(R.id.empty_icon)).setImageResource(R.drawable.ic_restaurant);
        ((TextView) emptyState.findViewById(R.id.empty_title)).setText(R.string.meals_empty_title);
        ((TextView) emptyState.findViewById(R.id.empty_message)).setText(R.string.meals_empty_message);
        MaterialButton action = emptyState.findViewById(R.id.empty_action);
        action.setText(R.string.meals_empty_action);
        action.setIconResource(R.drawable.ic_add);
        action.setVisibility(View.VISIBLE);
        action.setOnClickListener(v -> openDay(Week.todayIndex()));
    }

    private void refresh(boolean animate) {
        int planned = repo.plannedMealsCount();
        progress.setProgressCompat(planned, animate);
        percent.setText(getString(R.string.meals_progress_percent, Math.round(planned * 100f / MEALS_PER_WEEK)));
        count.setText(getString(R.string.meals_progress, planned, MEALS_PER_WEEK));

        boolean empty = planned == 0;
        if (empty && emptyState.getVisibility() != View.VISIBLE) {
            emptyState.setAlpha(0f);
            emptyState.setVisibility(View.VISIBLE);
            emptyState.animate().alpha(1f).setDuration(350).start();
        } else if (!empty) {
            emptyState.setVisibility(View.GONE);
        }
        clearWeek.setVisibility(empty ? View.GONE : View.VISIBLE);

        for (int i = 0; i < 7; i++) updateStripDots(i);
    }

    private void updateStripDots(int index) {
        DayPlan plan = repo.getDay(index);
        View day = stripDays[index];
        tintDot(day.findViewById(R.id.strip_dot_1), plan.breakfast);
        tintDot(day.findViewById(R.id.strip_dot_2), plan.lunch);
        tintDot(day.findViewById(R.id.strip_dot_3), plan.dinner);
    }

    private void tintDot(View dot, String meal) {
        boolean planned = meal != null && !meal.trim().isEmpty();
        @ColorRes int color = planned ? R.color.white : R.color.sb_glass;
        dot.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), color)));
    }

    private void openDay(int index) {
        if (index < 0) return;
        MealPlanSheet.show(requireContext(), index, (dayIndex, plan, cleared) -> {
            adapter.notifyItemChanged(dayIndex);
            refresh(true);
            String day = Week.format(dayIndex, "EEEE");
            int message = cleared ? R.string.sheet_day_cleared
                    : plan.plannedCount() == 3 ? R.string.sheet_saved : R.string.sheet_saved_partial;
            snackbar(getString(message, day));
        });
    }

    private void confirmClearWeek() {
        new MaterialAlertDialogBuilder(requireContext())
                .setIcon(R.drawable.ic_delete)
                .setTitle(R.string.meals_clear_title)
                .setMessage(R.string.meals_clear_message)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.meals_clear_confirm, (d, w) -> {
                    DayPlan[] backup = new DayPlan[7];
                    for (int i = 0; i < 7; i++) backup[i] = repo.getDay(i);
                    repo.clearWeek();
                    adapter.notifyItemRangeChanged(0, 7);
                    refresh(true);
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).snackbar(getString(R.string.meals_cleared))
                                .setAction(R.string.action_undo, v -> {
                                    for (int i = 0; i < 7; i++) repo.setDay(i, backup[i]);
                                    adapter.notifyItemRangeChanged(0, 7);
                                    refresh(true);
                                })
                                .show();
                    }
                })
                .show();
    }

    private void snackbar(String text) {
        if (getActivity() instanceof MainActivity) ((MainActivity) getActivity()).snackbar(text).show();
    }
}
