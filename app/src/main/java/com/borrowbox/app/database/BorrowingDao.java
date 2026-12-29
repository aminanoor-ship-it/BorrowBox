package com.borrowbox.app.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.borrowbox.app.database.DatabaseContract.Borrowings;
import com.borrowbox.app.database.DatabaseContract.Items;
import com.borrowbox.app.database.DatabaseContract.Users;
import com.borrowbox.app.models.BorrowRequest;
import com.borrowbox.app.models.Borrowing;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Reads and writes the Borrowings table. */
class BorrowingDao {

    private static final String SELECT = "SELECT w.*, i." + Items.OWNER_ID + ", i." + Items.ITEM_NAME
            + ", i." + Items.CATEGORY + ", i." + Items.IMAGE_PATH
            + ", b." + Users.FULL_NAME + " AS borrower_name, b." + Users.PHONE + " AS borrower_phone"
            + ", o." + Users.FULL_NAME + " AS owner_name, o." + Users.PHONE + " AS owner_phone"
            + " FROM " + Borrowings.TABLE + " w"
            + " JOIN " + Items.TABLE + " i ON i." + Items.ID + " = w." + Borrowings.ITEM_ID
            + " JOIN " + Users.TABLE + " b ON b." + Users.ID + " = w." + Borrowings.BORROWER_ID
            + " JOIN " + Users.TABLE + " o ON o." + Users.ID + " = i." + Items.OWNER_ID;
    /** Open borrowings first, soonest due at the top; then the history, latest first. */
    private static final String ORDER = " ORDER BY w." + Borrowings.RETURN_STATUS
            + " = 'BORROWED' DESC, CASE WHEN w." + Borrowings.RETURN_STATUS + " = 'BORROWED' THEN w."
            + Borrowings.RETURN_DATE + " END ASC, w." + Borrowings.BORROW_DATE + " DESC, w."
            + Borrowings.ID + " DESC";

    private final SQLiteDatabase db;

    BorrowingDao(SQLiteDatabase db) {
        this.db = db;
    }

    void insert(BorrowRequest request, LocalDate borrowDate) {
        ContentValues v = new ContentValues();
        v.put(Borrowings.REQUEST_ID, request.id);
        v.put(Borrowings.ITEM_ID, request.itemId);
        v.put(Borrowings.BORROWER_ID, request.borrowerId);
        v.put(Borrowings.BORROW_DATE, borrowDate.toString());
        v.put(Borrowings.RETURN_DATE, request.returnDate.toString());
        v.put(Borrowings.RETURN_STATUS, Borrowing.ReturnStatus.BORROWED.name());
        db.insertOrThrow(Borrowings.TABLE, null, v);
    }

    void markReturned(long borrowingId) {
        ContentValues v = new ContentValues();
        v.put(Borrowings.RETURN_STATUS, Borrowing.ReturnStatus.RETURNED.name());
        db.update(Borrowings.TABLE, v, Borrowings.ID + " = ?",
                new String[]{String.valueOf(borrowingId)});
    }

    Borrowing find(long borrowingId) {
        List<Borrowing> found = list(" WHERE w." + Borrowings.ID + " = ?", borrowingId);
        return found.isEmpty() ? null : found.get(0);
    }

    List<Borrowing> borrowedBy(long borrowerId) {
        return list(" WHERE w." + Borrowings.BORROWER_ID + " = ?" + ORDER, borrowerId);
    }

    List<Borrowing> lentBy(long ownerId) {
        return list(" WHERE i." + Items.OWNER_ID + " = ?" + ORDER, ownerId);
    }

    private List<Borrowing> list(String where, long id) {
        List<Borrowing> borrowings = new ArrayList<>();
        try (Cursor c = db.rawQuery(SELECT + where, new String[]{String.valueOf(id)})) {
            while (c.moveToNext()) {
                Borrowing b = new Borrowing();
                b.id = c.getLong(c.getColumnIndexOrThrow(Borrowings.ID));
                b.requestId = c.getLong(c.getColumnIndexOrThrow(Borrowings.REQUEST_ID));
                b.itemId = c.getLong(c.getColumnIndexOrThrow(Borrowings.ITEM_ID));
                b.borrowerId = c.getLong(c.getColumnIndexOrThrow(Borrowings.BORROWER_ID));
                b.borrowDate = LocalDate.parse(
                        c.getString(c.getColumnIndexOrThrow(Borrowings.BORROW_DATE)));
                b.returnDate = LocalDate.parse(
                        c.getString(c.getColumnIndexOrThrow(Borrowings.RETURN_DATE)));
                b.returnStatus = Borrowing.ReturnStatus.valueOf(
                        c.getString(c.getColumnIndexOrThrow(Borrowings.RETURN_STATUS)));
                b.ownerId = c.getLong(c.getColumnIndexOrThrow(Items.OWNER_ID));
                b.itemName = c.getString(c.getColumnIndexOrThrow(Items.ITEM_NAME));
                b.itemCategory = c.getString(c.getColumnIndexOrThrow(Items.CATEGORY));
                b.itemImage = c.getString(c.getColumnIndexOrThrow(Items.IMAGE_PATH));
                b.borrowerName = c.getString(c.getColumnIndexOrThrow("borrower_name"));
                b.borrowerPhone = c.getString(c.getColumnIndexOrThrow("borrower_phone"));
                b.ownerName = c.getString(c.getColumnIndexOrThrow("owner_name"));
                b.ownerPhone = c.getString(c.getColumnIndexOrThrow("owner_phone"));
                borrowings.add(b);
            }
        }
        return borrowings;
    }
}
