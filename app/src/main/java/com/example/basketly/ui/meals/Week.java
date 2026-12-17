package com.example.basketly.ui.meals;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Dates of the current Monday–Sunday week. Index 0 is Monday. */
final class Week {

    private Week() {
    }

    static Calendar dayAt(int index) {
        Calendar c = Calendar.getInstance();
        int offsetFromMonday = (c.get(Calendar.DAY_OF_WEEK) + 5) % 7; // Mon=0 ... Sun=6
        c.add(Calendar.DAY_OF_MONTH, index - offsetFromMonday);
        return c;
    }

    static int todayIndex() {
        return (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7;
    }

    static String format(int index, String pattern) {
        Date date = dayAt(index).getTime();
        return new SimpleDateFormat(pattern, Locale.getDefault()).format(date);
    }
}
