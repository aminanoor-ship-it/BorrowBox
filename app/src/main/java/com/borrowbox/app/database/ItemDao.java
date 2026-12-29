package com.borrowbox.app.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.borrowbox.app.database.DatabaseContract.Items;
import com.borrowbox.app.database.DatabaseContract.Users;
import com.borrowbox.app.models.Item;

import java.util.ArrayList;
import java.util.List;

/** Reads and writes the Items table. */
class ItemDao {

    private static final String SELECT = "SELECT i.*, u." + Users.FULL_NAME + " AS owner_name, u."
            + Users.EMAIL + " AS owner_email, u." + Users.PHONE + " AS owner_phone, u."
            + Users.PROFILE_IMAGE + " AS owner_image FROM " + Items.TABLE + " i JOIN "
            + Users.TABLE + " u ON u." + Users.ID + " = i." + Items.OWNER_ID;
    private static final String NEWEST_FIRST =
            " ORDER BY i." + Items.CREATED_AT + " DESC, i." + Items.ID + " DESC";

    private final SQLiteDatabase db;

    ItemDao(SQLiteDatabase db) {
        this.db = db;
    }

    long insert(Item item) {
        ContentValues v = values(item);
        v.put(Items.OWNER_ID, item.ownerId);
        v.put(Items.CREATED_AT, item.createdAt);
        return db.insertOrThrow(Items.TABLE, null, v);
    }

    void update(Item item) {
        db.update(Items.TABLE, values(item), Items.ID + " = ?", args(item.id));
    }

    void setAvailability(long itemId, Item.Availability availability) {
        ContentValues v = new ContentValues();
        v.put(Items.AVAILABILITY, availability.name());
        db.update(Items.TABLE, v, Items.ID + " = ?", args(itemId));
    }

    void delete(long itemId) {
        db.delete(Items.TABLE, Items.ID + " = ?", args(itemId));
    }

    Item find(long itemId) {
        List<Item> found = list(SELECT + " WHERE i." + Items.ID + " = ?", args(itemId));
        return found.isEmpty() ? null : found.get(0);
    }

    List<Item> ownedBy(long ownerId) {
        return list(SELECT + " WHERE i." + Items.OWNER_ID + " = ?" + NEWEST_FIRST, args(ownerId));
    }

    List<Item> recentFromOthers(long viewerId, int limit) {
        return list(SELECT + " WHERE i." + Items.OWNER_ID + " <> ?" + NEWEST_FIRST + " LIMIT ?",
                new String[]{String.valueOf(viewerId), String.valueOf(limit)});
    }

    List<Item> search(long viewerId, String query, String category, boolean availableOnly) {
        StringBuilder sql = new StringBuilder(SELECT)
                .append(" WHERE i.").append(Items.OWNER_ID).append(" <> ?");
        List<String> args = new ArrayList<>();
        args.add(String.valueOf(viewerId));
        if (availableOnly) {
            sql.append(" AND i.").append(Items.AVAILABILITY).append(" = 'AVAILABLE'");
        }
        if (category != null) {
            sql.append(" AND i.").append(Items.CATEGORY).append(" = ?");
            args.add(category);
        }
        if (!query.isEmpty()) {
            sql.append(" AND (i.").append(Items.ITEM_NAME).append(" LIKE ? ESCAPE '\\' OR i.")
                    .append(Items.DESCRIPTION).append(" LIKE ? ESCAPE '\\' OR u.")
                    .append(Users.FULL_NAME).append(" LIKE ? ESCAPE '\\')");
            // Typed % and _ are text to look for, not wildcards.
            String pattern = "%" + query.replace("\\", "\\\\")
                    .replace("%", "\\%").replace("_", "\\_") + "%";
            args.add(pattern);
            args.add(pattern);
            args.add(pattern);
        }
        return list(sql + NEWEST_FIRST, args.toArray(new String[0]));
    }

    private List<Item> list(String sql, String[] args) {
        List<Item> items = new ArrayList<>();
        try (Cursor c = db.rawQuery(sql, args)) {
            while (c.moveToNext()) {
                Item item = new Item();
                item.id = c.getLong(c.getColumnIndexOrThrow(Items.ID));
                item.ownerId = c.getLong(c.getColumnIndexOrThrow(Items.OWNER_ID));
                item.name = c.getString(c.getColumnIndexOrThrow(Items.ITEM_NAME));
                item.category = c.getString(c.getColumnIndexOrThrow(Items.CATEGORY));
                item.description = c.getString(c.getColumnIndexOrThrow(Items.DESCRIPTION));
                item.imagePath = c.getString(c.getColumnIndexOrThrow(Items.IMAGE_PATH));
                item.availability = Item.Availability.valueOf(
                        c.getString(c.getColumnIndexOrThrow(Items.AVAILABILITY)));
                item.preferredDays = c.getInt(c.getColumnIndexOrThrow(Items.PREFERRED_DAYS));
                item.createdAt = c.getString(c.getColumnIndexOrThrow(Items.CREATED_AT));
                item.ownerName = c.getString(c.getColumnIndexOrThrow("owner_name"));
                item.ownerEmail = c.getString(c.getColumnIndexOrThrow("owner_email"));
                item.ownerPhone = c.getString(c.getColumnIndexOrThrow("owner_phone"));
                item.ownerImage = c.getString(c.getColumnIndexOrThrow("owner_image"));
                items.add(item);
            }
        }
        return items;
    }

    private static ContentValues values(Item item) {
        ContentValues v = new ContentValues();
        v.put(Items.ITEM_NAME, item.name);
        v.put(Items.CATEGORY, item.category);
        v.put(Items.DESCRIPTION, item.description);
        v.put(Items.IMAGE_PATH, item.imagePath);
        v.put(Items.AVAILABILITY, item.availability.name());
        v.put(Items.PREFERRED_DAYS, item.preferredDays);
        return v;
    }

    private static String[] args(long id) {
        return new String[]{String.valueOf(id)};
    }
}
