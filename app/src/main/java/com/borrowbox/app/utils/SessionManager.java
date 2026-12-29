package com.borrowbox.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

/** Remembers which account is signed in on this phone. */
public class SessionManager {

    public static final long NO_USER = -1;
    private static final String KEY_USER_ID = "user_id";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences("session", Context.MODE_PRIVATE);
    }

    public void signIn(long userId) {
        prefs.edit().putLong(KEY_USER_ID, userId).apply();
    }

    public void signOut() {
        prefs.edit().remove(KEY_USER_ID).apply();
    }

    public long getUserId() {
        return prefs.getLong(KEY_USER_ID, NO_USER);
    }
}
