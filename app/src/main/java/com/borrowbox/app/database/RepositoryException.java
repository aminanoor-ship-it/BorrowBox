package com.borrowbox.app.database;

import androidx.annotation.StringRes;

/** A rule was broken in a way the user can understand, such as "email already registered". */
public class RepositoryException extends Exception {

    @StringRes
    public final int messageRes;

    public RepositoryException(@StringRes int messageRes) {
        super("Rule broken: string resource " + messageRes);
        this.messageRes = messageRes;
    }
}
