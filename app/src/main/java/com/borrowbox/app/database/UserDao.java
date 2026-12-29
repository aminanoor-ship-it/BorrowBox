package com.borrowbox.app.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.borrowbox.app.database.DatabaseContract.Users;
import com.borrowbox.app.models.User;
import com.borrowbox.app.utils.PasswordHasher;

/** Reads and writes the Users table. */
class UserDao {

    private final SQLiteDatabase db;

    UserDao(SQLiteDatabase db) {
        this.db = db;
    }

    long insert(User user, String passwordHash) {
        ContentValues v = values(user);
        v.put(Users.PASSWORD, passwordHash);
        return db.insertOrThrow(Users.TABLE, null, v);
    }

    void update(User user) {
        db.update(Users.TABLE, values(user), Users.ID + " = ?", args(user.id));
    }

    User find(long id) {
        try (Cursor c = db.query(Users.TABLE, null, Users.ID + " = ?", args(id), null, null, null)) {
            return c.moveToFirst() ? read(c) : null;
        }
    }

    boolean emailTaken(String email, long exceptUserId) {
        try (Cursor c = db.query(Users.TABLE, new String[]{Users.ID},
                Users.EMAIL + " = ? AND " + Users.ID + " <> ?",
                new String[]{email, String.valueOf(exceptUserId)}, null, null, null)) {
            return c.moveToFirst();
        }
    }

    /** Names are not unique, so every account with a matching email or name is tried. */
    User findByCredentials(String identifier, String password) {
        try (Cursor c = db.query(Users.TABLE, null,
                Users.EMAIL + " = ? OR " + Users.FULL_NAME + " = ? COLLATE NOCASE",
                new String[]{identifier, identifier}, null, null,
                Users.ID)) {
            while (c.moveToNext()) {
                String hash = c.getString(c.getColumnIndexOrThrow(Users.PASSWORD));
                if (PasswordHasher.matches(password, hash)) {
                    return read(c);
                }
            }
            return null;
        }
    }

    private static ContentValues values(User user) {
        ContentValues v = new ContentValues();
        v.put(Users.FULL_NAME, user.fullName);
        v.put(Users.EMAIL, user.email);
        v.put(Users.PHONE, user.phone);
        v.put(Users.PROFILE_IMAGE, user.profileImage);
        return v;
    }

    private static User read(Cursor c) {
        User user = new User();
        user.id = c.getLong(c.getColumnIndexOrThrow(Users.ID));
        user.fullName = c.getString(c.getColumnIndexOrThrow(Users.FULL_NAME));
        user.email = c.getString(c.getColumnIndexOrThrow(Users.EMAIL));
        user.phone = c.getString(c.getColumnIndexOrThrow(Users.PHONE));
        user.profileImage = c.getString(c.getColumnIndexOrThrow(Users.PROFILE_IMAGE));
        return user;
    }

    private static String[] args(long id) {
        return new String[]{String.valueOf(id)};
    }
}
