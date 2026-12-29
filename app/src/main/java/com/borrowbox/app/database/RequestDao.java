package com.borrowbox.app.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import com.borrowbox.app.database.DatabaseContract.Items;
import com.borrowbox.app.database.DatabaseContract.Requests;
import com.borrowbox.app.database.DatabaseContract.Users;
import com.borrowbox.app.models.BorrowRequest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Reads and writes the BorrowRequests table. */
class RequestDao {

    private static final String SELECT = "SELECT r.*, i." + Items.ITEM_NAME + ", i." + Items.CATEGORY
            + ", i." + Items.IMAGE_PATH + ", b." + Users.FULL_NAME + " AS borrower_name, o."
            + Users.FULL_NAME + " AS owner_name FROM " + Requests.TABLE + " r"
            + " JOIN " + Items.TABLE + " i ON i." + Items.ID + " = r." + Requests.ITEM_ID
            + " JOIN " + Users.TABLE + " b ON b." + Users.ID + " = r." + Requests.BORROWER_ID
            + " JOIN " + Users.TABLE + " o ON o." + Users.ID + " = r." + Requests.OWNER_ID;
    /** Requests that still need an answer come first. */
    private static final String ORDER = " ORDER BY r." + Requests.STATUS + " = 'PENDING' DESC, r."
            + Requests.REQUEST_DATE + " DESC, r." + Requests.ID + " DESC";

    private final SQLiteDatabase db;

    RequestDao(SQLiteDatabase db) {
        this.db = db;
    }

    long insert(BorrowRequest request) {
        ContentValues v = new ContentValues();
        v.put(Requests.ITEM_ID, request.itemId);
        v.put(Requests.BORROWER_ID, request.borrowerId);
        v.put(Requests.OWNER_ID, request.ownerId);
        v.put(Requests.REQUEST_DATE, request.requestDate.toString());
        v.put(Requests.RETURN_DATE, request.returnDate.toString());
        v.put(Requests.STATUS, BorrowRequest.Status.PENDING.name());
        return db.insertOrThrow(Requests.TABLE, null, v);
    }

    void setStatus(long requestId, BorrowRequest.Status status) {
        db.update(Requests.TABLE, statusValue(status), Requests.ID + " = ?",
                new String[]{String.valueOf(requestId)});
    }

    void rejectPendingForItem(long itemId) {
        db.update(Requests.TABLE, statusValue(BorrowRequest.Status.REJECTED),
                Requests.ITEM_ID + " = ? AND " + Requests.STATUS + " = 'PENDING'",
                new String[]{String.valueOf(itemId)});
    }

    BorrowRequest find(long requestId) {
        List<BorrowRequest> found = list(" WHERE r." + Requests.ID + " = ?", requestId);
        return found.isEmpty() ? null : found.get(0);
    }

    List<BorrowRequest> incoming(long ownerId) {
        return list(" WHERE r." + Requests.OWNER_ID + " = ?" + ORDER, ownerId);
    }

    List<BorrowRequest> outgoing(long borrowerId) {
        return list(" WHERE r." + Requests.BORROWER_ID + " = ?" + ORDER, borrowerId);
    }

    int countPendingIncoming(long ownerId) {
        return (int) DatabaseUtils.queryNumEntries(db, Requests.TABLE,
                Requests.OWNER_ID + " = ? AND " + Requests.STATUS + " = 'PENDING'",
                new String[]{String.valueOf(ownerId)});
    }

    boolean hasPending(long borrowerId, long itemId) {
        return DatabaseUtils.queryNumEntries(db, Requests.TABLE,
                Requests.BORROWER_ID + " = ? AND " + Requests.ITEM_ID + " = ? AND "
                        + Requests.STATUS + " = 'PENDING'",
                new String[]{String.valueOf(borrowerId), String.valueOf(itemId)}) > 0;
    }

    private List<BorrowRequest> list(String where, long id) {
        List<BorrowRequest> requests = new ArrayList<>();
        try (Cursor c = db.rawQuery(SELECT + where, new String[]{String.valueOf(id)})) {
            while (c.moveToNext()) {
                BorrowRequest r = new BorrowRequest();
                r.id = c.getLong(c.getColumnIndexOrThrow(Requests.ID));
                r.itemId = c.getLong(c.getColumnIndexOrThrow(Requests.ITEM_ID));
                r.borrowerId = c.getLong(c.getColumnIndexOrThrow(Requests.BORROWER_ID));
                r.ownerId = c.getLong(c.getColumnIndexOrThrow(Requests.OWNER_ID));
                r.requestDate = LocalDate.parse(
                        c.getString(c.getColumnIndexOrThrow(Requests.REQUEST_DATE)));
                r.returnDate = LocalDate.parse(
                        c.getString(c.getColumnIndexOrThrow(Requests.RETURN_DATE)));
                r.status = BorrowRequest.Status.valueOf(
                        c.getString(c.getColumnIndexOrThrow(Requests.STATUS)));
                r.itemName = c.getString(c.getColumnIndexOrThrow(Items.ITEM_NAME));
                r.itemCategory = c.getString(c.getColumnIndexOrThrow(Items.CATEGORY));
                r.itemImage = c.getString(c.getColumnIndexOrThrow(Items.IMAGE_PATH));
                r.borrowerName = c.getString(c.getColumnIndexOrThrow("borrower_name"));
                r.ownerName = c.getString(c.getColumnIndexOrThrow("owner_name"));
                requests.add(r);
            }
        }
        return requests;
    }

    private static ContentValues statusValue(BorrowRequest.Status status) {
        ContentValues v = new ContentValues();
        v.put(Requests.STATUS, status.name());
        return v;
    }
}
