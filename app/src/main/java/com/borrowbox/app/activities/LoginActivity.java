package com.borrowbox.app.activities;

import android.content.Intent;
import android.os.Bundle;

import com.borrowbox.app.database.DemoData;
import com.borrowbox.app.databinding.ActivityLoginBinding;
import com.borrowbox.app.utils.Validator;

public class LoginActivity extends BaseActivity {

    private ActivityLoginBinding views;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        views = ActivityLoginBinding.inflate(getLayoutInflater());
        setScreen(views);

        views.loginButton.setOnClickListener(v -> login());
        views.password.setOnEditorActionListener((v, action, event) -> {
            login();
            return true;
        });
        views.registerButton.setOnClickListener(
                v -> startActivity(new Intent(this, RegisterActivity.class)));
        views.demoButton.setOnClickListener(v -> {
            views.identifier.setText(DemoData.DEMO_EMAIL);
            views.password.setText(DemoData.DEMO_PASSWORD);
        });
    }

    private void login() {
        if (!views.loginButton.isEnabled()) {
            return;
        }
        String identifier = text(views.identifier);
        String password = String.valueOf(views.password.getText());
        boolean valid = check(views.identifierLayout, Validator.required(identifier));
        valid &= check(views.passwordLayout, Validator.required(password));
        if (!valid) {
            return;
        }
        submit(views.loginButton, () -> repository.login(identifier, password), user -> {
            session.signIn(user.id);
            startActivity(new Intent(this, HomeActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        });
    }
}
