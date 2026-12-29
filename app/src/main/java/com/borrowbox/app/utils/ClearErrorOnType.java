package com.borrowbox.app.utils;

import android.text.Editable;
import android.text.TextWatcher;

import com.google.android.material.textfield.TextInputLayout;

/** Takes a field's error away as soon as the user starts to correct it. */
public class ClearErrorOnType implements TextWatcher {

    private final TextInputLayout layout;

    public ClearErrorOnType(TextInputLayout layout) {
        this.layout = layout;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
    }

    @Override
    public void afterTextChanged(Editable s) {
        layout.setError(null);
        if (layout.getEditText() != null) {
            layout.getEditText().removeTextChangedListener(this);
        }
    }
}
