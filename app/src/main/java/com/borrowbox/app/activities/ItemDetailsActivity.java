package com.borrowbox.app.activities;

import android.content.Intent;
import android.os.Bundle;

import com.borrowbox.app.R;
import com.borrowbox.app.databinding.ActivityItemDetailsBinding;
import com.borrowbox.app.models.Item;
import com.borrowbox.app.utils.Async;
import com.borrowbox.app.utils.Categories;
import com.borrowbox.app.utils.DateUtils;
import com.borrowbox.app.utils.ImageLoader;
import com.borrowbox.app.utils.StatusLabels;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.CompositeDateValidator;
import com.google.android.material.datepicker.DateValidatorPointBackward;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.time.LocalDate;
import java.util.Arrays;

/** Everything about one item, and the request button. */
public class ItemDetailsActivity extends BaseActivity {

    public static final String EXTRA_ITEM_ID = "item_id";
    private static final String PICKER_TAG = "return_date";
    private static final int MAX_DAYS = 90;

    private ActivityItemDetailsBinding views;
    private long itemId;
    private Item item;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        views = ActivityItemDetailsBinding.inflate(getLayoutInflater());
        setScreen(views);
        views.toolbar.setNavigationOnClickListener(v -> finish());
        itemId = getIntent().getLongExtra(EXTRA_ITEM_ID, 0);
        views.actionButton.setEnabled(false);

        // After a rotation the open date picker is rebuilt without its listener.
        @SuppressWarnings("unchecked")
        MaterialDatePicker<Long> open = (MaterialDatePicker<Long>)
                getSupportFragmentManager().findFragmentByTag(PICKER_TAG);
        if (open != null) {
            open.addOnPositiveButtonClickListener(this::sendRequest);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        Async.run(this, () -> {
            Item loaded = repository.getItem(itemId);
            boolean pending = repository.hasPendingRequest(userId(), itemId);
            return new Loaded(loaded, pending);
        }, loaded -> show(loaded.item, loaded.pending),
                // The item was deleted, so there is nothing left to show.
                messageRes -> showMessageAndFinish(getString(messageRes)));
    }

    private static final class Loaded {
        final Item item;
        final boolean pending;

        Loaded(Item item, boolean pending) {
            this.item = item;
            this.pending = pending;
        }
    }

    private void show(Item loaded, boolean pending) {
        item = loaded;
        views.name.setText(item.name);
        views.category.setText(Categories.label(item.category));
        views.description.setText(item.description);
        views.ownerName.setText(item.ownerName);
        views.ownerPhone.setText(item.ownerPhone);
        views.ownerEmail.setText(item.ownerEmail);
        views.instructions.setText(getString(R.string.instructions,
                getResources().getQuantityString(R.plurals.days, item.preferredDays, item.preferredDays),
                item.ownerName));
        StatusLabels.show(views.status, item.availability);
        ImageLoader.showItem(views.image, item.imagePath, item.category);

        if (item.ownerId == userId()) {
            setAction(R.string.action_edit_item, () -> startActivity(
                    new Intent(this, AddEditItemActivity.class)
                            .putExtra(AddEditItemActivity.EXTRA_ITEM_ID, item.id)));
        } else if (pending) {
            setAction(R.string.action_request_pending, null);
        } else if (item.availability != Item.Availability.AVAILABLE) {
            setAction(R.string.action_not_available, null);
        } else {
            setAction(R.string.action_request, this::pickReturnDate);
        }
    }

    private void setAction(int label, Runnable action) {
        views.actionButton.setText(label);
        views.actionButton.setEnabled(action != null);
        views.actionButton.setOnClickListener(action == null ? null : v -> action.run());
    }

    private void pickReturnDate() {
        if (getSupportFragmentManager().findFragmentByTag(PICKER_TAG) != null) {
            return;
        }
        LocalDate today = LocalDate.now();
        long first = DateUtils.toPickerMillis(today.plusDays(1));
        long last = DateUtils.toPickerMillis(today.plusDays(MAX_DAYS));
        CalendarConstraints constraints = new CalendarConstraints.Builder()
                .setStart(first)
                .setEnd(last)
                .setValidator(CompositeDateValidator.allOf(Arrays.asList(
                        DateValidatorPointForward.from(first),
                        DateValidatorPointBackward.before(last))))
                .build();
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.picker_return_date)
                .setSelection(DateUtils.toPickerMillis(today.plusDays(item.preferredDays)))
                .setCalendarConstraints(constraints)
                .build();
        picker.addOnPositiveButtonClickListener(this::sendRequest);
        picker.show(getSupportFragmentManager(), PICKER_TAG);
    }

    private void sendRequest(Long pickedMillis) {
        LocalDate returnDate = DateUtils.fromPickerMillis(pickedMillis);
        submit(views.actionButton, () -> {
            repository.requestItem(userId(), itemId, returnDate);
            return repository.getItem(itemId);
        }, requested -> {
            show(requested, true);
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.request_saved_title)
                    .setMessage(getString(R.string.request_saved_message, requested.ownerName))
                    .setNegativeButton(R.string.action_ok, null)
                    .setPositiveButton(R.string.action_view_requests, (dialog, which) -> {
                        startActivity(new Intent(this, RequestsActivity.class)
                                .putExtra(RequestsActivity.EXTRA_SHOW_OUTGOING, true));
                        finish();
                    })
                    .show();
        });
    }
}
