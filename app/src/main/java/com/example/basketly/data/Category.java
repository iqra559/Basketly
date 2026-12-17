package com.example.basketly.data;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

import com.example.basketly.R;

/** The six grocery aisles, each with its own warm pastel look. */
public enum Category {
    VEGETABLES(R.string.cat_vegetables, R.string.cat_vegetables_tagline, R.drawable.ic_cat_vegetables,
            R.color.cat_vegetables_bg, R.color.cat_vegetables_fg, R.color.cat_vegetables_bubble),
    FRUITS(R.string.cat_fruits, R.string.cat_fruits_tagline, R.drawable.ic_cat_fruits,
            R.color.cat_fruits_bg, R.color.cat_fruits_fg, R.color.cat_fruits_bubble),
    DAIRY(R.string.cat_dairy, R.string.cat_dairy_tagline, R.drawable.ic_cat_dairy,
            R.color.cat_dairy_bg, R.color.cat_dairy_fg, R.color.cat_dairy_bubble),
    BAKERY(R.string.cat_bakery, R.string.cat_bakery_tagline, R.drawable.ic_cat_bakery,
            R.color.cat_bakery_bg, R.color.cat_bakery_fg, R.color.cat_bakery_bubble),
    MEAT(R.string.cat_meat, R.string.cat_meat_tagline, R.drawable.ic_cat_meat,
            R.color.cat_meat_bg, R.color.cat_meat_fg, R.color.cat_meat_bubble),
    BEVERAGES(R.string.cat_beverages, R.string.cat_beverages_tagline, R.drawable.ic_cat_beverages,
            R.color.cat_beverages_bg, R.color.cat_beverages_fg, R.color.cat_beverages_bubble);

    @StringRes public final int nameRes;
    @StringRes public final int taglineRes;
    @DrawableRes public final int iconRes;
    @ColorRes public final int backgroundColor;
    @ColorRes public final int foregroundColor;
    @ColorRes public final int bubbleColor;

    Category(int nameRes, int taglineRes, int iconRes, int backgroundColor, int foregroundColor, int bubbleColor) {
        this.nameRes = nameRes;
        this.taglineRes = taglineRes;
        this.iconRes = iconRes;
        this.backgroundColor = backgroundColor;
        this.foregroundColor = foregroundColor;
        this.bubbleColor = bubbleColor;
    }
}
