package com.borrowbox.app.database;

import android.database.sqlite.SQLiteDatabase;

import com.borrowbox.app.R;
import com.borrowbox.app.models.BorrowRequest;
import com.borrowbox.app.models.Borrowing;
import com.borrowbox.app.models.Item;
import com.borrowbox.app.models.User;
import com.borrowbox.app.utils.PasswordHasher;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

/**
 * Keeps everything in the phone's own SQLite database and enforces the borrowing rules. Each change
 * checks its rules and writes inside one transaction, so a half-finished change is never saved.
 */
class LocalRepository implements BorrowBoxRepository {

    private final DatabaseHelper helper;

    LocalRepository(DatabaseHelper helper) {
        this.helper = helper;
    }

    // Accounts

    @Override
    public User register(String fullName, String email, String phone, String password)
            throws RepositoryException {
        String hash = PasswordHasher.hash(password);
        User user = new User();
        user.fullName = fullName;
        user.email = email.toLowerCase(Locale.ROOT);
        user.phone = phone;
        inTransaction(db -> {
            UserDao users = new UserDao(db);
            if (users.emailTaken(user.email, 0)) {
                throw new RepositoryException(R.string.error_email_taken);
            }
            user.id = users.insert(user, hash);
        });
        return user;
    }

    @Override
    public User login(String identifier, String password) throws RepositoryException {
        User user = new UserDao(db()).findByCredentials(identifier, password);
        if (user == null) {
            throw new RepositoryException(R.string.error_wrong_credentials);
        }
        return user;
    }

    @Override
    public User getUser(long userId) {
        return new UserDao(db()).find(userId);
    }

    @Override
    public void updateProfile(User user) throws RepositoryException {
        user.email = user.email.toLowerCase(Locale.ROOT);
        inTransaction(db -> {
            UserDao users = new UserDao(db);
            if (users.emailTaken(user.email, user.id)) {
                throw new RepositoryException(R.string.error_email_taken);
            }
            users.update(user);
        });
    }

    // Items

    @Override
    public Item getItem(long itemId) throws RepositoryException {
        return requireItem(db(), itemId);
    }

    @Override
    public List<Item> getRecentItems(long viewerId, int limit) {
        return new ItemDao(db()).recentFromOthers(viewerId, limit);
    }

    @Override
    public List<Item> searchItems(long viewerId, String query, String category,
                                  boolean availableOnly) {
        return new ItemDao(db()).search(viewerId, query.trim(), category, availableOnly);
    }

    @Override
    public List<Item> getItemsOwnedBy(long ownerId) {
        return new ItemDao(db()).ownedBy(ownerId);
    }

    @Override
    public long addItem(Item item) throws RepositoryException {
        requireNotBorrowedState(item);
        item.createdAt = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString();
        inTransaction(db -> item.id = new ItemDao(db).insert(item));
        return item.id;
    }

    @Override
    public void updateItem(long actingUserId, Item item) throws RepositoryException {
        inTransaction(db -> {
            Item saved = requireOwnItem(db, actingUserId, item.id);
            if (saved.availability == Item.Availability.BORROWED) {
                // Editing must not make a borrowed item look free.
                item.availability = Item.Availability.BORROWED;
            } else {
                requireNotBorrowedState(item);
            }
            new ItemDao(db).update(item);
        });
    }

    @Override
    public void deleteItem(long actingUserId, long itemId) throws RepositoryException {
        inTransaction(db -> {
            Item saved = requireOwnItem(db, actingUserId, itemId);
            if (saved.availability == Item.Availability.BORROWED) {
                throw new RepositoryException(R.string.error_delete_borrowed);
            }
            new ItemDao(db).delete(itemId);
        });
    }

    // Requests

    @Override
    public long requestItem(long borrowerId, long itemId, LocalDate returnDate)
            throws RepositoryException {
        BorrowRequest request = new BorrowRequest();
        inTransaction(db -> {
            Item item = requireItem(db, itemId);
            if (item.ownerId == borrowerId) {
                throw new RepositoryException(R.string.error_own_item);
            }
            if (item.availability != Item.Availability.AVAILABLE) {
                throw new RepositoryException(R.string.error_item_unavailable);
            }
            LocalDate today = LocalDate.now();
            if (!returnDate.isAfter(today)) {
                throw new RepositoryException(R.string.error_return_date_past);
            }
            RequestDao requests = new RequestDao(db);
            if (requests.hasPending(borrowerId, itemId)) {
                throw new RepositoryException(R.string.error_already_requested);
            }
            request.itemId = itemId;
            request.borrowerId = borrowerId;
            request.ownerId = item.ownerId;
            request.requestDate = today;
            request.returnDate = returnDate;
            request.id = requests.insert(request);
        });
        return request.id;
    }

    @Override
    public boolean hasPendingRequest(long borrowerId, long itemId) {
        return new RequestDao(db()).hasPending(borrowerId, itemId);
    }

    @Override
    public List<BorrowRequest> getIncomingRequests(long ownerId) {
        return new RequestDao(db()).incoming(ownerId);
    }

    @Override
    public List<BorrowRequest> getOutgoingRequests(long borrowerId) {
        return new RequestDao(db()).outgoing(borrowerId);
    }

    @Override
    public int countPendingIncoming(long ownerId) {
        return new RequestDao(db()).countPendingIncoming(ownerId);
    }

    @Override
    public void acceptRequest(long actingUserId, long requestId) throws RepositoryException {
        inTransaction(db -> {
            RequestDao requests = new RequestDao(db);
            BorrowRequest request = requirePending(requests, requestId);
            requireAllowed(request.ownerId == actingUserId);
            Item item = requireItem(db, request.itemId);
            if (item.availability != Item.Availability.AVAILABLE) {
                throw new RepositoryException(R.string.error_accept_unavailable);
            }
            LocalDate today = LocalDate.now();
            if (!request.returnDate.isAfter(today)) {
                throw new RepositoryException(R.string.error_request_expired);
            }
            requests.setStatus(requestId, BorrowRequest.Status.ACCEPTED);
            requests.rejectPendingForItem(item.id);
            new BorrowingDao(db).insert(request, today);
            new ItemDao(db).setAvailability(item.id, Item.Availability.BORROWED);
        });
    }

    @Override
    public void rejectRequest(long actingUserId, long requestId) throws RepositoryException {
        inTransaction(db -> {
            RequestDao requests = new RequestDao(db);
            requireAllowed(requirePending(requests, requestId).ownerId == actingUserId);
            requests.setStatus(requestId, BorrowRequest.Status.REJECTED);
        });
    }

    @Override
    public void cancelRequest(long actingUserId, long requestId) throws RepositoryException {
        inTransaction(db -> {
            RequestDao requests = new RequestDao(db);
            requireAllowed(requirePending(requests, requestId).borrowerId == actingUserId);
            requests.setStatus(requestId, BorrowRequest.Status.CANCELLED);
        });
    }

    // Borrowings

    @Override
    public List<Borrowing> getBorrowedBy(long borrowerId) {
        return new BorrowingDao(db()).borrowedBy(borrowerId);
    }

    @Override
    public List<Borrowing> getLentBy(long ownerId) {
        return new BorrowingDao(db()).lentBy(ownerId);
    }

    @Override
    public void markReturned(long actingUserId, long borrowingId) throws RepositoryException {
        inTransaction(db -> {
            BorrowingDao borrowings = new BorrowingDao(db);
            Borrowing borrowing = borrowings.find(borrowingId);
            if (borrowing == null || !borrowing.isActive()) {
                throw new RepositoryException(R.string.error_already_returned);
            }
            requireAllowed(borrowing.borrowerId == actingUserId || borrowing.ownerId == actingUserId);
            borrowings.markReturned(borrowingId);
            new ItemDao(db).setAvailability(borrowing.itemId, Item.Availability.AVAILABLE);
        });
    }

    // Shared checks

    private static Item requireItem(SQLiteDatabase db, long itemId) throws RepositoryException {
        Item item = new ItemDao(db).find(itemId);
        if (item == null) {
            throw new RepositoryException(R.string.error_item_missing);
        }
        return item;
    }

    private static Item requireOwnItem(SQLiteDatabase db, long userId, long itemId)
            throws RepositoryException {
        Item item = requireItem(db, itemId);
        requireAllowed(item.ownerId == userId);
        return item;
    }

    private static BorrowRequest requirePending(RequestDao requests, long requestId)
            throws RepositoryException {
        BorrowRequest request = requests.find(requestId);
        if (request == null || request.status != BorrowRequest.Status.PENDING) {
            throw new RepositoryException(R.string.error_request_closed);
        }
        return request;
    }

    /** Only accepting a request may mark an item borrowed. */
    private static void requireNotBorrowedState(Item item) throws RepositoryException {
        requireAllowed(item.availability != Item.Availability.BORROWED);
    }

    private static void requireAllowed(boolean allowed) throws RepositoryException {
        if (!allowed) {
            throw new RepositoryException(R.string.error_not_allowed);
        }
    }

    private SQLiteDatabase db() {
        return helper.getWritableDatabase();
    }

    private interface Change {
        void apply(SQLiteDatabase db) throws RepositoryException;
    }

    private void inTransaction(Change change) throws RepositoryException {
        SQLiteDatabase db = db();
        db.beginTransaction();
        try {
            change.apply(db);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
}
