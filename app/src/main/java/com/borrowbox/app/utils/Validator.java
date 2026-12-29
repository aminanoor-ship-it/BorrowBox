package com.borrowbox.app.utils;

import android.util.Patterns;

import com.borrowbox.app.R;

/** Form rules. Each method returns an error message to show, or {@link #OK}. */
public final class Validator {

    public static final int OK = 0;
    public static final int MIN_PASSWORD = 8;

    private Validator() {
    }

    public static int required(String value) {
        return value.isEmpty() ? R.string.error_required : OK;
    }

    public static int fullName(String value) {
        if (value.isEmpty()) {
            return R.string.error_required;
        }
        // People can sign in with either, so a name must not look like an email address.
        return value.length() < 2 || value.contains("@") ? R.string.error_name : OK;
    }

    public static int email(String value) {
        if (value.isEmpty()) {
            return R.string.error_required;
        }
        return Patterns.EMAIL_ADDRESS.matcher(value).matches() ? OK : R.string.error_email;
    }

    public static int phone(String value) {
        if (value.isEmpty()) {
            return R.string.error_required;
        }
        int digits = value.replaceAll("[^0-9]", "").length();
        boolean valid = value.matches("\\+?[0-9 ()-]+") && digits >= 7 && digits <= 15;
        return valid ? OK : R.string.error_phone;
    }

    public static int newPassword(String value) {
        if (value.isEmpty()) {
            return R.string.error_required;
        }
        return value.length() < MIN_PASSWORD ? R.string.error_password_short : OK;
    }

    public static int confirmPassword(String password, String confirmation) {
        if (confirmation.isEmpty()) {
            return R.string.error_required;
        }
        return password.equals(confirmation) ? OK : R.string.error_password_mismatch;
    }

    public static int description(String value) {
        if (value.isEmpty()) {
            return R.string.error_required;
        }
        return value.length() < 10 ? R.string.error_description_short : OK;
    }
}
