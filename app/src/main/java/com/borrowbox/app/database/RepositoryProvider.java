package com.borrowbox.app.database;

import android.content.Context;

/** The one place that decides where data lives. Swap the implementation here to go online. */
public final class RepositoryProvider {

    private static BorrowBoxRepository instance;

    private RepositoryProvider() {
    }

    public static synchronized BorrowBoxRepository get(Context context) {
        if (instance == null) {
            instance = new LocalRepository(new DatabaseHelper(context.getApplicationContext()));
        }
        return instance;
    }
}
