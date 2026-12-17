package com.example.basketly.data;

/** One thing on the shopping list. */
public class GroceryItem {
    public final long id;
    public String name;
    public final Category category;
    public String quantity;
    public double price;
    public boolean checked;
    public boolean favorite;

    public GroceryItem(long id, String name, Category category, String quantity, double price,
                       boolean checked, boolean favorite) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.price = price;
        this.checked = checked;
        this.favorite = favorite;
    }
}
