package com.example.basketly.data;

/** Breakfast, lunch and dinner for one day of the week. Empty text means "not planned". */
public class DayPlan {
    public String breakfast = "";
    public String lunch = "";
    public String dinner = "";

    public DayPlan() {
    }

    public DayPlan(String breakfast, String lunch, String dinner) {
        this.breakfast = breakfast;
        this.lunch = lunch;
        this.dinner = dinner;
    }

    public int plannedCount() {
        int n = 0;
        if (!breakfast.trim().isEmpty()) n++;
        if (!lunch.trim().isEmpty()) n++;
        if (!dinner.trim().isEmpty()) n++;
        return n;
    }

    public boolean isEmpty() {
        return plannedCount() == 0;
    }
}
