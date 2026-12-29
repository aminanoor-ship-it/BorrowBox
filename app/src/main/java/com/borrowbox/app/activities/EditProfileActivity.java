package com.borrowbox.app.activities;

import android.os.Bundle;

import com.borrowbox.app.R;
import com.borrowbox.app.databinding.ActivityEditProfileBinding;
import com.borrowbox.app.models.User;
import com.borrowbox.app.utils.ImageLoader;
import com.borrowbox.app.utils.Validator;

public class EditProfileActivity extends BaseActivity {

    private ActivityEditProfileBinding views;
    private PhotoPicker photo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        views = ActivityEditProfileBinding.inflate(getLayoutInflater());
        setScreen(views);
        views.toolbar.setNavigationOnClickListener(v -> finish());
        views.saveButton.setOnClickListener(v -> save());
        photo = new PhotoPicker(this, views.choosePhoto, views.removePhoto, this::showPhoto);

        if (savedInstanceState != null) {
            photo.restore(savedInstanceState);
            return;
        }
        photo.start(null);
        views.saveButton.setEnabled(false);
        run(() -> repository.getUser(userId()), user -> {
            views.fullName.setText(user.fullName);
            views.email.setText(user.email);
            views.phone.setText(user.phone);
            photo.start(user.profileImage);
            views.saveButton.setEnabled(true);
        });
    }

    private void showPhoto() {
        ImageLoader.showPerson(views.photo, photo == null ? null : photo.path());
    }

    private void save() {
        User user = new User();
        user.id = userId();
        user.fullName = text(views.fullName);
        user.email = text(views.email);
        user.phone = text(views.phone);
        user.profileImage = photo.path();

        boolean valid = check(views.fullNameLayout, Validator.fullName(user.fullName));
        valid &= check(views.emailLayout, Validator.email(user.email));
        valid &= check(views.phoneLayout, Validator.phone(user.phone));
        if (!valid) {
            return;
        }
        submit(views.saveButton, () -> {
            repository.updateProfile(user);
            return true;
        }, done -> {
            photo.keep();
            showMessageAndFinish(getString(R.string.profile_saved));
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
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
