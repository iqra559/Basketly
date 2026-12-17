package com.example.basketly.data;

import androidx.annotation.StringRes;

import com.example.basketly.R;

import java.util.Comparator;

public enum SortMode {
    NAME(R.string.sort_name_short),
    PRICE(R.string.sort_price_short),
    CATEGORY(R.string.sort_category_short);

    @StringRes public final int labelRes;

    SortMode(int labelRes) {
        this.labelRes = labelRes;
    }

    public Comparator<GroceryItem> comparator() {
        Comparator<GroceryItem> byName = (a, b) -> a.name.compareToIgnoreCase(b.name);
        switch (this) {
            case PRICE:
                return (a, b) -> Double.compare(a.price, b.price);
            case CATEGORY:
                return (a, b) -> {
                    int c = a.category.compareTo(b.category);
                    return c != 0 ? c : byName.compare(a, b);
                };
            case NAME:
            default:
                return byName;
        }
    }
}
