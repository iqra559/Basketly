package com.example.basketly.ui.grocery;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.example.basketly.R;
import com.example.basketly.data.GroceryItem;
import com.example.basketly.util.Format;
import com.example.basketly.util.UiUtils;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.ArrayList;
import java.util.List;

/** Grocery item rows with a checkbox and a favorite heart. Sorting animates rows into place. */
public class GroceryItemAdapter extends RecyclerView.Adapter<GroceryItemAdapter.Holder> {

    public interface Listener {
        void onCheckedChanged(GroceryItem item);

        void onFavoriteChanged(GroceryItem item);
    }

    private static final float DONE_ALPHA = 0.45f;

    private final List<GroceryItem> items = new ArrayList<>();
    private final boolean showCategory;
    private final Listener listener;

    public GroceryItemAdapter(boolean showCategory, Listener listener) {
        this.showCategory = showCategory;
        this.listener = listener;
        setHasStableIds(true);
    }

    /** Replaces the list; DiffUtil turns the change into move/insert/remove animations. */
    public void submit(List<GroceryItem> newItems) {
        final List<GroceryItem> old = new ArrayList<>(items);
        DiffUtil.DiffResult diff = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() {
                return old.size();
            }

            @Override
            public int getNewListSize() {
                return newItems.size();
            }

            @Override
            public boolean areItemsTheSame(int o, int n) {
                return old.get(o).id == newItems.get(n).id;
            }

            @Override
            public boolean areContentsTheSame(int o, int n) {
                return false; // items are mutable objects; always rebind so values stay fresh
            }
        });
        items.clear();
        items.addAll(newItems);
        diff.dispatchUpdatesTo(this);
    }

    @Override
    public long getItemId(int position) {
        return items.get(position).id;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_grocery, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        GroceryItem item = items.get(position);
        Context c = h.itemView.getContext();
        int fg = ContextCompat.getColor(c, item.category.foregroundColor);

        h.bubble.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(c, item.category.backgroundColor)));
        h.icon.setImageResource(item.category.iconRes);
        h.icon.setImageTintList(ColorStateList.valueOf(fg));
        h.name.setText(item.name);
        h.meta.setText(showCategory
                ? c.getString(R.string.items_meta, item.quantity, c.getString(item.category.nameRes))
                : item.quantity);
        h.price.setText(Format.price(item.price));

        h.check.setOnCheckedChangeListener(null);
        h.check.setChecked(item.checked);
        applyDoneStyle(h, item.checked, false);
        h.check.setOnCheckedChangeListener((button, isChecked) -> {
            item.checked = isChecked;
            applyDoneStyle(h, isChecked, true);
            listener.onCheckedChanged(item);
        });
        h.card.setOnClickListener(v -> h.check.toggle());

        bindHeart(h, item);
        h.favorite.setOnClickListener(v -> {
            item.favorite = !item.favorite;
            bindHeart(h, item);
            UiUtils.pop(h.favorite);
            listener.onFavoriteChanged(item);
        });
    }

    private void bindHeart(Holder h, GroceryItem item) {
        Context c = h.itemView.getContext();
        h.favorite.setImageResource(item.favorite ? R.drawable.ic_heart_filled : R.drawable.ic_heart);
        h.favorite.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(c,
                item.favorite ? R.color.sb_error : R.color.sb_text_secondary)));
        h.favorite.setContentDescription(c.getString(item.favorite ? R.string.cd_unfavorite : R.string.cd_favorite));
    }

    private void applyDoneStyle(Holder h, boolean done, boolean animate) {
        if (done) {
            h.name.setPaintFlags(h.name.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            h.name.setPaintFlags(h.name.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        }
        float alpha = done ? DONE_ALPHA : 1f;
        View[] fading = {h.name, h.meta, h.price, h.bubble};
        for (View v : fading) {
            if (animate) v.animate().alpha(alpha).setDuration(200).start();
            else v.setAlpha(alpha);
        }
        if (animate && done) UiUtils.pop(h.check);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final MaterialCheckBox check;
        final View bubble;
        final ImageView icon;
        final TextView name, meta, price;
        final ImageButton favorite;

        Holder(View v) {
            super(v);
            card = v.findViewById(R.id.item_card);
            check = v.findViewById(R.id.item_check);
            bubble = v.findViewById(R.id.item_bubble);
            icon = v.findViewById(R.id.item_icon);
            name = v.findViewById(R.id.item_name);
            meta = v.findViewById(R.id.item_meta);
            price = v.findViewById(R.id.item_price);
            favorite = v.findViewById(R.id.item_favorite);
        }
    }
}
