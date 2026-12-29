package com.borrowbox.app.activities;

import android.os.Bundle;

import com.borrowbox.app.R;
import com.borrowbox.app.adapters.BorrowingAdapter;
import com.borrowbox.app.databinding.ActivityMyBorrowingsBinding;
import com.borrowbox.app.models.Borrowing;
import com.borrowbox.app.utils.TabListener;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/** What this member has borrowed and lent, when it is due, and recording returns. */
public class MyBorrowingsActivity extends BaseActivity {

    private static final String KEY_LENT = "lent";
    private static final int LENT = 1;

    private ActivityMyBorrowingsBinding views;
    private BorrowingAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        views = ActivityMyBorrowingsBinding.inflate(getLayoutInflater());
        setScreen(views);
        views.toolbar.setNavigationOnClickListener(v -> finish());
        adapter = new BorrowingAdapter(userId(), this::confirmReturn);
        useCardGrid(views.list);
        views.list.setAdapter(adapter);
        if (savedInstanceState != null && savedInstanceState.getBoolean(KEY_LENT)) {
            views.tabs.selectTab(views.tabs.getTabAt(LENT));
        }
        views.tabs.addOnTabSelectedListener(new TabListener(this::load));
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putBoolean(KEY_LENT, showsLent());
    }

    private boolean showsLent() {
        return views.tabs.getSelectedTabPosition() == LENT;
    }

    private void load() {
        boolean lent = showsLent();
        run(() -> lent ? repository.getLentBy(userId()) : repository.getBorrowedBy(userId()),
                borrowings -> show(borrowings, lent));
    }

    private void show(List<Borrowing> borrowings, boolean lent) {
        adapter.setRows(borrowings);
        showEmpty(views.empty, borrowings, R.drawable.ic_handshake,
                lent ? R.string.empty_lent_title : R.string.empty_borrowed_title,
                lent ? R.string.empty_lent_message : R.string.empty_borrowed_message);
    }

    private void confirmReturn(Borrowing borrowing) {
        int action = borrowing.ownerId == userId()
                ? R.string.action_confirm_return : R.string.action_mark_returned;
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.return_title, borrowing.itemName))
                .setMessage(R.string.return_message)
                .setNegativeButton(R.string.action_not_yet, null)
                .setPositiveButton(action, (dialog, which) -> run(() -> {
                    repository.markReturned(userId(), borrowing.id);
                    return true;
                }, done -> {
                    showMessage(getString(R.string.returned, borrowing.itemName));
                    load();
                }))
                .show();
    }
}
