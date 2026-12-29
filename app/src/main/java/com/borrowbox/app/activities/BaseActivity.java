package com.borrowbox.app.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewbinding.ViewBinding;

import com.borrowbox.app.R;
import com.borrowbox.app.database.BorrowBoxRepository;
import com.borrowbox.app.database.RepositoryProvider;
import com.borrowbox.app.databinding.ViewEmptyBinding;
import com.borrowbox.app.models.Item;
import com.borrowbox.app.utils.Async;
import com.borrowbox.app.utils.ClearErrorOnType;
import com.borrowbox.app.utils.ImageStore;
import com.borrowbox.app.utils.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

/** What every screen shares: data access, messages, and room for the system bars. */
public abstract class BaseActivity extends AppCompatActivity {

    protected BorrowBoxRepository repository;
    protected SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SystemBarStyle bars = hasDarkTop()
                ? SystemBarStyle.dark(Color.TRANSPARENT)
                : SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT);
        EdgeToEdge.enable(this, bars, SystemBarStyle.light(Color.TRANSPARENT, 0x66000000));
        super.onCreate(savedInstanceState);
        repository = RepositoryProvider.get(this);
        session = new SessionManager(this);
    }

    /** True when the top of the screen is deep blue, so the clock and icons are drawn in white. */
    protected boolean hasDarkTop() {
        return false;
    }

    /** Shows a layout and keeps it clear of the system bars and the keyboard. */
    protected void setScreen(ViewBinding views) {
        View root = views.getRoot();
        setContentView(root);
        View bottomNav = root.findViewById(R.id.bottomNav);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            Insets keyboard = windowInsets.getInsets(WindowInsetsCompat.Type.ime());
            boolean typing = keyboard.bottom > bars.bottom;
            int bottom = typing ? keyboard.bottom : bars.bottom;
            if (bottomNav != null) {
                bottomNav.setVisibility(typing ? View.GONE : View.VISIBLE);
                bottomNav.setPadding(0, 0, 0, bars.bottom);
                bottom = typing ? keyboard.bottom : 0;
            }
            view.setPadding(bars.left, bars.top, bars.right, bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    protected long userId() {
        return session.getUserId();
    }

    protected <T> void run(Async.Task<T> task, Async.OnResult<T> onResult) {
        Async.run(this, task, onResult, this::showError);
    }

    /** Runs a change once: the button stays off until the work ends. */
    protected <T> void submit(View button, Async.Task<T> task, Async.OnResult<T> onResult) {
        button.setEnabled(false);
        Async.run(this, task, result -> {
            button.setEnabled(true);
            onResult.accept(result);
        }, messageRes -> {
            button.setEnabled(true);
            showError(messageRes);
        });
    }

    protected void showMessage(CharSequence message) {
        snackbar(message).show();
    }

    protected void showError(@StringRes int messageRes) {
        snackbar(getString(messageRes)).setBackgroundTint(getColor(R.color.bad))
                .setTextColor(Color.WHITE).show();
    }

    /** For messages that must stay visible while this screen closes. */
    protected void showMessageAndFinish(CharSequence message) {
        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
        finish();
    }

    private Snackbar snackbar(CharSequence message) {
        Snackbar bar = Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG);
        View addButton = findViewById(R.id.addButton);
        View bottomNav = findViewById(R.id.bottomNav);
        View anchor = addButton != null ? addButton : bottomNav;
        if (anchor != null && anchor.isShown()) {
            bar.setAnchorView(anchor);
        }
        return bar;
    }

    protected static String text(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }

    /** Shows or clears a field's error. Returns true when the field is fine. */
    protected boolean check(TextInputLayout layout, int errorRes) {
        layout.setError(errorRes == 0 ? null : getString(errorRes));
        if (errorRes != 0 && layout.getEditText() != null) {
            layout.getEditText().addTextChangedListener(new ClearErrorOnType(layout));
        }
        return errorRes == 0;
    }

    protected void showEmpty(ViewEmptyBinding empty, List<?> rows, int icon, int title, int message) {
        empty.icon.setImageResource(icon);
        empty.title.setText(title);
        empty.message.setText(message);
        empty.getRoot().setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** One column on phones, two or more when the screen has room. */
    protected void useCardGrid(RecyclerView list) {
        int columns = Math.max(1, getResources().getConfiguration().screenWidthDp / 340);
        list.setLayoutManager(new GridLayoutManager(this, columns));
    }

    protected void openItem(long itemId) {
        startActivity(new Intent(this, ItemDetailsActivity.class)
                .putExtra(ItemDetailsActivity.EXTRA_ITEM_ID, itemId));
    }

    protected void confirmDelete(Item item, Runnable onDeleted) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.delete_title, item.name))
                .setMessage(R.string.delete_message)
                .setNegativeButton(R.string.action_keep, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> run(() -> {
                    repository.deleteItem(userId(), item.id);
                    ImageStore.delete(item.imagePath);
                    return true;
                }, done -> onDeleted.run()))
                .show();
    }
}
