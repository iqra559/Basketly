package com.example.basketly.ui.meals;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.basketly.R;
import com.example.basketly.data.DataRepository;
import com.example.basketly.data.DayPlan;
import com.example.basketly.util.UiUtils;
import com.google.android.material.card.MaterialCardView;

/** Seven day cards (Mon–Sun); today gets an orange outline and a "Today" badge. */
public class DayPlanAdapter extends RecyclerView.Adapter<DayPlanAdapter.Holder> {

    public interface OnDayClick {
        void onDayClick(int dayIndex);
    }

    private final OnDayClick listener;

    public DayPlanAdapter(OnDayClick listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_day_plan, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Context c = h.itemView.getContext();
        DayPlan plan = DataRepository.get().getDay(position);
        boolean today = position == Week.todayIndex();

        h.dayName.setText(Week.format(position, "EEE"));
        h.dayNumber.setText(Week.format(position, "d"));
        h.month.setText(Week.format(position, "MMM"));
        h.fullName.setText(Week.format(position, "EEEE"));
        h.todayBadge.setVisibility(today ? View.VISIBLE : View.GONE);

        if (today) {
            h.dateBlock.setBackgroundResource(R.drawable.bg_today_block);
            h.dateBlock.setBackgroundTintList(null);
            int white = ContextCompat.getColor(c, R.color.white);
            int muted = ContextCompat.getColor(c, R.color.sb_hero_text_muted);
            h.dayNumber.setTextColor(white);
            h.dayName.setTextColor(muted);
            h.month.setTextColor(muted);
            h.card.setStrokeColor(ContextCompat.getColor(c, R.color.sb_today_stroke));
            h.card.setStrokeWidth(UiUtils.dp(c, 2));
        } else {
            h.dateBlock.setBackgroundResource(R.drawable.bg_rounded_medium);
            h.dateBlock.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(c, R.color.sb_surface_high)));
            h.dayNumber.setTextColor(ContextCompat.getColor(c, R.color.sb_text_primary));
            int secondary = ContextCompat.getColor(c, R.color.sb_text_secondary);
            h.dayName.setTextColor(secondary);
            h.month.setTextColor(secondary);
            h.card.setStrokeWidth(0);
        }

        bindRow(h.breakfast, R.string.meal_breakfast, R.drawable.ic_breakfast, R.color.meal_breakfast, plan.breakfast);
        bindRow(h.lunch, R.string.meal_lunch, R.drawable.ic_lunch, R.color.meal_lunch, plan.lunch);
        bindRow(h.dinner, R.string.meal_dinner, R.drawable.ic_dinner, R.color.meal_dinner, plan.dinner);

        h.card.setContentDescription(c.getString(R.string.cd_edit_day, h.fullName.getText()));
        h.card.setOnClickListener(v -> listener.onDayClick(h.getBindingAdapterPosition()));
    }

    private void bindRow(View row, @StringRes int label, @DrawableRes int icon, @ColorRes int color, String meal) {
        Context c = row.getContext();
        int tint = ContextCompat.getColor(c, color);
        ImageView iconView = row.findViewById(R.id.meal_icon);
        View iconBg = row.findViewById(R.id.meal_icon_bg);
        TextView labelView = row.findViewById(R.id.meal_label);
        TextView name = row.findViewById(R.id.meal_name);

        iconView.setImageResource(icon);
        iconView.setImageTintList(ColorStateList.valueOf(tint));
        iconBg.setBackgroundTintList(ColorStateList.valueOf((tint & 0x00FFFFFF) | 0x26000000));
        labelView.setText(label);

        boolean planned = meal != null && !meal.trim().isEmpty();
        name.setText(planned ? meal : c.getString(R.string.meal_not_planned));
        name.setTextColor(ContextCompat.getColor(c, planned ? R.color.sb_text_primary : R.color.sb_text_secondary));
        name.setAlpha(planned ? 1f : 0.7f);
    }

    @Override
    public int getItemCount() {
        return 7;
    }

    static class Holder extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final View dateBlock, breakfast, lunch, dinner;
        final TextView dayName, dayNumber, month, fullName, todayBadge;

        Holder(View v) {
            super(v);
            card = v.findViewById(R.id.day_card);
            dateBlock = v.findViewById(R.id.day_date_block);
            dayName = v.findViewById(R.id.day_name);
            dayNumber = v.findViewById(R.id.day_number);
            month = v.findViewById(R.id.day_month);
            fullName = v.findViewById(R.id.day_full_name);
            todayBadge = v.findViewById(R.id.day_today_badge);
            breakfast = v.findViewById(R.id.row_breakfast);
            lunch = v.findViewById(R.id.row_lunch);
            dinner = v.findViewById(R.id.row_dinner);
        }
    }
}
