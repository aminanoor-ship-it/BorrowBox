package com.borrowbox.app.utils;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

import com.borrowbox.app.R;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Item categories. The key is what the database stores; the label is what people read. */
public final class Categories {

    public static final String TOOLS = "tools";
    public static final String ELECTRONICS = "electronics";
    public static final String KITCHEN = "kitchen";
    public static final String SPORTS = "sports";
    public static final String OUTDOOR = "outdoor";
    public static final String BOOKS = "books";
    public static final String PARTY = "party";
    public static final String OTHER = "other";

    public static final List<String> ALL = Collections.unmodifiableList(Arrays.asList(
            TOOLS, ELECTRONICS, KITCHEN, SPORTS, OUTDOOR, BOOKS, PARTY, OTHER));

    private Categories() {
    }

    @StringRes
    public static int label(String key) {
        switch (key) {
            case TOOLS:
                return R.string.category_tools;
            case ELECTRONICS:
                return R.string.category_electronics;
            case KITCHEN:
                return R.string.category_kitchen;
            case SPORTS:
                return R.string.category_sports;
            case OUTDOOR:
                return R.string.category_outdoor;
            case BOOKS:
                return R.string.category_books;
            case PARTY:
                return R.string.category_party;
            default:
                return R.string.category_other;
        }
    }

    @DrawableRes
    public static int icon(String key) {
        switch (key) {
            case TOOLS:
                return R.drawable.ic_cat_tools;
            case ELECTRONICS:
                return R.drawable.ic_cat_electronics;
            case KITCHEN:
                return R.drawable.ic_cat_kitchen;
            case SPORTS:
                return R.drawable.ic_cat_sports;
            case OUTDOOR:
                return R.drawable.ic_cat_outdoor;
            case BOOKS:
                return R.drawable.ic_cat_books;
            case PARTY:
                return R.drawable.ic_cat_party;
            default:
                return R.drawable.ic_cat_other;
        }
    }
}
