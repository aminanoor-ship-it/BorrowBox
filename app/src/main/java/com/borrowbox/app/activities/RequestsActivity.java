package com.borrowbox.app.activities;

import android.os.Bundle;

import com.borrowbox.app.R;
import com.borrowbox.app.adapters.RequestAdapter;
import com.borrowbox.app.database.RepositoryException;
import com.borrowbox.app.databinding.ActivityRequestsBinding;
import com.borrowbox.app.models.BorrowRequest;
import com.borrowbox.app.utils.Async;
import com.borrowbox.app.utils.DateUtils;
import com.borrowbox.app.utils.TabListener;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/** Requests for this member's items, and requests this member has made. */
public class RequestsActivity extends BaseNavActivity implements RequestAdapter.Listener {

    /** Opens the Outgoing tab first. */
    public static final String EXTRA_SHOW_OUTGOING = "show_outgoing";
    private static final int OUTGOING = 1;

    private ActivityRequestsBinding views;
    private RequestAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        views = ActivityRequestsBinding.inflate(getLayoutInflater());
        setScreen(views);
        setUpNavigation();
        adapter = new RequestAdapter(userId(), this);
        useCardGrid(views.list);
        views.list.setAdapter(adapter);
        boolean outgoing = savedInstanceState == null
                ? getIntent().getBooleanExtra(EXTRA_SHOW_OUTGOING, false)
                : savedInstanceState.getBoolean(EXTRA_SHOW_OUTGOING);
        views.tabs.selectTab(views.tabs.getTabAt(outgoing ? OUTGOING : 0));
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
        out.putBoolean(EXTRA_SHOW_OUTGOING, showsOutgoing());
    }

    private boolean showsOutgoing() {
        return views.tabs.getSelectedTabPosition() == OUTGOING;
    }

    private void load() {
        boolean outgoing = showsOutgoing();
        run(() -> outgoing ? repository.getOutgoingRequests(userId())
                : repository.getIncomingRequests(userId()), requests -> show(requests, outgoing));
    }

    private void show(List<BorrowRequest> requests, boolean outgoing) {
        adapter.setRows(requests);
        showEmpty(views.empty, requests, R.drawable.ic_requests,
                outgoing ? R.string.empty_outgoing_title : R.string.empty_incoming_title,
                outgoing ? R.string.empty_outgoing_message : R.string.empty_incoming_message);
    }

    @Override
    public void onAccept(BorrowRequest request) {
        confirm(getString(R.string.accept_title, request.itemName, request.borrowerName),
                getString(R.string.accept_message, DateUtils.format(request.returnDate)),
                R.string.action_accept, R.string.request_accepted,
                () -> repository.acceptRequest(userId(), request.id));
    }

    @Override
    public void onReject(BorrowRequest request) {
        confirm(getString(R.string.reject_title),
                getString(R.string.reject_message, request.borrowerName),
                R.string.action_reject, R.string.request_rejected,
                () -> repository.rejectRequest(userId(), request.id));
    }

    @Override
    public void onCancel(BorrowRequest request) {
        confirm(getString(R.string.cancel_title),
                getString(R.string.cancel_message, request.itemName),
                R.string.action_cancel_request, R.string.request_cancelled,
                () -> repository.cancelRequest(userId(), request.id));
    }

    @Override
    public void onOpen(BorrowRequest request) {
        openItem(request.itemId);
    }

    private interface Change {
        void apply() throws RepositoryException;
    }

    private void confirm(String title, String message, int action, int success, Change change) {
        Async.Task<Boolean> task = () -> {
            change.apply();
            return true;
        };
        new MaterialAlertDialogBuilder(this)
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton(R.string.back, null)
                .setPositiveButton(action, (dialog, which) -> run(task, done -> {
                    showMessage(getString(success));
                    load();
                    refreshBadge();
                }))
                .show();
    }

    @Override
    protected int navItem() {
        return R.id.nav_requests;
    }
}
