package com.borrowbox.app.utils;

import android.content.res.ColorStateList;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;

import com.borrowbox.app.R;
import com.borrowbox.app.models.BorrowRequest;
import com.borrowbox.app.models.Borrowing;
import com.borrowbox.app.models.Item;

/** Gives every status the same words and colours on all screens. */
public final class StatusLabels {

    private StatusLabels() {
    }

    public static void show(TextView view, Item.Availability availability) {
        switch (availability) {
            case AVAILABLE:
                show(view, R.string.status_available, R.color.good, R.color.good_container);
                break;
            case BORROWED:
                show(view, R.string.status_borrowed, R.color.waiting, R.color.waiting_container);
                break;
            default:
                show(view, R.string.status_unavailable, R.color.neutral, R.color.neutral_container);
        }
    }

    public static void show(TextView view, BorrowRequest.Status status) {
        switch (status) {
            case PENDING:
                show(view, R.string.status_pending, R.color.waiting, R.color.waiting_container);
                break;
            case ACCEPTED:
                show(view, R.string.status_accepted, R.color.good, R.color.good_container);
                break;
            case REJECTED:
                show(view, R.string.status_rejected, R.color.bad, R.color.bad_container);
                break;
            default:
                show(view, R.string.status_cancelled, R.color.neutral, R.color.neutral_container);
        }
    }

    public static void show(TextView view, Borrowing borrowing) {
        if (!borrowing.isActive()) {
            show(view, R.string.status_returned, R.color.good, R.color.good_container);
        } else if (DateUtils.daysUntil(borrowing.returnDate) < 0) {
            show(view, R.string.status_overdue, R.color.bad, R.color.bad_container);
        } else {
            show(view, R.string.status_on_loan, R.color.waiting, R.color.waiting_container);
        }
    }

    private static void show(TextView view, @StringRes int text, @ColorRes int color,
                             @ColorRes int background) {
        view.setText(text);
        view.setTextColor(ContextCompat.getColor(view.getContext(), color));
        view.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(view.getContext(), background)));
    }
}
