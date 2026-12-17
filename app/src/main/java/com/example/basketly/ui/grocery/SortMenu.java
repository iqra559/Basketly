package com.example.basketly.ui.grocery;

import android.content.Context;
import android.view.Gravity;
import android.view.View;

import androidx.appcompat.widget.PopupMenu;

import com.example.basketly.R;
import com.example.basketly.data.DataRepository;
import com.example.basketly.data.SortMode;

/** The "Sort" PopupMenu: by Name, by Price, by Category. */
public final class SortMenu {

    public interface OnSorted {
        void onSorted(SortMode mode);
    }

    private SortMenu() {
    }

    public static void show(Context context, View anchor, OnSorted callback) {
        PopupMenu popup = new PopupMenu(context, anchor, Gravity.END);
        popup.getMenuInflater().inflate(R.menu.menu_sort, popup.getMenu());

        SortMode current = DataRepository.get().getSortMode();
        int checkedId = current == SortMode.PRICE ? R.id.sort_price
                : current == SortMode.CATEGORY ? R.id.sort_category : R.id.sort_name;
        popup.getMenu().findItem(checkedId).setChecked(true);

        popup.setOnMenuItemClickListener(item -> {
            SortMode mode;
            int id = item.getItemId();
            if (id == R.id.sort_price) mode = SortMode.PRICE;
            else if (id == R.id.sort_category) mode = SortMode.CATEGORY;
            else mode = SortMode.NAME;
            DataRepository.get().setSortMode(mode);
            callback.onSorted(mode);
            return true;
        });
        popup.show();
    }
}
