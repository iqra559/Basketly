package com.example.basketly.ui.grocery;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.basketly.R;
import com.example.basketly.data.Category;
import com.example.basketly.data.DataRepository;
import com.google.android.material.card.MaterialCardView;

/** The 2-column grid of category tiles. */
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.Holder> {

    public interface OnCategoryClick {
        void onCategoryClick(Category category, View card);
    }

    private final Category[] categories = Category.values();
    private final OnCategoryClick listener;

    public CategoryAdapter(OnCategoryClick listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category_card, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Category category = categories[position];
        Context c = h.itemView.getContext();
        int bg = ContextCompat.getColor(c, category.backgroundColor);
        int fg = ContextCompat.getColor(c, category.foregroundColor);
        int bubble = ContextCompat.getColor(c, category.bubbleColor);

        h.card.setCardBackgroundColor(bg);
        h.card.setRippleColor(ColorStateList.valueOf((fg & 0x00FFFFFF) | 0x33000000));
        h.icon.setImageResource(category.iconRes);
        h.icon.setImageTintList(ColorStateList.valueOf(fg));
        h.decor.setImageResource(category.iconRes);
        h.decor.setImageTintList(ColorStateList.valueOf(fg));
        h.bubble.setBackgroundTintList(ColorStateList.valueOf(bubble));
        h.count.setBackgroundTintList(ColorStateList.valueOf(bubble));
        h.count.setTextColor(fg);
        h.arrow.setBackgroundTintList(ColorStateList.valueOf(fg));
        h.arrowIcon.setImageTintList(ColorStateList.valueOf(bg));

        int count = DataRepository.get().countIn(category);
        h.name.setText(category.nameRes);
        h.tagline.setText(category.taglineRes);
        h.count.setText(c.getResources().getQuantityString(R.plurals.item_count, count, count));
        h.card.setContentDescription(c.getString(category.nameRes) + ", " + h.count.getText());
        h.card.setOnClickListener(v -> listener.onCategoryClick(category, h.card));
    }

    @Override
    public int getItemCount() {
        return categories.length;
    }

    static class Holder extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final ImageView icon, decor, arrowIcon;
        final View bubble, arrow;
        final TextView name, tagline, count;

        Holder(View v) {
            super(v);
            card = v.findViewById(R.id.category_card);
            icon = v.findViewById(R.id.category_icon);
            decor = v.findViewById(R.id.category_decor);
            bubble = v.findViewById(R.id.category_icon_bubble);
            arrow = v.findViewById(R.id.category_arrow);
            arrowIcon = v.findViewById(R.id.category_arrow_icon);
            name = v.findViewById(R.id.category_name);
            tagline = v.findViewById(R.id.category_tagline);
            count = v.findViewById(R.id.category_count);
        }
    }
}
