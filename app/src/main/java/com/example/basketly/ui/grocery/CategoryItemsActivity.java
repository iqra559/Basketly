package com.example.basketly.ui.grocery;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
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
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/**
 * All items of one category: collapsing pastel header with progress, item list, options menu
 * (Add Item / Sort / Settings) and an "Add item" FAB.
 */
public class CategoryItemsActivity extends AppCompatActivity implements GroceryItemAdapter.Listener {

    public static final String EXTRA_CATEGORY = "category";

    private final DataRepository repo = DataRepository.get();
    private Category category;
    private GroceryItemAdapter adapter;
    private RecyclerView list;
    private View emptyContainer;
    private TextView subtitle, progressLabel;
    private LinearProgressIndicator progress;
    private ExtendedFloatingActionButton fab;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String name = getIntent().getStringExtra(EXTRA_CATEGORY);
        category = name != null ? Category.valueOf(name) : Category.VEGETABLES;

        UiUtils.setupEdgeToEdge(this, true);
        setContentView(R.layout.activity_category_items);
        if (Build.VERSION.SDK_INT >= 34) {
            overrideActivityTransition(Activity.OVERRIDE_TRANSITION_CLOSE, R.anim.slide_in_left, R.anim.slide_out_right);
        }

        toolbar = findViewById(R.id.category_toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayShowTitleEnabled(true);
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        setTitle("");

        bindHeader();

        list = findViewById(R.id.items_list);
        emptyContainer = findViewById(R.id.empty_container);
        adapter = new GroceryItemAdapter(false, this);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);
        if (list.getItemAnimator() instanceof SimpleItemAnimator) {
            ((SimpleItemAnimator) list.getItemAnimator()).setSupportsChangeAnimations(false);
            list.getItemAnimator().setMoveDuration(350);
        }

        ((ImageView) findViewById(R.id.empty_icon)).setImageResource(category.iconRes);
        ((TextView) findViewById(R.id.empty_title)).setText(R.string.empty_category_title);
        ((TextView) findViewById(R.id.empty_message)).setText(R.string.empty_category_message);

        fab = findViewById(R.id.fab_add_item);
        fab.setOnClickListener(v -> showAddDialog());
        list.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                if (dy > 6 && fab.isExtended()) fab.shrink();
                else if (dy < -6 && !fab.isExtended()) fab.extend();
            }
        });

        UiUtils.applyBottomInset(list);
        UiUtils.applyBottomInsetMargin(fab);

        refresh();
        list.scheduleLayoutAnimation();
    }

    private void bindHeader() {
        int bg = ContextCompat.getColor(this, category.backgroundColor);
        int fg = ContextCompat.getColor(this, category.foregroundColor);
        int bubble = ContextCompat.getColor(this, category.bubbleColor);

        AppBarLayout appBar = findViewById(R.id.app_bar);
        CollapsingToolbarLayout collapsing = findViewById(R.id.collapsing);
        View header = findViewById(R.id.header_content);
        appBar.setBackgroundColor(bg);
        collapsing.setContentScrimColor(bg);
        collapsing.setStatusBarScrimColor(bg);
        getWindow().getDecorView().setBackgroundColor(ContextCompat.getColor(this, R.color.sb_background));

        ImageView icon = findViewById(R.id.header_icon);
        ImageView decor = findViewById(R.id.header_decor);
        icon.setImageResource(category.iconRes);
        icon.setImageTintList(ColorStateList.valueOf(fg));
        decor.setImageResource(category.iconRes);
        decor.setImageTintList(ColorStateList.valueOf(fg));
        findViewById(R.id.header_bubble).setBackgroundTintList(ColorStateList.valueOf(bubble));
        ((TextView) findViewById(R.id.header_title)).setText(category.nameRes);

        subtitle = findViewById(R.id.header_subtitle);
        progressLabel = findViewById(R.id.header_progress_label);
        progress = findViewById(R.id.header_progress);
        progress.setIndicatorColor(fg);

        // Fade the big header out as it collapses, and show the name in the toolbar instead.
        String name = getString(category.nameRes);
        appBar.addOnOffsetChangedListener((bar, offset) -> {
            float fraction = bar.getTotalScrollRange() == 0 ? 0f : -offset / (float) bar.getTotalScrollRange();
            header.setAlpha(Math.max(0f, 1f - fraction * 1.4f));
            toolbar.setTitle(fraction > 0.85f ? name : "");
        });
    }

    private void refresh() {
        List<GroceryItem> items = repo.getItems(category);
        adapter.submit(items);
        boolean empty = items.isEmpty();
        emptyContainer.setVisibility(empty ? View.VISIBLE : View.GONE);
        list.setVisibility(empty ? View.GONE : View.VISIBLE);
        updateHeaderStats(items, true);
    }

    private void updateHeaderStats(List<GroceryItem> items, boolean animate) {
        int done = 0;
        double sum = 0;
        for (GroceryItem item : items) {
            if (item.checked) done++;
            sum += item.price;
        }
        String count = getResources().getQuantityString(R.plurals.item_count, items.size(), items.size());
        subtitle.setText(getString(R.string.items_meta, count, getString(R.string.category_total, Format.price(sum))));
        progress.setMax(Math.max(items.size(), 1));
        progress.setProgressCompat(done, animate);
        progressLabel.setText(getString(R.string.category_progress, done, items.size()));
    }

    private void showAddDialog() {
        AddItemDialog.show(this, category, item -> {
            refresh();
            snackbar(getString(R.string.item_added, item.name))
                    .setAction(R.string.action_undo, v -> {
                        repo.removeItem(item);
                        refresh();
                    })
                    .show();
        });
    }

    private Snackbar snackbar(String text) {
        return Snackbar.make(findViewById(R.id.category_root), text, Snackbar.LENGTH_LONG).setAnchorView(fab);
    }

    // ---- Options menu: Add Item, Sort, Settings

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_grocery, menu);
        UiUtils.tintMenu(menu, ContextCompat.getColor(this, R.color.sb_text_primary));
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_add_item) {
            showAddDialog();
            return true;
        } else if (id == R.id.action_sort) {
            View anchor = findViewById(R.id.action_sort);
            SortMenu.show(this, anchor != null ? anchor : toolbar, this::onSorted);
            return true;
        } else if (id == R.id.action_settings) {
            Intent intent = new Intent(this, MainActivity.class)
                    .putExtra(MainActivity.EXTRA_OPEN_TAB, R.id.nav_profile)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void onSorted(SortMode mode) {
        adapter.submit(repo.getItems(category));
        snackbar(getString(R.string.sorted_by, getString(mode.labelRes).toLowerCase())).show();
    }

    // ---- GroceryItemAdapter.Listener

    @Override
    public void onCheckedChanged(GroceryItem item) {
        updateHeaderStats(repo.getItems(category), true);
    }

    @Override
    public void onFavoriteChanged(GroceryItem item) {
        snackbar(getString(item.favorite ? R.string.added_to_favorites : R.string.removed_from_favorites, item.name)).show();
    }

    @Override
    public void finish() {
        super.finish();
        if (Build.VERSION.SDK_INT < 34) {
            //noinspection deprecation
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        }
    }
}
