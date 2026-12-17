package com.example.basketly.ui.grocery;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.MenuProvider;
import androidx.core.view.ViewCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.example.basketly.MainActivity;
import com.example.basketly.R;
import com.example.basketly.data.Category;
import com.example.basketly.data.DataRepository;
import com.example.basketly.data.GroceryItem;
import com.example.basketly.data.SortMode;
import com.example.basketly.util.Format;
import com.example.basketly.util.UiUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.Calendar;

/**
 * Grocery tab: greeting hero, weekly summary, category grid, a tip and the full basket list.
 */
public class GroceryListFragment extends Fragment implements GroceryItemAdapter.Listener {

    private final DataRepository repo = DataRepository.get();

    private TextView heroSubtitle, toBuy, inBasket, total, progressLabel, categoriesHint;
    private LinearProgressIndicator progress;
    private MaterialButton sortButton;
    private RecyclerView categoriesList, basketList;
    private CategoryAdapter categoryAdapter;
    private GroceryItemAdapter itemAdapter;
    private boolean firstResume = true;
    private ExtendedFloatingActionButton fab;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_grocery_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        heroSubtitle = view.findViewById(R.id.hero_subtitle);
        toBuy = view.findViewById(R.id.summary_to_buy);
        inBasket = view.findViewById(R.id.summary_in_basket);
        total = view.findViewById(R.id.summary_total);
        progress = view.findViewById(R.id.summary_progress);
        progressLabel = view.findViewById(R.id.summary_progress_label);
        categoriesHint = view.findViewById(R.id.categories_hint);
        sortButton = view.findViewById(R.id.sort_button);
        categoriesList = view.findViewById(R.id.categories_list);
        basketList = view.findViewById(R.id.basket_list);
        NestedScrollView scroll = view.findViewById(R.id.grocery_scroll);
        fab = view.findViewById(R.id.fab_add);

        ((TextView) view.findViewById(R.id.hero_greeting)).setText(greeting());
        categoriesHint.setText(getString(R.string.section_categories_hint, Category.values().length));

        categoryAdapter = new CategoryAdapter(this::openCategory);
        categoriesList.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        categoriesList.setAdapter(categoryAdapter);
        if (categoriesList.getItemAnimator() instanceof SimpleItemAnimator) {
            ((SimpleItemAnimator) categoriesList.getItemAnimator()).setSupportsChangeAnimations(false);
        }

        itemAdapter = new GroceryItemAdapter(true, this);
        basketList.setLayoutManager(new LinearLayoutManager(requireContext()));
        basketList.setAdapter(itemAdapter);
        RecyclerView.ItemAnimator animator = basketList.getItemAnimator();
        if (animator instanceof SimpleItemAnimator) {
            ((SimpleItemAnimator) animator).setSupportsChangeAnimations(false);
            animator.setMoveDuration(350);
        }

        fab.setOnClickListener(v -> showAddDialog());
        sortButton.setOnClickListener(v -> showSort(sortButton));

        // Extended FAB tucks in while scrolling down and grows back when scrolling up.
        scroll.setOnScrollChangeListener((NestedScrollView.OnScrollChangeListener) (v, x, y, oldX, oldY) -> {
            if (y > oldY + 6 && fab.isExtended()) fab.shrink();
            else if (y < oldY - 6 && !fab.isExtended()) fab.extend();
        });

        UiUtils.applyBottomInset(scroll);
        UiUtils.applyBottomInsetMargin(fab);
        ViewCompat.requestApplyInsets(view);

        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.menu_grocery, menu);
                UiUtils.tintMenu(menu, ContextCompat.getColor(requireContext(), R.color.white));
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.action_add_item) {
                    showAddDialog();
                    return true;
                } else if (id == R.id.action_sort) {
                    View anchor = requireActivity().findViewById(R.id.action_sort);
                    showSort(anchor != null ? anchor : sortButton);
                    return true;
                } else if (id == R.id.action_settings) {
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).selectTab(R.id.nav_profile);
                    }
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    @Override
    public void onResume() {
        super.onResume();
        // Coming back from a category screen: counts, ticks and favorites may have changed.
        refreshSummary(!firstResume);
        categoryAdapter.notifyItemRangeChanged(0, categoryAdapter.getItemCount());
        itemAdapter.submit(repo.getItems());
        updateSortLabel();
        if (firstResume) {
            categoriesList.scheduleLayoutAnimation();
            basketList.scheduleLayoutAnimation();
        }
        firstResume = false;
    }

    private String greeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) return getString(R.string.greeting_morning);
        if (hour < 17) return getString(R.string.greeting_afternoon);
        return getString(R.string.greeting_evening);
    }

    private void refreshSummary(boolean animate) {
        int all = repo.totalCount();
        int done = repo.checkedCount();
        int left = all - done;
        heroSubtitle.setText(getResources().getQuantityString(R.plurals.grocery_hero_subtitle, left, left));
        toBuy.setText(String.valueOf(left));
        inBasket.setText(String.valueOf(done));
        total.setText(Format.price(repo.estimatedTotal()));
        progress.setMax(Math.max(all, 1));
        progress.setProgressCompat(done, animate);
        progressLabel.setText(getString(R.string.summary_progress, done, all));
    }

    private void updateSortLabel() {
        SortMode mode = repo.getSortMode();
        sortButton.setText(getString(R.string.sort_label, getString(mode.labelRes)));
    }

    private void showSort(View anchor) {
        SortMenu.show(requireContext(), anchor, mode -> {
            itemAdapter.submit(repo.getItems());
            updateSortLabel();
            snackbar(getString(R.string.sorted_by, getString(mode.labelRes).toLowerCase()));
        });
    }

    private void showAddDialog() {
        AddItemDialog.show(requireContext(), null, item -> {
            itemAdapter.submit(repo.getItems());
            categoryAdapter.notifyItemChanged(item.category.ordinal());
            refreshSummary(true);
            snackbar(getString(R.string.item_added, item.name));
        });
    }

    private void openCategory(Category category, View card) {
        Intent intent = new Intent(requireContext(), CategoryItemsActivity.class)
                .putExtra(CategoryItemsActivity.EXTRA_CATEGORY, category.name());
        UiUtils.startWithSlide(requireActivity(), intent);
    }

    private void snackbar(String text) {
        if (getActivity() instanceof MainActivity) ((MainActivity) getActivity()).snackbar(text).setAnchorView(fab).show();
    }

    // ---- GroceryItemAdapter.Listener

    @Override
    public void onCheckedChanged(GroceryItem item) {
        refreshSummary(true);
    }

    @Override
    public void onFavoriteChanged(GroceryItem item) {
        snackbar(getString(item.favorite ? R.string.added_to_favorites : R.string.removed_from_favorites, item.name));
    }
}
