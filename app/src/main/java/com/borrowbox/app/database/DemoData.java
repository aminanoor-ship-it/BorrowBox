package com.borrowbox.app.database;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

import com.borrowbox.app.database.DatabaseContract.Borrowings;
import com.borrowbox.app.database.DatabaseContract.Items;
import com.borrowbox.app.database.DatabaseContract.Requests;
import com.borrowbox.app.database.DatabaseContract.Users;
import com.borrowbox.app.utils.Categories;
import com.borrowbox.app.utils.PasswordHasher;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/** Sample accounts and items, inserted once when the database is first created. */
public final class DemoData {

    /** Shown on the login screen so the prototype can be tried straight away. */
    public static final String DEMO_EMAIL = "sara@borrowbox.demo";
    public static final String DEMO_PASSWORD = "demo1234";

    private DemoData() {
    }

    static void insert(SQLiteDatabase db) {
        String hash = PasswordHasher.hash(DEMO_PASSWORD);
        long sara = user(db, "Sara Ahmed", DEMO_EMAIL, "+1 555 010 0101", hash);
        long omar = user(db, "Omar Khan", "omar@borrowbox.demo", "+1 555 010 0102", hash);
        long lina = user(db, "Lina Haddad", "lina@borrowbox.demo", "+1 555 010 0103", hash);

        long drill = item(db, omar, "Cordless drill", Categories.TOOLS, "BORROWED", 7, 12,
                "18V drill with two batteries, a charger and a box of wood and masonry bits.");
        item(db, omar, "Folding ladder", Categories.TOOLS, "AVAILABLE", 3, 9,
                "Three-metre aluminium ladder. Light enough for one person, fits in a hatchback.");
        item(db, omar, "Two-person tent", Categories.OUTDOOR, "AVAILABLE", 5, 4,
                "Waterproof tent with pegs and a groundsheet. Please dry it before packing it away.");
        item(db, omar, "Football and pump", Categories.SPORTS, "AVAILABLE", 7, 1,
                "Size 5 match ball with a hand pump and spare needle.");

        long mixer = item(db, lina, "Stand mixer", Categories.KITCHEN, "AVAILABLE", 4, 8,
                "Five-litre bowl with whisk, dough hook and paddle. Heavy, so bring a car.");
        item(db, lina, "Mini projector", Categories.ELECTRONICS, "AVAILABLE", 3, 6,
                "HD projector with HDMI cable and remote. Works best in a dark room.");
        item(db, lina, "Party lights", Categories.PARTY, "AVAILABLE", 3, 2,
                "Two ten-metre strings of warm white lights, safe for indoors and outdoors.");
        long novels = item(db, lina, "Mystery novel set", Categories.BOOKS, "UNAVAILABLE", 21, 15,
                "Six paperback mysteries in good condition.");

        long camera = item(db, sara, "Mirrorless camera", Categories.ELECTRONICS, "BORROWED", 5, 14,
                "24-megapixel camera with a standard zoom lens, two batteries and a padded bag.");
        long racket = item(db, sara, "Tennis rackets", Categories.SPORTS, "AVAILABLE", 7, 5,
                "Two adult rackets and a tube of balls.");
        item(db, sara, "Board game box", Categories.OTHER, "AVAILABLE", 10, 3,
                "Four family games for two to six players. All pieces counted.");

        LocalDate today = LocalDate.now();

        // Sara has Omar's drill for three more days.
        borrowing(db, request(db, drill, sara, omar, today.minusDays(5), today.plusDays(3), "ACCEPTED"),
                drill, sara, today.minusDays(4), today.plusDays(3), "BORROWED");
        // Lina is two days late with Sara's camera.
        borrowing(db, request(db, camera, lina, sara, today.minusDays(8), today.minusDays(2), "ACCEPTED"),
                camera, lina, today.minusDays(7), today.minusDays(2), "BORROWED");
        // Sara borrowed the novels earlier and gave them back.
        borrowing(db, request(db, novels, sara, lina, today.minusDays(14), today.minusDays(6), "ACCEPTED"),
                novels, sara, today.minusDays(13), today.minusDays(6), "RETURNED");

        request(db, racket, omar, sara, today, today.plusDays(6), "PENDING");
        request(db, mixer, sara, lina, today, today.plusDays(4), "PENDING");
    }

    private static long user(SQLiteDatabase db, String name, String email, String phone, String hash) {
        ContentValues v = new ContentValues();
        v.put(Users.FULL_NAME, name);
        v.put(Users.EMAIL, email);
        v.put(Users.PHONE, phone);
        v.put(Users.PASSWORD, hash);
        return db.insertOrThrow(Users.TABLE, null, v);
    }

    private static long item(SQLiteDatabase db, long ownerId, String name, String category,
                             String availability, int days, int addedDaysAgo, String description) {
        ContentValues v = new ContentValues();
        v.put(Items.OWNER_ID, ownerId);
        v.put(Items.ITEM_NAME, name);
        v.put(Items.CATEGORY, category);
        v.put(Items.DESCRIPTION, description);
        v.put(Items.AVAILABILITY, availability);
        v.put(Items.PREFERRED_DAYS, days);
        v.put(Items.CREATED_AT, LocalDateTime.now().minusDays(addedDaysAgo)
                .truncatedTo(ChronoUnit.SECONDS).toString());
        return db.insertOrThrow(Items.TABLE, null, v);
    }

    private static long request(SQLiteDatabase db, long itemId, long borrowerId, long ownerId,
                                LocalDate requested, LocalDate returns, String status) {
        ContentValues v = new ContentValues();
        v.put(Requests.ITEM_ID, itemId);
        v.put(Requests.BORROWER_ID, borrowerId);
        v.put(Requests.OWNER_ID, ownerId);
        v.put(Requests.REQUEST_DATE, requested.toString());
        v.put(Requests.RETURN_DATE, returns.toString());
        v.put(Requests.STATUS, status);
        return db.insertOrThrow(Requests.TABLE, null, v);
    }

    private static void borrowing(SQLiteDatabase db, long requestId, long itemId, long borrowerId,
                                  LocalDate borrowed, LocalDate returns, String status) {
        ContentValues v = new ContentValues();
        v.put(Borrowings.REQUEST_ID, requestId);
        v.put(Borrowings.ITEM_ID, itemId);
        v.put(Borrowings.BORROWER_ID, borrowerId);
        v.put(Borrowings.BORROW_DATE, borrowed.toString());
        v.put(Borrowings.RETURN_DATE, returns.toString());
        v.put(Borrowings.RETURN_STATUS, status);
        db.insertOrThrow(Borrowings.TABLE, null, v);
    }
}
