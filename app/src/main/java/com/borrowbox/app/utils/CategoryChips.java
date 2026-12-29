package com.borrowbox.app.utils;

import android.view.View;

import com.borrowbox.app.R;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

/** Fills a chip group with the item categories and reports the chosen one. */
public final class CategoryChips {

    public interface OnChosen {
        /** @param category the category key, or null for "All" */
        void accept(String category);
    }

    private CategoryChips() {
    }

    /**
     * @param withAll  adds an "All" chip in front, for filtering
     * @param selected the category to start with, or null for "All" or none
     */
    public static void fill(ChipGroup group, boolean withAll, String selected, OnChosen onChosen) {
        group.removeAllViews();
        if (withAll) {
            addChip(group, null, R.string.filter_all, selected == null, onChosen);
        }
        for (String category : Categories.ALL) {
            addChip(group, category, Categories.label(category), category.equals(selected), onChosen);
        }
    }

    private static void addChip(ChipGroup group, String category, int label, boolean checked,
                                OnChosen onChosen) {
        Chip chip = new Chip(group.getContext(), null, com.google.android.material.R.attr.chipStyle);
        chip.setId(View.generateViewId());
        // The screen keeps the chosen category itself, because these ids change every time.
        chip.setSaveEnabled(false);
        chip.setText(label);
        chip.setCheckable(true);
        group.addView(chip);
        if (checked) {
            group.check(chip.getId());
        }
        chip.setOnClickListener(v -> onChosen.accept(category));
    }
}
