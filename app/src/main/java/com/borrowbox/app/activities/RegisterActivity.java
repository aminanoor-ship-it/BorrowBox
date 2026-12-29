package com.borrowbox.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import com.borrowbox.app.R;
import com.borrowbox.app.databinding.ActivityRegisterBinding;
import com.borrowbox.app.utils.Validator;

public class RegisterActivity extends BaseActivity {

    private ActivityRegisterBinding views;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        views = ActivityRegisterBinding.inflate(getLayoutInflater());
        setScreen(views);
        views.toolbar.setNavigationOnClickListener(v -> finish());
        views.registerButton.setOnClickListener(v -> register());
    }

    private void register() {
        String name = text(views.fullName);
        String email = text(views.email);
        String phone = text(views.phone);
        // Spaces at either end of a password are part of it.
        String password = String.valueOf(views.password.getText());
        String confirmation = String.valueOf(views.confirmPassword.getText());

        boolean valid = check(views.fullNameLayout, Validator.fullName(name));
        valid &= check(views.emailLayout, Validator.email(email));
        valid &= check(views.phoneLayout, Validator.phone(phone));
        valid &= check(views.passwordLayout, Validator.newPassword(password));
        valid &= check(views.confirmPasswordLayout,
                Validator.confirmPassword(password, confirmation));
        if (!valid) {
            return;
        }
        submit(views.registerButton, () -> repository.register(name, email, phone, password), user -> {
            session.signIn(user.id);
            Toast.makeText(getApplicationContext(),
                    getString(R.string.registered, user.fullName), Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, HomeActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        });
    }
}
