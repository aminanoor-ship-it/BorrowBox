package com.borrowbox.app.activities;

import android.os.Bundle;
import android.view.View;

import com.borrowbox.app.R;
import com.borrowbox.app.databinding.ActivityAddEditItemBinding;
import com.borrowbox.app.models.Item;
import com.borrowbox.app.utils.Async;
import com.borrowbox.app.utils.Categories;
import com.borrowbox.app.utils.CategoryChips;
import com.borrowbox.app.utils.ImageLoader;
import com.borrowbox.app.utils.Validator;

/** One form for listing a new item and for editing an existing one. */
public class AddEditItemActivity extends BaseActivity {

    /** Leave this out to add a new item. */
    public static final String EXTRA_ITEM_ID = "item_id";
    private static final String KEY_CATEGORY = "category";
    private static final int DEFAULT_DAYS = 7;

    private ActivityAddEditItemBinding views;
    private PhotoPicker photo;
    private String category;
    private Item item;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        views = ActivityAddEditItemBinding.inflate(getLayoutInflater());
        setScreen(views);
        views.toolbar.setNavigationOnClickListener(v -> finish());
        photo = new PhotoPicker(this, views.choosePhoto, views.removePhoto, this::showPhoto);
        views.saveButton.setOnClickListener(v -> save());
        views.deleteButton.setOnClickListener(v -> confirmDelete(item,
                () -> showMessageAndFinish(getString(R.string.item_deleted))));

        if (savedInstanceState != null) {
            category = savedInstanceState.getString(KEY_CATEGORY);
            photo.restore(savedInstanceState);
        } else {
            views.days.setText(String.valueOf(DEFAULT_DAYS));
            photo.start(null);
        }
        fillCategories();

        long itemId = getIntent().getLongExtra(EXTRA_ITEM_ID, 0);
        if (itemId != 0) {
            views.toolbar.setTitle(R.string.edit_item_title);
            views.saveButton.setEnabled(false);
            Async.run(this, () -> repository.getItem(itemId),
                    loaded -> startEditing(loaded, savedInstanceState == null),
                    messageRes -> showMessageAndFinish(getString(messageRes)));
        }
    }

    /** @param fillForm false after a rotation, when the fields already hold what was typed */
    private void startEditing(Item loaded, boolean fillForm) {
        item = loaded;
        if (fillForm) {
            views.name.setText(item.name);
            views.description.setText(item.description);
            views.days.setText(String.valueOf(item.preferredDays));
            views.available.setChecked(item.availability != Item.Availability.UNAVAILABLE);
            category = item.category;
            fillCategories();
            photo.start(item.imagePath);
        }
        if (item.availability == Item.Availability.BORROWED) {
            views.available.setChecked(false);
            views.available.setEnabled(false);
            views.availabilityNote.setText(R.string.note_borrowed);
        } else {
            views.deleteButton.setVisibility(View.VISIBLE);
        }
        views.saveButton.setEnabled(true);
    }

    private void fillCategories() {
        CategoryChips.fill(views.categoryChips, false, category, chosen -> {
            category = chosen;
            views.categoryError.setVisibility(View.GONE);
            showPhoto();
        });
    }

    private void showPhoto() {
        ImageLoader.showItem(views.image, photo == null ? null : photo.path(),
                category == null ? Categories.OTHER : category);
    }

    private void save() {
        String name = text(views.name);
        String description = text(views.description);
        String daysText = text(views.days);
        int days = daysText.matches("[0-9]{1,2}") ? Integer.parseInt(daysText) : 0;

        boolean valid = check(views.nameLayout, Validator.required(name));
        valid &= check(views.descriptionLayout, Validator.description(description));
        valid &= check(views.daysLayout,
                days >= 1 && days <= 90 ? Validator.OK : R.string.error_days);
        views.categoryError.setVisibility(category == null ? View.VISIBLE : View.GONE);
        if (!valid || category == null) {
            showError(R.string.error_check_form);
            return;
        }

        Item edited = new Item();
        edited.name = name;
        edited.category = category;
        edited.description = description;
        edited.preferredDays = days;
        edited.imagePath = photo.path();
        edited.availability = views.available.isChecked()
                ? Item.Availability.AVAILABLE : Item.Availability.UNAVAILABLE;
        submit(views.saveButton, () -> {
            if (item == null) {
                edited.ownerId = userId();
                repository.addItem(edited);
            } else {
                edited.id = item.id;
                repository.updateItem(userId(), edited);
            }
            return true;
        }, done -> {
            photo.keep();
            showMessageAndFinish(getString(R.string.item_saved));
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString(KEY_CATEGORY, category);
        photo.save(out);
    }

    @Override
    protected void onDestroy() {
        if (isFinishing()) {
            photo.discard();
        }
        super.onDestroy();
    }
}
