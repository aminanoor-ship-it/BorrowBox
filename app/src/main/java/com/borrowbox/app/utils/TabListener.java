package com.borrowbox.app.utils;

import com.google.android.material.tabs.TabLayout;

/** Runs one action whenever a different tab is chosen. */
public class TabListener implements TabLayout.OnTabSelectedListener {

    private final Runnable onSelected;

    public TabListener(Runnable onSelected) {
        this.onSelected = onSelected;
    }

    @Override
    public void onTabSelected(TabLayout.Tab tab) {
        onSelected.run();
    }

    @Override
    public void onTabUnselected(TabLayout.Tab tab) {
    }

    @Override
    public void onTabReselected(TabLayout.Tab tab) {
    }
}
