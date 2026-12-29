package com.borrowbox.app.activities;

import android.content.Intent;
import android.view.View;

import androidx.annotation.IdRes;

import com.borrowbox.app.R;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * The five main screens. Home stays at the bottom of the stack and at most one other tab sits on
 * top, so Back always leads to Home and then out of the app.
 */
public abstract class BaseNavActivity extends BaseActivity {

    private BottomNavigationView nav;

    /** The bottom navigation entry this screen stands for. */
    @IdRes
    protected abstract int navItem();

    protected void setUpNavigation() {
        nav = findViewById(R.id.bottomNav);
        nav.setSelectedItemId(navItem());
        nav.setOnItemSelectedListener(entry -> {
            openTab(entry.getItemId());
            // The next screen highlights its own tab.
            return entry.getItemId() == navItem();
        });
        nav.setOnItemReselectedListener(entry -> {
            View scroll = findViewById(R.id.scroll);
            if (scroll != null) {
                scroll.scrollTo(0, 0);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshBadge();
    }

    protected void refreshBadge() {
        run(() -> repository.countPendingIncoming(userId()), count -> {
            if (count == 0) {
                nav.removeBadge(R.id.nav_requests);
                return;
            }
            BadgeDrawable badge = nav.getOrCreateBadge(R.id.nav_requests);
            badge.setNumber(count);
        });
    }

    protected void openTab(@IdRes int tab) {
        if (tab == navItem()) {
            return;
        }
        openTab(new Intent(this, screenFor(tab)));
    }

    protected void openTab(Intent intent) {
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_NO_ANIMATION));
        if (navItem() != R.id.nav_home) {
            finish();
        }
    }

    private static Class<?> screenFor(@IdRes int tab) {
        if (tab == R.id.nav_browse) {
            return BrowseActivity.class;
        } else if (tab == R.id.nav_my_items) {
            return MyItemsActivity.class;
        } else if (tab == R.id.nav_requests) {
            return RequestsActivity.class;
        } else if (tab == R.id.nav_profile) {
            return ProfileActivity.class;
        }
        return HomeActivity.class;
    }
}
