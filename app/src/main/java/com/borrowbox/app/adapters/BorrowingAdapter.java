package com.borrowbox.app.adapters;

import android.content.Context;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.borrowbox.app.R;
import com.borrowbox.app.databinding.ItemBorrowingBinding;
import com.borrowbox.app.models.Borrowing;
import com.borrowbox.app.utils.DateUtils;
import com.borrowbox.app.utils.ImageLoader;
import com.borrowbox.app.utils.StatusLabels;

import java.util.function.Consumer;

/** Items the member has borrowed or lent, with dates and the return button. */
public class BorrowingAdapter extends BindingAdapter<Borrowing, ItemBorrowingBinding> {

    private final long viewerId;
    private final Consumer<Borrowing> onReturn;

    public BorrowingAdapter(long viewerId, Consumer<Borrowing> onReturn) {
        super(ItemBorrowingBinding::inflate);
        this.viewerId = viewerId;
        this.onReturn = onReturn;
    }

    @Override
    void bind(ItemBorrowingBinding views, Borrowing borrowing) {
        Context context = views.getRoot().getContext();
        boolean isOwner = borrowing.ownerId == viewerId;
        views.name.setText(borrowing.itemName);
        views.person.setText(isOwner
                ? context.getString(R.string.lent_to, borrowing.borrowerName)
                : context.getString(R.string.borrowed_from, borrowing.ownerName));
        views.personPhone.setText(isOwner ? borrowing.borrowerPhone : borrowing.ownerPhone);
        views.borrowDate.setText(DateUtils.format(borrowing.borrowDate));
        views.returnDate.setText(DateUtils.format(borrowing.returnDate));
        StatusLabels.show(views.status, borrowing);
        ImageLoader.showItem(views.image, borrowing.itemImage, borrowing.itemCategory);

        boolean active = borrowing.isActive();
        boolean overdue = active && DateUtils.daysUntil(borrowing.returnDate) < 0;
        views.remaining.setText(active
                ? DateUtils.remaining(context, borrowing.returnDate)
                : context.getString(R.string.remaining_none));
        views.remaining.setTextColor(ContextCompat.getColor(context,
                overdue ? R.color.bad : R.color.text_primary));
        views.returnButton.setVisibility(active ? View.VISIBLE : View.GONE);
        views.returnButton.setText(isOwner
                ? R.string.action_confirm_return : R.string.action_mark_returned);
        views.returnButton.setOnClickListener(v -> onReturn.accept(borrowing));
    }
}
