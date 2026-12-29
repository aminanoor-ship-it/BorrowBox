package com.borrowbox.app.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.inputmethod.EditorInfo;

import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.borrowbox.app.R;
import com.borrowbox.app.adapters.ItemAdapter;
import com.borrowbox.app.databinding.ActivityBrowseBinding;
import com.borrowbox.app.models.Item;
import com.borrowbox.app.utils.CategoryChips;

import java.util.List;

/** Search and filter the items other members lend. */
public class BrowseActivity extends BaseNavActivity {

    public static final String EXTRA_QUERY = "query";
    public static final String EXTRA_CATEGORY = "category";

    private ActivityBrowseBinding views;
    private ItemAdapter adapter;
    private String category;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        views = ActivityBrowseBinding.inflate(getLayoutInflater());
        setScreen(views);
        setUpNavigation();

        adapter = new ItemAdapter(item -> openItem(item.id));
        useCardGrid(views.list);
        views.list.setAdapter(adapter);

        if (savedInstanceState == null) {
            category = getIntent().getStringExtra(EXTRA_CATEGORY);
            views.search.setText(getIntent().getStringExtra(EXTRA_QUERY));
        } else {
            category = savedInstanceState.getString(EXTRA_CATEGORY);
        }
        CategoryChips.fill(views.categoryChips, true, category, chosen -> {
            category = chosen;
            search();
        });
        views.availableOnly.setOnCheckedChangeListener((button, checked) -> search());
        views.search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                search();
            }
        });
        views.search.setOnEditorActionListener((v, action, event) -> {
            if (action == EditorInfo.IME_ACTION_SEARCH) {
                WindowCompat.getInsetsController(getWindow(), v)
                        .hide(WindowInsetsCompat.Type.ime());
            }
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        search();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString(EXTRA_CATEGORY, category);
    }

    private void search() {
        String query = text(views.search);
        String chosen = category;
        boolean availableOnly = views.availableOnly.isChecked();
        run(() -> repository.searchItems(userId(), query, chosen, availableOnly), this::show);
    }

    private void show(List<Item> items) {
        adapter.setRows(items);
        views.resultCount.setText(getResources()
                .getQuantityString(R.plurals.item_count, items.size(), items.size()));
        showEmpty(views.empty, items, R.drawable.ic_search,
                R.string.empty_browse_title, R.string.empty_browse_message);
    }

    @Override
    protected int navItem() {
        return R.id.nav_browse;
    }
}
