package com.example.basketly.data;

/** A saved recipe shown in Favorites. */
public class Recipe {
    public final long id;
    public final String name;
    public final int minutes;
    public final int calories;
    public final int ingredients;
    public final Category mainCategory;

    public Recipe(long id, String name, int minutes, int calories, int ingredients, Category mainCategory) {
        this.id = id;
        this.name = name;
        this.minutes = minutes;
        this.calories = calories;
        this.ingredients = ingredients;
        this.mainCategory = mainCategory;
    }
}
