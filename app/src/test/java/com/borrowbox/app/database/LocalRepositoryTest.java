package com.borrowbox.app.database;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.core.app.ApplicationProvider;

import com.borrowbox.app.R;
import com.borrowbox.app.models.BorrowRequest;
import com.borrowbox.app.models.Borrowing;
import com.borrowbox.app.models.Item;
import com.borrowbox.app.models.User;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.function.ThrowingRunnable;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.time.LocalDate;
import java.util.List;

/** The borrowing rules, run against a real SQLite database. */
@RunWith(RobolectricTestRunner.class)
public class LocalRepositoryTest {

    private static final LocalDate TODAY = LocalDate.now();
    private DatabaseHelper helper;
    private LocalRepository repository;
    private User owner;
    private User borrower;
    private User other;
    private Item item;

    @Before
    public void setUp() throws Exception {
        helper = new DatabaseHelper(ApplicationProvider.getApplicationContext());
        repository = new LocalRepository(helper);
        owner = repository.register("Test Owner", "Owner@Example.com", "5550001", "password1");
        borrower = repository.register("Test Borrower", "b@example.com", "5550002", "password2");
        other = repository.register("Test Other", "o@example.com", "5550003", "password3");
        item = newItem("Unicycle", "Blue, 100% fun");
        repository.addItem(item);
    }

    @After
    public void tearDown() {
        helper.close();
    }

    private Item newItem(String name, String description) {
        Item i = new Item();
        i.ownerId = owner.id;
        i.name = name;
        i.category = "sports";
        i.description = description;
        return i;
    }

    private static void assertRule(int messageRes, ThrowingRunnable action) {
        assertEquals(messageRes, assertThrows(RepositoryException.class, action).messageRes);
    }

    private Item.Availability availability() throws Exception {
        return repository.getItem(item.id).availability;
    }

    @Test
    public void databaseNameAndTablesMatchTheBrief() {
        assertEquals("BorrowBoxDB", helper.getDatabaseName());
        for (String table : new String[]{"Users", "Items", "BorrowRequests", "Borrowings"}) {
            try (Cursor c = helper.getReadableDatabase().rawQuery(
                    "SELECT 1 FROM sqlite_master WHERE type='table' AND name=?", new String[]{table})) {
                assertTrue(table, c.moveToFirst());
            }
        }
    }

    @Test
    public void loginAcceptsEmailOrNameInAnyCase() throws Exception {
        assertEquals(owner.id, repository.login("OWNER@example.com", "password1").id);
        assertEquals(owner.id, repository.login("test owner", "password1").id);
        assertRule(R.string.error_wrong_credentials, () -> repository.login("test owner", "nope"));
        assertRule(R.string.error_wrong_credentials, () -> repository.login("nobody", "password1"));
    }

    @Test
    public void peopleWithTheSameNameAreToldApartByPassword() throws Exception {
        User twin = repository.register("Test Owner", "twin@example.com", "5550009", "different9");
        assertEquals(twin.id, repository.login("Test Owner", "different9").id);
        assertEquals(owner.id, repository.login("Test Owner", "password1").id);
    }

    @Test
    public void passwordIsNotStoredAsText() {
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT password FROM Users WHERE id=" + owner.id, null)) {
            assertTrue(c.moveToFirst());
            assertFalse(c.getString(0).contains("password1"));
        }
    }

    @Test
    public void emailMustBeUnique() throws Exception {
        assertRule(R.string.error_email_taken,
                () -> repository.register("X Y", "OWNER@EXAMPLE.COM", "5550004", "password4"));
        borrower.email = "owner@example.com";
        assertRule(R.string.error_email_taken, () -> repository.updateProfile(borrower));
        owner.fullName = "New Name";
        repository.updateProfile(owner);
        assertEquals("New Name", repository.getUser(owner.id).fullName);
    }

    @Test
    public void searchFindsTextAndSkipsOwnItems() {
        assertEquals(1, repository.searchItems(borrower.id, "UNICYC", null, true).size());
        assertEquals(1, repository.searchItems(borrower.id, "test own", "sports", true).size());
        assertEquals(0, repository.searchItems(borrower.id, "unicycle", "books", true).size());
        assertEquals(0, repository.searchItems(owner.id, "unicycle", null, false).size());
    }

    @Test
    public void searchTreatsWildcardsAsText() {
        List<Item> found = repository.searchItems(borrower.id, "100%", null, false);
        assertEquals(1, found.size());
        assertEquals(item.id, found.get(0).id);
        assertEquals(0, repository.searchItems(borrower.id, "Uni_ycle", null, false).size());
    }

    @Test
    public void acceptingThenReturningChangesAvailability() throws Exception {
        long request = repository.requestItem(borrower.id, item.id, TODAY.plusDays(5));
        assertEquals(Item.Availability.AVAILABLE, availability());
        assertEquals(1, repository.countPendingIncoming(owner.id));

        repository.acceptRequest(owner.id, request);
        assertEquals(Item.Availability.BORROWED, availability());
        Borrowing borrowing = repository.getBorrowedBy(borrower.id).get(0);
        assertEquals(TODAY, borrowing.borrowDate);
        assertEquals(TODAY.plusDays(5), borrowing.returnDate);
        assertTrue(borrowing.isActive());
        assertEquals(borrowing.id, repository.getLentBy(owner.id).get(0).id);
        assertRule(R.string.error_item_unavailable,
                () -> repository.requestItem(other.id, item.id, TODAY.plusDays(5)));

        repository.markReturned(borrower.id, borrowing.id);
        assertEquals(Item.Availability.AVAILABLE, availability());
        assertFalse(repository.getBorrowedBy(borrower.id).get(0).isActive());
        assertRule(R.string.error_already_returned,
                () -> repository.markReturned(owner.id, borrowing.id));

        // It can be borrowed again.
        repository.acceptRequest(owner.id,
                repository.requestItem(other.id, item.id, TODAY.plusDays(2)));
        assertEquals(Item.Availability.BORROWED, availability());
    }

    @Test
    public void ownerCanConfirmReturnButStrangersCannot() throws Exception {
        repository.acceptRequest(owner.id,
                repository.requestItem(borrower.id, item.id, TODAY.plusDays(5)));
        long id = repository.getLentBy(owner.id).get(0).id;
        assertRule(R.string.error_not_allowed, () -> repository.markReturned(other.id, id));
        repository.markReturned(owner.id, id);
        assertEquals(Item.Availability.AVAILABLE, availability());
    }

    @Test
    public void acceptingOneRequestRejectsTheOthers() throws Exception {
        long first = repository.requestItem(borrower.id, item.id, TODAY.plusDays(5));
        repository.requestItem(other.id, item.id, TODAY.plusDays(3));
        repository.acceptRequest(owner.id, first);
        assertEquals(BorrowRequest.Status.ACCEPTED,
                repository.getOutgoingRequests(borrower.id).get(0).status);
        assertEquals(BorrowRequest.Status.REJECTED,
                repository.getOutgoingRequests(other.id).get(0).status);
    }

    @Test
    public void requestRules() throws Exception {
        assertRule(R.string.error_own_item,
                () -> repository.requestItem(owner.id, item.id, TODAY.plusDays(1)));
        assertRule(R.string.error_return_date_past,
                () -> repository.requestItem(borrower.id, item.id, TODAY));
        repository.requestItem(borrower.id, item.id, TODAY.plusDays(1));
        assertRule(R.string.error_already_requested,
                () -> repository.requestItem(borrower.id, item.id, TODAY.plusDays(2)));

        item.availability = Item.Availability.UNAVAILABLE;
        repository.updateItem(owner.id, item);
        assertRule(R.string.error_item_unavailable,
                () -> repository.requestItem(other.id, item.id, TODAY.plusDays(2)));
    }

    @Test
    public void onlyTheRightPersonCanAnswerARequest() throws Exception {
        long request = repository.requestItem(borrower.id, item.id, TODAY.plusDays(5));
        assertRule(R.string.error_not_allowed, () -> repository.acceptRequest(borrower.id, request));
        assertRule(R.string.error_not_allowed, () -> repository.rejectRequest(other.id, request));
        assertRule(R.string.error_not_allowed, () -> repository.cancelRequest(owner.id, request));
        repository.cancelRequest(borrower.id, request);
        assertRule(R.string.error_request_closed, () -> repository.acceptRequest(owner.id, request));
        assertEquals(Item.Availability.AVAILABLE, availability());
        // A cancelled request does not block a new one.
        repository.rejectRequest(owner.id,
                repository.requestItem(borrower.id, item.id, TODAY.plusDays(5)));
        assertEquals(BorrowRequest.Status.REJECTED,
                repository.getOutgoingRequests(borrower.id).get(0).status);
    }

    @Test
    public void expiredRequestCannotBeAccepted() throws Exception {
        long request = repository.requestItem(borrower.id, item.id, TODAY.plusDays(5));
        helper.getWritableDatabase().execSQL("UPDATE BorrowRequests SET request_date='"
                + TODAY.minusDays(9) + "', return_date='" + TODAY.minusDays(1) + "' WHERE id=" + request);
        assertRule(R.string.error_request_expired, () -> repository.acceptRequest(owner.id, request));
        assertEquals(Item.Availability.AVAILABLE, availability());
    }

    @Test
    public void borrowedItemsCannotBeFreedOrDeletedByEditing() throws Exception {
        repository.acceptRequest(owner.id,
                repository.requestItem(borrower.id, item.id, TODAY.plusDays(5)));
        item.availability = Item.Availability.AVAILABLE;
        item.name = "Red unicycle";
        repository.updateItem(owner.id, item);
        assertEquals("Red unicycle", repository.getItem(item.id).name);
        assertEquals(Item.Availability.BORROWED, availability());
        assertRule(R.string.error_delete_borrowed, () -> repository.deleteItem(owner.id, item.id));
    }

    @Test
    public void onlyTheOwnerCanEditOrDelete() throws Exception {
        assertRule(R.string.error_not_allowed, () -> repository.updateItem(borrower.id, item));
        assertRule(R.string.error_not_allowed, () -> repository.deleteItem(borrower.id, item.id));
        repository.requestItem(borrower.id, item.id, TODAY.plusDays(5));
        repository.deleteItem(owner.id, item.id);
        assertRule(R.string.error_item_missing, () -> repository.getItem(item.id));
        assertEquals(0, repository.getOutgoingRequests(borrower.id).size());
    }

    @Test
    public void databaseRefusesBrokenRows() {
        SQLiteDatabase db = helper.getWritableDatabase();
        assertThrows(SQLiteConstraintException.class, () -> db.execSQL(
                "INSERT INTO Items (owner_id,item_name,category,description,created_at)"
                        + " VALUES (9999,'x','x','x','x')"));
        assertThrows(SQLiteConstraintException.class, () -> db.execSQL(
                "INSERT INTO BorrowRequests (item_id,borrower_id,owner_id,request_date,return_date)"
                        + " VALUES (" + item.id + "," + owner.id + "," + owner.id
                        + ",'2026-01-01','2026-01-02')"));
    }

    @Test
    public void demoAccountsWork() throws Exception {
        User sara = repository.login(DemoData.DEMO_EMAIL, DemoData.DEMO_PASSWORD);
        assertTrue(repository.getBorrowedBy(sara.id).get(0).isActive());
        assertEquals(1, repository.countPendingIncoming(sara.id));
        assertNull(repository.getUser(-1));
    }
}
