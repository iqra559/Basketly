package com.example.basketly.ui.favorites;

import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.basketly.MainActivity;
import com.example.basketly.R;
import com.example.basketly.data.DataRepository;
import com.example.basketly.data.GroceryItem;
import com.example.basketly.data.Recipe;
import com.example.basketly.util.UiUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

/** Favorites tab: saved recipes and hearted groceries, filterable, swipe to remove with Undo. */
public class FavoritesFragment extends Fragment implements FavoritesAdapter.Listener {

    private static final int FILTER_ALL = 0, FILTER_ITEMS = 1, FILTER_RECIPES = 2;

    private final DataRepository repo = DataRepository.get();
    private FavoritesAdapter adapter;
    private RecyclerView list;
    private View emptyState;
    private TextView subtitle;
    private int filter = FILTER_ALL;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorites, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        list = view.findViewById(R.id.fav_list);
        emptyState = view.findViewById(R.id.fav_empty);
        subtitle = view.findViewById(R.id.hero_subtitle);

        UiUtils.applyBottomInset(view.findViewById(R.id.fav_scroll));
        setupEmptyState();

        adapter = new FavoritesAdapter(this);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);
        attachSwipe();

        ChipGroup chips = view.findViewById(R.id.fav_filter);
        chips.setOnCheckedStateChangeListener((group, ids) -> {
            if (ids.isEmpty()) return;
            int id = ids.get(0);
            filter = id == R.id.filter_items ? FILTER_ITEMS : id == R.id.filter_recipes ? FILTER_RECIPES : FILTER_ALL;
            refresh();
            list.scheduleLayoutAnimation();
        });

        refresh();
        list.scheduleLayoutAnimation();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (adapter != null) refresh(); // hearts may have changed on the Grocery tab
    }

    private void setupEmptyState() {
        ((ImageView) emptyState.findViewById(R.id.empty_icon)).setImageResource(R.drawable.ic_heart_filled);
        ((TextView) emptyState.findViewById(R.id.empty_title)).setText(R.string.fav_empty_title);
        ((TextView) emptyState.findViewById(R.id.empty_message)).setText(R.string.fav_empty_message);
        MaterialButton action = emptyState.findViewById(R.id.empty_action);
        action.setText(R.string.fav_empty_action);
        action.setIconResource(R.drawable.ic_basket);
        action.setVisibility(View.VISIBLE);
        action.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) ((MainActivity) getActivity()).selectTab(R.id.nav_grocery);
        });
    }

    private void refresh() {
        List<GroceryItem> items = repo.getFavoriteItems();
        List<Recipe> recipes = repo.getFavoriteRecipes();
        List<FavoritesAdapter.Row> rows = new ArrayList<>();

        if (filter != FILTER_ITEMS && !recipes.isEmpty()) {
            if (filter == FILTER_ALL) rows.add(FavoritesAdapter.Row.header(R.string.fav_section_recipes, recipes.size()));
            for (Recipe r : recipes) rows.add(FavoritesAdapter.Row.recipe(r));
        }
        if (filter != FILTER_RECIPES && !items.isEmpty()) {
            if (filter == FILTER_ALL) rows.add(FavoritesAdapter.Row.header(R.string.fav_section_items, items.size()));
            for (GroceryItem i : items) rows.add(FavoritesAdapter.Row.item(i));
        }
        adapter.submitList(rows);

        int total = repo.favoritesCount();
        subtitle.setText(getResources().getQuantityString(R.plurals.fav_hero_subtitle, total, total));
        boolean empty = rows.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        list.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    // ---------------------------------------------------------------- removal

    @Override
    public void onRemove(FavoritesAdapter.Row row) {
        if (row.type == FavoritesAdapter.TYPE_RECIPE) {
            int index = repo.getFavoriteRecipes().indexOf(row.recipe);
            repo.removeFavoriteRecipe(row.recipe);
            refresh();
            undoSnackbar(row.label(), () -> {
                repo.restoreFavoriteRecipe(row.recipe, index);
                refresh();
            });
        } else if (row.type == FavoritesAdapter.TYPE_ITEM) {
            row.item.favorite = false;
            refresh();
            undoSnackbar(row.label(), () -> {
                row.item.favorite = true;
                refresh();
            });
        }
    }

    @Override
    public void onItemClick(GroceryItem item) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).snackbar(getString(R.string.items_meta, item.quantity,
                    getString(item.category.nameRes))).show();
        }
    }

    private void undoSnackbar(String name, Runnable undo) {
        if (!(getActivity() instanceof MainActivity)) return;
        ((MainActivity) getActivity()).snackbar(getString(R.string.fav_removed, name))
                .setAction(R.string.action_undo, v -> undo.run())
                .show();
    }

    // ---------------------------------------------------------------- swipe

    private void attachSwipe() {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public int getSwipeDirs(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh) {
                return vh instanceof FavoritesAdapter.HeaderHolder ? 0 : super.getSwipeDirs(rv, vh);
            }

            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int direction) {
                int pos = vh.getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) onRemove(adapter.rowAt(pos));
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh,
                                    float dX, float dY, int state, boolean active) {
                View v = vh.itemView;
                if (dX != 0 && !(vh instanceof FavoritesAdapter.HeaderHolder)) {
                    int margin = UiUtils.dp(rv.getContext(), 16);
                    int top = v.getTop() + UiUtils.dp(rv.getContext(), 6);
                    int bottom = v.getBottom() - UiUtils.dp(rv.getContext(), 6);
                    Drawable bg = ContextCompat.getDrawable(rv.getContext(), R.drawable.bg_swipe_delete);
                    Drawable icon = ContextCompat.getDrawable(rv.getContext(), R.drawable.ic_delete);
                    if (bg != null && icon != null) {
                        boolean right = dX > 0;
                        int left = right ? margin : (int) (v.getRight() + dX);
                        int rightEdge = right ? (int) (v.getLeft() + dX) : v.getRight() - margin;
                        bg.setBounds(left, top, rightEdge, bottom);
                        bg.draw(c);
                        int size = UiUtils.dp(rv.getContext(), 24);
                        int cy = (top + bottom) / 2;
                        int ix = right ? margin + UiUtils.dp(rv.getContext(), 24)
                                : v.getRight() - margin - UiUtils.dp(rv.getContext(), 24) - size;
                        icon = icon.mutate();
                        icon.setTint(ContextCompat.getColor(rv.getContext(), R.color.white));
                        icon.setBounds(ix, cy - size / 2, ix + size, cy + size / 2);
                        if (Math.abs(dX) > size + UiUtils.dp(rv.getContext(), 40)) icon.draw(c);
                    }
                }
                super.onChildDraw(c, rv, vh, dX, dY, state, active);
            }
        };
        new ItemTouchHelper(callback).attachToRecyclerView(list);
    }
}
