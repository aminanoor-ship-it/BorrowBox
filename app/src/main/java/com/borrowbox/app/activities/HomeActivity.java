package com.borrowbox.app.activities;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;

import com.borrowbox.app.R;
import com.borrowbox.app.adapters.CategoryAdapter;
import com.borrowbox.app.adapters.CompactItemAdapter;
import com.borrowbox.app.adapters.ItemAdapter;
import com.borrowbox.app.databinding.ActivityHomeBinding;
import com.borrowbox.app.models.Borrowing;
import com.borrowbox.app.models.Item;
import com.borrowbox.app.utils.DateUtils;

import java.util.List;

/** The dashboard: search, categories, what is new, what is free and what is due back. */
public class HomeActivity extends BaseNavActivity {

    private static final int RECENT_LIMIT = 8;
    private static final int AVAILABLE_LIMIT = 5;

    private ActivityHomeBinding views;
    private CompactItemAdapter recentAdapter;
    private ItemAdapter availableAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        views = ActivityHomeBinding.inflate(getLayoutInflater());
        setScreen(views);
        setUpNavigation();

        recentAdapter = new CompactItemAdapter(item -> openItem(item.id));
        availableAdapter = new ItemAdapter(item -> openItem(item.id));
        views.categories.setAdapter(new CategoryAdapter(category ->
                openTab(new Intent(this, BrowseActivity.class)
                        .putExtra(BrowseActivity.EXTRA_CATEGORY, category))));
        views.recentItems.setAdapter(recentAdapter);
        useCardGrid(views.availableItems);
        views.availableItems.setAdapter(availableAdapter);

        views.searchLayout.setEndIconOnClickListener(v -> search());
        views.search.setOnEditorActionListener((v, action, event) -> {
            search();
            return true;
        });
        views.seeAll.setOnClickListener(v -> openTab(R.id.nav_browse));
        views.dueCard.setOnClickListener(
                v -> startActivity(new Intent(this, MyBorrowingsActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        long me = userId();
        run(() -> repository.getUser(me), user ->
                views.welcome.setText(getString(R.string.home_welcome, user.fullName.split(" ")[0])));
        run(() -> repository.getRecentItems(me, RECENT_LIMIT), recentAdapter::setRows);
        run(() -> repository.searchItems(me, "", null, true), this::showAvailable);
        run(() -> repository.getBorrowedBy(me), this::showNextDue);
    }

    private void showAvailable(List<Item> items) {
        views.noItems.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        availableAdapter.setRows(items.subList(0, Math.min(items.size(), AVAILABLE_LIMIT)));
    }

    /** Borrowings arrive with the soonest due first, so only the first one matters here. */
    private void showNextDue(List<Borrowing> borrowings) {
        if (borrowings.isEmpty() || !borrowings.get(0).isActive()) {
            views.dueCard.setVisibility(View.GONE);
            return;
        }
        Borrowing next = borrowings.get(0);
        boolean overdue = DateUtils.daysUntil(next.returnDate) < 0;
        views.dueCard.setVisibility(View.VISIBLE);
        views.dueCard.setCardBackgroundColor(
                getColor(overdue ? R.color.bad_container : R.color.waiting_container));
        views.dueIcon.setImageTintList(ColorStateList.valueOf(
                getColor(overdue ? R.color.bad : R.color.waiting)));
        views.dueTitle.setText(next.itemName);
        views.dueMessage.setText(getString(R.string.due_message, next.ownerName,
                DateUtils.remaining(this, next.returnDate)));
    }

    private void search() {
        String query = text(views.search);
        views.search.setText("");
        openTab(new Intent(this, BrowseActivity.class).putExtra(BrowseActivity.EXTRA_QUERY, query));
    }

    @Override
    protected boolean hasDarkTop() {
        return true;
    }

    @Override
    protected int navItem() {
        return R.id.nav_home;
    }
}
