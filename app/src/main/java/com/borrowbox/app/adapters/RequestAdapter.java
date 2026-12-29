package com.borrowbox.app.adapters;

import android.content.Context;
import android.view.View;

import com.borrowbox.app.R;
import com.borrowbox.app.databinding.ItemRequestBinding;
import com.borrowbox.app.models.BorrowRequest;
import com.borrowbox.app.utils.DateUtils;
import com.borrowbox.app.utils.ImageLoader;
import com.borrowbox.app.utils.StatusLabels;

/** Requests as seen by the owner (accept, reject) or by the borrower (cancel). */
public class RequestAdapter extends BindingAdapter<BorrowRequest, ItemRequestBinding> {

    public interface Listener {
        void onAccept(BorrowRequest request);

        void onReject(BorrowRequest request);

        void onCancel(BorrowRequest request);

        void onOpen(BorrowRequest request);
    }

    private final long viewerId;
    private final Listener listener;

    public RequestAdapter(long viewerId, Listener listener) {
        super(ItemRequestBinding::inflate);
        this.viewerId = viewerId;
        this.listener = listener;
    }

    @Override
    void bind(ItemRequestBinding views, BorrowRequest request) {
        Context context = views.getRoot().getContext();
        boolean isOwner = request.ownerId == viewerId;
        views.name.setText(request.itemName);
        views.person.setText(isOwner
                ? context.getString(R.string.request_from, request.borrowerName)
                : context.getString(R.string.request_to, request.ownerName));
        views.dates.setText(context.getString(R.string.request_dates,
                DateUtils.format(request.requestDate), DateUtils.format(request.returnDate)));
        StatusLabels.show(views.status, request.status);
        ImageLoader.showItem(views.image, request.itemImage, request.itemCategory);

        boolean pending = request.status == BorrowRequest.Status.PENDING;
        views.actions.setVisibility(pending ? View.VISIBLE : View.GONE);
        views.acceptButton.setVisibility(isOwner ? View.VISIBLE : View.GONE);
        views.rejectButton.setVisibility(isOwner ? View.VISIBLE : View.GONE);
        views.cancelButton.setVisibility(isOwner ? View.GONE : View.VISIBLE);

        views.acceptButton.setOnClickListener(v -> listener.onAccept(request));
        views.rejectButton.setOnClickListener(v -> listener.onReject(request));
        views.cancelButton.setOnClickListener(v -> listener.onCancel(request));
        views.getRoot().setOnClickListener(v -> listener.onOpen(request));
    }
}
