package com.borrowbox.app.activities;

import android.content.Intent;
import android.os.Bundle;

import com.borrowbox.app.R;
import com.borrowbox.app.adapters.MyItemAdapter;
import com.borrowbox.app.databinding.ActivityMyItemsBinding;
import com.borrowbox.app.models.Item;

import java.util.List;

/** The items this member lends. */
public class MyItemsActivity extends BaseNavActivity implements MyItemAdapter.Listener {

    private ActivityMyItemsBinding views;
    private final MyItemAdapter adapter = new MyItemAdapter(this);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        views = ActivityMyItemsBinding.inflate(getLayoutInflater());
        setScreen(views);
        setUpNavigation();
        useCardGrid(views.list);
        views.list.setAdapter(adapter);
        views.addButton.setOnClickListener(
                v -> startActivity(new Intent(this, AddEditItemActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        run(() -> repository.getItemsOwnedBy(userId()), this::show);
    }

    private void show(List<Item> items) {
        adapter.setRows(items);
        showEmpty(views.empty, items, R.drawable.ic_my_items,
                R.string.empty_my_items_title, R.string.empty_my_items_message);
    }

    @Override
    public void onOpen(Item item) {
        openItem(item.id);
    }

    @Override
    public void onEdit(Item item) {
        startActivity(new Intent(this, AddEditItemActivity.class)
                .putExtra(AddEditItemActivity.EXTRA_ITEM_ID, item.id));
    }

    @Override
    public void onDelete(Item item) {
        if (item.availability == Item.Availability.BORROWED) {
            showError(R.string.error_delete_borrowed);
            return;
        }
        confirmDelete(item, () -> {
            showMessage(getString(R.string.item_deleted));
            load();
            refreshBadge();
        });
    }

    @Override
    protected int navItem() {
        return R.id.nav_my_items;
    }
}
