package com.borrowbox.app.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.borrowbox.app.database.DatabaseContract.Borrowings;
import com.borrowbox.app.database.DatabaseContract.Items;
import com.borrowbox.app.database.DatabaseContract.Requests;
import com.borrowbox.app.database.DatabaseContract.Users;

/** Creates and opens BorrowBoxDB. */
class DatabaseHelper extends SQLiteOpenHelper {

    DatabaseHelper(Context context) {
        super(context, DatabaseContract.DATABASE_NAME, null, DatabaseContract.DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        // SQLite ignores foreign keys unless each connection asks for them.
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + Users.TABLE + " ("
                + Users.ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + Users.FULL_NAME + " TEXT NOT NULL, "
                + Users.EMAIL + " TEXT NOT NULL COLLATE NOCASE UNIQUE, "
                + Users.PHONE + " TEXT NOT NULL, "
                + Users.PASSWORD + " TEXT NOT NULL, "
                + Users.PROFILE_IMAGE + " TEXT)");

        db.execSQL("CREATE TABLE " + Items.TABLE + " ("
                + Items.ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + Items.OWNER_ID + " INTEGER NOT NULL REFERENCES "
                + Users.TABLE + "(" + Users.ID + ") ON DELETE CASCADE, "
                + Items.ITEM_NAME + " TEXT NOT NULL, "
                + Items.CATEGORY + " TEXT NOT NULL, "
                + Items.DESCRIPTION + " TEXT NOT NULL, "
                + Items.IMAGE_PATH + " TEXT, "
                + Items.AVAILABILITY + " TEXT NOT NULL DEFAULT 'AVAILABLE' CHECK ("
                + Items.AVAILABILITY + " IN ('AVAILABLE','BORROWED','UNAVAILABLE')), "
                + Items.PREFERRED_DAYS + " INTEGER NOT NULL DEFAULT 7 CHECK ("
                + Items.PREFERRED_DAYS + " BETWEEN 1 AND 90), "
                + Items.CREATED_AT + " TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + Requests.TABLE + " ("
                + Requests.ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + Requests.ITEM_ID + " INTEGER NOT NULL REFERENCES "
                + Items.TABLE + "(" + Items.ID + ") ON DELETE CASCADE, "
                + Requests.BORROWER_ID + " INTEGER NOT NULL REFERENCES "
                + Users.TABLE + "(" + Users.ID + ") ON DELETE CASCADE, "
                + Requests.OWNER_ID + " INTEGER NOT NULL REFERENCES "
                + Users.TABLE + "(" + Users.ID + ") ON DELETE CASCADE, "
                + Requests.REQUEST_DATE + " TEXT NOT NULL, "
                + Requests.RETURN_DATE + " TEXT NOT NULL, "
                + Requests.STATUS + " TEXT NOT NULL DEFAULT 'PENDING' CHECK ("
                + Requests.STATUS + " IN ('PENDING','ACCEPTED','REJECTED','CANCELLED')), "
                + "CHECK (" + Requests.BORROWER_ID + " <> " + Requests.OWNER_ID + "), "
                + "CHECK (" + Requests.RETURN_DATE + " > " + Requests.REQUEST_DATE + "))");

        db.execSQL("CREATE TABLE " + Borrowings.TABLE + " ("
                + Borrowings.ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + Borrowings.REQUEST_ID + " INTEGER NOT NULL UNIQUE REFERENCES "
                + Requests.TABLE + "(" + Requests.ID + ") ON DELETE CASCADE, "
                + Borrowings.ITEM_ID + " INTEGER NOT NULL REFERENCES "
                + Items.TABLE + "(" + Items.ID + ") ON DELETE CASCADE, "
                + Borrowings.BORROWER_ID + " INTEGER NOT NULL REFERENCES "
                + Users.TABLE + "(" + Users.ID + ") ON DELETE CASCADE, "
                + Borrowings.BORROW_DATE + " TEXT NOT NULL, "
                + Borrowings.RETURN_DATE + " TEXT NOT NULL, "
                + Borrowings.RETURN_STATUS + " TEXT NOT NULL DEFAULT 'BORROWED' CHECK ("
                + Borrowings.RETURN_STATUS + " IN ('BORROWED','RETURNED')))");

        db.execSQL("CREATE INDEX idx_items_owner ON "
                + Items.TABLE + "(" + Items.OWNER_ID + ")");
        db.execSQL("CREATE INDEX idx_requests_owner ON "
                + Requests.TABLE + "(" + Requests.OWNER_ID + ")");
        db.execSQL("CREATE INDEX idx_borrowings_borrower ON "
                + Borrowings.TABLE + "(" + Borrowings.BORROWER_ID + ")");

        // The database itself refuses a second pending request from the same person
        // and a second open borrowing of the same item.
        db.execSQL("CREATE UNIQUE INDEX idx_one_pending_request ON "
                + Requests.TABLE + "(" + Requests.ITEM_ID + ", " + Requests.BORROWER_ID + ") WHERE "
                + Requests.STATUS + " = 'PENDING'");
        db.execSQL("CREATE UNIQUE INDEX idx_one_open_borrowing ON "
                + Borrowings.TABLE + "(" + Borrowings.ITEM_ID + ") WHERE "
                + Borrowings.RETURN_STATUS + " = 'BORROWED'");

        DemoData.insert(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 is the first schema. When DATABASE_VERSION goes up, add
        // "if (oldVersion < 2) { ALTER TABLE ... }" steps here so people keep their data.
    }
}
