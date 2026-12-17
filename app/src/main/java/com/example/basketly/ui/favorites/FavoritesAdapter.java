package com.example.basketly.ui.favorites;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.basketly.R;
import com.example.basketly.data.GroceryItem;
import com.example.basketly.data.Recipe;
import com.example.basketly.util.Format;
import com.example.basketly.util.UiUtils;

/** Mixed list: section headers, saved recipe cards and favorite grocery rows. */
public class FavoritesAdapter extends ListAdapter<FavoritesAdapter.Row, RecyclerView.ViewHolder> {

    static final int TYPE_HEADER = 0;
    static final int TYPE_RECIPE = 1;
    static final int TYPE_ITEM = 2;

    public interface Listener {
        void onRemove(Row row);

        void onItemClick(GroceryItem item);
    }

    /** One entry in the list. Exactly one of header / recipe / item is set. */
    public static final class Row {
        final int type;
        @StringRes final int header;
        final int count;
        final Recipe recipe;
        final GroceryItem item;

        private Row(int type, int header, int count, Recipe recipe, GroceryItem item) {
            this.type = type;
            this.header = header;
            this.count = count;
            this.recipe = recipe;
            this.item = item;
        }

        static Row header(@StringRes int title, int count) {
            return new Row(TYPE_HEADER, title, count, null, null);
        }

        static Row recipe(Recipe r) {
            return new Row(TYPE_RECIPE, 0, 0, r, null);
        }

        static Row item(GroceryItem i) {
            return new Row(TYPE_ITEM, 0, 0, null, i);
        }

        String key() {
            if (type == TYPE_HEADER) return "h" + header;
            if (type == TYPE_RECIPE) return "r" + recipe.id;
            return "i" + item.id;
        }

        String label() {
            return recipe != null ? recipe.name : item != null ? item.name : "";
        }
    }

    private static final DiffUtil.ItemCallback<Row> DIFF = new DiffUtil.ItemCallback<Row>() {
        @Override
        public boolean areItemsTheSame(@NonNull Row a, @NonNull Row b) {
            return a.key().equals(b.key());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Row a, @NonNull Row b) {
            return a.count == b.count && a.type != TYPE_ITEM;
        }
    };

    private final Listener listener;

    public FavoritesAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    public Row rowAt(int position) {
        return getItem(position);
    }

    @Override
    public int getItemViewType(int position) {
        return getItem(position).type;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inf = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_HEADER) return new HeaderHolder(inf.inflate(R.layout.item_fav_header, parent, false));
        if (viewType == TYPE_RECIPE) return new RecipeHolder(inf.inflate(R.layout.item_fav_recipe, parent, false));
        return new ItemHolder(inf.inflate(R.layout.item_grocery, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Row row = getItem(position);
        Context c = holder.itemView.getContext();
        if (holder instanceof HeaderHolder) {
            HeaderHolder h = (HeaderHolder) holder;
            h.title.setText(row.header);
            h.count.setText(String.valueOf(row.count));
        } else if (holder instanceof RecipeHolder) {
            RecipeHolder h = (RecipeHolder) holder;
            Recipe r = row.recipe;
            int fg = ContextCompat.getColor(c, r.mainCategory.foregroundColor);
            h.tile.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(c, r.mainCategory.backgroundColor)));
            h.icon.setImageResource(r.mainCategory.iconRes);
            h.icon.setImageTintList(ColorStateList.valueOf(fg));
            h.decor.setImageResource(r.mainCategory.iconRes);
            h.decor.setImageTintList(ColorStateList.valueOf(fg));
            h.category.setText(r.mainCategory.nameRes);
            h.category.setTextColor(fg);
            h.name.setText(r.name);
            h.minutes.setText(c.getString(R.string.recipe_minutes, r.minutes));
            h.calories.setText(c.getString(R.string.recipe_calories, r.calories));
            h.ingredients.setText(c.getString(R.string.recipe_ingredients, r.ingredients));
            h.heart.setContentDescription(c.getString(R.string.cd_remove_favorite, r.name));
            h.heart.setOnClickListener(v -> removeWithPop(v, holder));
        } else {
            ItemHolder h = (ItemHolder) holder;
            GroceryItem item = row.item;
            int fg = ContextCompat.getColor(c, item.category.foregroundColor);
            h.check.setVisibility(View.GONE);
            h.bubble.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(c, item.category.backgroundColor)));
            h.icon.setImageResource(item.category.iconRes);
            h.icon.setImageTintList(ColorStateList.valueOf(fg));
            h.name.setText(item.name);
            h.meta.setText(c.getString(R.string.items_meta, item.quantity, c.getString(item.category.nameRes)));
            h.price.setText(Format.price(item.price));
            h.heart.setImageResource(R.drawable.ic_heart_filled);
            h.heart.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(c, R.color.sb_error)));
            h.heart.setContentDescription(c.getString(R.string.cd_remove_favorite, item.name));
            h.heart.setOnClickListener(v -> removeWithPop(v, holder));
            h.itemView.setOnClickListener(v -> listener.onItemClick(item));
        }
    }

    private void removeWithPop(View heart, RecyclerView.ViewHolder holder) {
        UiUtils.pop(heart);
        heart.postDelayed(() -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) listener.onRemove(getItem(pos));
        }, 180);
    }

    static class HeaderHolder extends RecyclerView.ViewHolder {
        final TextView title, count;

        HeaderHolder(View v) {
            super(v);
            title = v.findViewById(R.id.header_title);
            count = v.findViewById(R.id.header_count);
        }
    }

    static class RecipeHolder extends RecyclerView.ViewHolder {
        final View tile;
        final ImageView icon, decor;
        final TextView category, name, minutes, calories, ingredients;
        final ImageButton heart;

        RecipeHolder(View v) {
            super(v);
            tile = v.findViewById(R.id.recipe_tile);
            icon = v.findViewById(R.id.recipe_icon);
            decor = v.findViewById(R.id.recipe_decor);
            category = v.findViewById(R.id.recipe_category);
            name = v.findViewById(R.id.recipe_name);
            minutes = v.findViewById(R.id.recipe_minutes);
            calories = v.findViewById(R.id.recipe_calories);
            ingredients = v.findViewById(R.id.recipe_ingredients);
            heart = v.findViewById(R.id.recipe_favorite);
        }
    }

    static class ItemHolder extends RecyclerView.ViewHolder {
        final View check, bubble;
        final ImageView icon;
        final TextView name, meta, price;
        final ImageButton heart;

        ItemHolder(View v) {
            super(v);
            check = v.findViewById(R.id.item_check);
            bubble = v.findViewById(R.id.item_bubble);
            icon = v.findViewById(R.id.item_icon);
            name = v.findViewById(R.id.item_name);
            meta = v.findViewById(R.id.item_meta);
            price = v.findViewById(R.id.item_price);
            heart = v.findViewById(R.id.item_favorite);
        }
    }
}
