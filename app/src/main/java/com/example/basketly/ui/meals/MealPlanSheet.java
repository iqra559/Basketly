package com.example.basketly.ui.meals;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import com.example.basketly.R;
import com.example.basketly.data.DataRepository;
import com.example.basketly.data.DayPlan;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

/** Bottom sheet with three TextInputLayouts to add or edit the meals of one day. */
final class MealPlanSheet {

    interface OnChanged {
        void onChanged(int dayIndex, DayPlan plan, boolean cleared);
    }

    private MealPlanSheet() {
    }

    static void show(Context context, int dayIndex, OnChanged callback) {
        BottomSheetDialog dialog = new BottomSheetDialog(context);
        View view = LayoutInflater.from(context).inflate(R.layout.bottom_sheet_meal, null, false);
        dialog.setContentView(view);
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        dialog.getBehavior().setSkipCollapsed(true);

        String dayName = Week.format(dayIndex, "EEEE");
        ((TextView) view.findViewById(R.id.sheet_title)).setText(context.getString(R.string.sheet_title, dayName));
        ((TextView) view.findViewById(R.id.sheet_subtitle)).setText(Week.format(dayIndex, "MMMM d"));
        ((TextView) view.findViewById(R.id.sheet_day_short)).setText(Week.format(dayIndex, "EEE"));
        ((TextView) view.findViewById(R.id.sheet_day_number)).setText(Week.format(dayIndex, "d"));

        TextInputEditText breakfast = view.findViewById(R.id.sheet_breakfast);
        TextInputEditText lunch = view.findViewById(R.id.sheet_lunch);
        TextInputEditText dinner = view.findViewById(R.id.sheet_dinner);
        TextInputEditText[] fields = {breakfast, lunch, dinner};

        DayPlan current = DataRepository.get().getDay(dayIndex);
        breakfast.setText(current.breakfast);
        lunch.setText(current.lunch);
        dinner.setText(current.dinner);

        // Quick idea chips fill the focused field, or the first empty one.
        ChipGroup ideas = view.findViewById(R.id.sheet_ideas);
        for (String idea : context.getResources().getStringArray(R.array.meal_ideas)) {
            Chip chip = (Chip) LayoutInflater.from(context).inflate(R.layout.item_idea_chip, ideas, false);
            chip.setText(idea);
            chip.setOnClickListener(v -> {
                TextInputEditText target = null;
                for (TextInputEditText f : fields) if (f.hasFocus()) target = f;
                if (target == null) {
                    for (TextInputEditText f : fields) {
                        if (text(f).isEmpty()) {
                            target = f;
                            break;
                        }
                    }
                }
                if (target == null) target = dinner;
                target.setText(idea);
                target.setSelection(idea.length());
            });
            ideas.addView(chip);
        }

        view.findViewById(R.id.sheet_clear).setOnClickListener(v -> {
            DayPlan empty = new DayPlan();
            DataRepository.get().setDay(dayIndex, empty);
            dialog.dismiss();
            callback.onChanged(dayIndex, empty, true);
        });

        view.findViewById(R.id.sheet_save).setOnClickListener(v -> {
            DayPlan plan = new DayPlan(text(breakfast), text(lunch), text(dinner));
            DataRepository.get().setDay(dayIndex, plan);
            dialog.dismiss();
            callback.onChanged(dayIndex, plan, false);
        });

        dialog.show();
    }

    private static String text(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }
}
