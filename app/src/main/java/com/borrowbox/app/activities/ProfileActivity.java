package com.borrowbox.app.activities;

import android.content.Intent;
import android.os.Bundle;

import com.borrowbox.app.R;
import com.borrowbox.app.databinding.ActivityProfileBinding;
import com.borrowbox.app.models.User;
import com.borrowbox.app.utils.ImageLoader;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class ProfileActivity extends BaseNavActivity {

    private ActivityProfileBinding views;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        views = ActivityProfileBinding.inflate(getLayoutInflater());
        setScreen(views);
        setUpNavigation();
        views.editButton.setOnClickListener(
                v -> startActivity(new Intent(this, EditProfileActivity.class)));
        views.myItems.setOnClickListener(v -> openTab(R.id.nav_my_items));
        views.myBorrowings.setOnClickListener(
                v -> startActivity(new Intent(this, MyBorrowingsActivity.class)));
        views.logout.setOnClickListener(v -> confirmLogout());
    }

    @Override
    protected void onResume() {
        super.onResume();
        run(() -> repository.getUser(userId()), this::show);
    }

    private void show(User user) {
        views.name.setText(user.fullName);
        views.email.setText(user.email);
        views.phone.setText(user.phone);
        ImageLoader.showPerson(views.photo, user.profileImage);
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.logout_title)
                .setMessage(R.string.logout_message)
                .setNegativeButton(R.string.action_stay, null)
                .setPositiveButton(R.string.action_logout, (dialog, which) -> {
                    session.signOut();
                    startActivity(new Intent(this, LoginActivity.class)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                    | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                })
                .show();
    }

    @Override
    protected int navItem() {
        return R.id.nav_profile;
    }
}
