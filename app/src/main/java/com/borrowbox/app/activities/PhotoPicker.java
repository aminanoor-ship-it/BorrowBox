package com.borrowbox.app.activities;

import android.os.Bundle;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia;

import com.borrowbox.app.utils.ImageStore;

import java.util.Objects;

/**
 * Looks after the photo on a form: picking, removing, surviving rotation, and deleting copies that
 * are no longer used. Create it while the activity is being created.
 */
class PhotoPicker {

    private static final String KEY_ORIGINAL = "photo_original";
    private static final String KEY_CURRENT = "photo_current";

    private final BaseActivity activity;
    private final View removeButton;
    private final Runnable onChanged;
    private final ActivityResultLauncher<PickVisualMediaRequest> launcher;
    /** The saved photo; kept until the form is saved. */
    private String original;
    private String current;

    PhotoPicker(BaseActivity activity, View chooseButton, View removeButton, Runnable onChanged) {
        this.activity = activity;
        this.removeButton = removeButton;
        this.onChanged = onChanged;
        launcher = activity.registerForActivityResult(new PickVisualMedia(), uri -> {
            if (uri != null) {
                activity.run(() -> ImageStore.save(activity, uri), this::change);
            }
        });
        chooseButton.setOnClickListener(v -> launcher.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(PickVisualMedia.ImageOnly.INSTANCE).build()));
        removeButton.setOnClickListener(v -> change(null));
    }

    String path() {
        return current;
    }

    void start(String savedPath) {
        original = savedPath;
        current = savedPath;
        refresh();
    }

    void save(Bundle out) {
        out.putString(KEY_ORIGINAL, original);
        out.putString(KEY_CURRENT, current);
    }

    void restore(Bundle in) {
        original = in.getString(KEY_ORIGINAL);
        current = in.getString(KEY_CURRENT);
        refresh();
    }

    /** The form was saved, so the photo it replaced can go. */
    void keep() {
        if (!Objects.equals(original, current)) {
            ImageStore.delete(original);
            original = current;
        }
    }

    /** The form was left without saving, so a newly picked photo can go. */
    void discard() {
        if (!Objects.equals(original, current)) {
            ImageStore.delete(current);
            current = original;
        }
    }

    private void change(String path) {
        discard();
        current = path;
        refresh();
    }

    private void refresh() {
        removeButton.setVisibility(current == null ? View.GONE : View.VISIBLE);
        onChanged.run();
    }
}
