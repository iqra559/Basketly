package com.example.basketly.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * In-memory dummy data for the whole app (no backend). A single shared instance keeps every
 * screen in sync while the app is running.
 */
public final class DataRepository {

    private static DataRepository instance;

    private final List<GroceryItem> items = new ArrayList<>();
    private final List<Recipe> favoriteRecipes = new ArrayList<>();
    private final DayPlan[] week = new DayPlan[7];
    private SortMode sortMode = SortMode.NAME;
    private long nextId = 1;

    public static synchronized DataRepository get() {
        if (instance == null) instance = new DataRepository();
        return instance;
    }

    private DataRepository() {
        seedItems();
        seedRecipes();
        seedWeek();
    }

    // ---------------------------------------------------------------- Grocery items

    public List<GroceryItem> getItems() {
        List<GroceryItem> copy = new ArrayList<>(items);
        Collections.sort(copy, sortMode.comparator());
        return copy;
    }

    public List<GroceryItem> getItems(Category category) {
        List<GroceryItem> result = new ArrayList<>();
        for (GroceryItem item : items) if (item.category == category) result.add(item);
        Collections.sort(result, sortMode.comparator());
        return result;
    }

    public int countIn(Category category) {
        int n = 0;
        for (GroceryItem item : items) if (item.category == category) n++;
        return n;
    }

    public GroceryItem addItem(String name, Category category, String quantity, double price) {
        GroceryItem item = new GroceryItem(nextId++, name, category, quantity, price, false, false);
        items.add(item);
        return item;
    }

    public void removeItem(GroceryItem item) {
        items.remove(item);
    }

    public void restoreItem(GroceryItem item) {
        if (!items.contains(item)) items.add(item);
    }

    public int totalCount() {
        return items.size();
    }

    public int checkedCount() {
        int n = 0;
        for (GroceryItem item : items) if (item.checked) n++;
        return n;
    }

    public double estimatedTotal() {
        double sum = 0;
        for (GroceryItem item : items) sum += item.price;
        return sum;
    }

    public SortMode getSortMode() {
        return sortMode;
    }

    public void setSortMode(SortMode mode) {
        sortMode = mode;
    }

    public List<GroceryItem> getFavoriteItems() {
        List<GroceryItem> result = new ArrayList<>();
        for (GroceryItem item : items) if (item.favorite) result.add(item);
        return result;
    }

    // ---------------------------------------------------------------- Recipes

    public List<Recipe> getFavoriteRecipes() {
        return new ArrayList<>(favoriteRecipes);
    }

    public void removeFavoriteRecipe(Recipe recipe) {
        favoriteRecipes.remove(recipe);
    }

    public void restoreFavoriteRecipe(Recipe recipe, int index) {
        if (favoriteRecipes.contains(recipe)) return;
        favoriteRecipes.add(Math.max(0, Math.min(index, favoriteRecipes.size())), recipe);
    }

    public int favoritesCount() {
        return getFavoriteItems().size() + favoriteRecipes.size();
    }

    // ---------------------------------------------------------------- Meal plan (0 = Monday)

    public DayPlan getDay(int index) {
        return week[index];
    }

    public void setDay(int index, DayPlan plan) {
        week[index] = plan;
    }

    public int plannedMealsCount() {
        int n = 0;
        for (DayPlan day : week) n += day.plannedCount();
        return n;
    }

    public void clearWeek() {
        for (int i = 0; i < week.length; i++) week[i] = new DayPlan();
    }

    // ---------------------------------------------------------------- Seed data

    private void add(String name, Category c, String qty, double price, boolean checked, boolean fav) {
        items.add(new GroceryItem(nextId++, name, c, qty, price, checked, fav));
    }

    private void seedItems() {
        add("Carrots", Category.VEGETABLES, "1 kg", 1.80, true, false);
        add("Broccoli", Category.VEGETABLES, "2 heads", 3.20, false, true);
        add("Baby Spinach", Category.VEGETABLES, "250 g", 2.10, false, false);
        add("Bell Peppers", Category.VEGETABLES, "3 pcs", 2.90, true, false);
        add("Cherry Tomatoes", Category.VEGETABLES, "500 g", 3.40, false, true);
        add("Red Onions", Category.VEGETABLES, "1 kg", 1.60, false, false);

        add("Bananas", Category.FRUITS, "6 pcs", 1.50, true, false);
        add("Gala Apples", Category.FRUITS, "1 kg", 3.60, false, false);
        add("Strawberries", Category.FRUITS, "400 g", 4.20, false, true);
        add("Avocados", Category.FRUITS, "2 pcs", 2.80, false, true);
        add("Oranges", Category.FRUITS, "1.5 kg", 3.10, false, false);
        add("Blueberries", Category.FRUITS, "250 g", 3.90, true, false);

        add("Whole Milk", Category.DAIRY, "1 L", 1.30, true, false);
        add("Greek Yogurt", Category.DAIRY, "500 g", 3.50, false, true);
        add("Cheddar Cheese", Category.DAIRY, "200 g", 4.10, false, false);
        add("Butter", Category.DAIRY, "250 g", 3.20, false, false);
        add("Free-range Eggs", Category.DAIRY, "12 pcs", 3.80, false, false);

        add("Sourdough Loaf", Category.BAKERY, "1 loaf", 4.50, false, true);
        add("Croissants", Category.BAKERY, "4 pcs", 5.20, false, false);
        add("Whole-wheat Bread", Category.BAKERY, "1 loaf", 2.90, true, false);
        add("Bagels", Category.BAKERY, "6 pcs", 3.60, false, false);

        add("Chicken Breast", Category.MEAT, "500 g", 6.40, false, false);
        add("Ground Beef", Category.MEAT, "500 g", 5.90, false, false);
        add("Salmon Fillet", Category.MEAT, "300 g", 8.50, false, true);
        add("Turkey Slices", Category.MEAT, "200 g", 4.30, false, false);

        add("Orange Juice", Category.BEVERAGES, "1 L", 3.20, false, false);
        add("Sparkling Water", Category.BEVERAGES, "6 × 500 ml", 4.10, true, false);
        add("Green Tea", Category.BEVERAGES, "20 bags", 2.70, false, true);
        add("Cold Brew Coffee", Category.BEVERAGES, "1 L", 5.50, false, false);
        add("Coconut Water", Category.BEVERAGES, "1 L", 2.90, false, false);
    }

    private void seedRecipes() {
        favoriteRecipes.add(new Recipe(1001, "Sunrise Avocado Toast", 10, 320, 5, Category.BAKERY));
        favoriteRecipes.add(new Recipe(1002, "Honey Garlic Salmon", 25, 480, 7, Category.MEAT));
        favoriteRecipes.add(new Recipe(1003, "Berry Yogurt Parfait", 5, 260, 4, Category.FRUITS));
        favoriteRecipes.add(new Recipe(1004, "Roasted Veggie Bowl", 35, 410, 9, Category.VEGETABLES));
    }

    private void seedWeek() {
        week[0] = new DayPlan("Berry yogurt parfait", "Chicken caesar wrap", "Honey garlic salmon");
        week[1] = new DayPlan("Avocado toast", "Leftover salmon salad", "");
        week[2] = new DayPlan("Banana oat smoothie", "", "Roasted veggie bowl");
        week[3] = new DayPlan();
        week[4] = new DayPlan("", "Tomato basil pasta", "Homemade pizza night");
        week[5] = new DayPlan("Pancakes with berries", "", "");
        week[6] = new DayPlan();
    }
}
