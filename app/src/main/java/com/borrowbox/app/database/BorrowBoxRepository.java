package com.borrowbox.app.database;

import com.borrowbox.app.models.BorrowRequest;
import com.borrowbox.app.models.Borrowing;
import com.borrowbox.app.models.Item;
import com.borrowbox.app.models.User;

import java.time.LocalDate;
import java.util.List;

/**
 * Everything the screens can ask of the app's data. Activities depend on this interface only.
 *
 * <p>Today the only implementation is {@link LocalRepository}, which keeps all accounts on one
 * phone. To add online sync later, write another implementation that talks to a server and return
 * it from {@link RepositoryProvider}. Every method may block, so call it through
 * {@link com.borrowbox.app.utils.Async}; that way a network call can take a query's place without
 * changing any screen.
 *
 * <p>Methods that change data take the acting user's id and check that they are allowed.
 */
public interface BorrowBoxRepository {

    // Accounts

    User register(String fullName, String email, String phone, String password)
            throws RepositoryException;

    /** @param identifier the email address or the full name */
    User login(String identifier, String password) throws RepositoryException;

    /** @return null when the account does not exist */
    User getUser(long userId);

    void updateProfile(User user) throws RepositoryException;

    // Items

    Item getItem(long itemId) throws RepositoryException;

    /** Newest items from other members, whatever their availability. */
    List<Item> getRecentItems(long viewerId, int limit);

    /**
     * Items from other members.
     *
     * @param query         text to find in the name, description or owner name; may be empty
     * @param category      category key, or null for all
     * @param availableOnly leave out borrowed and paused items
     */
    List<Item> searchItems(long viewerId, String query, String category, boolean availableOnly);

    List<Item> getItemsOwnedBy(long ownerId);

    long addItem(Item item) throws RepositoryException;

    void updateItem(long actingUserId, Item item) throws RepositoryException;

    void deleteItem(long actingUserId, long itemId) throws RepositoryException;

    // Requests

    long requestItem(long borrowerId, long itemId, LocalDate returnDate) throws RepositoryException;

    boolean hasPendingRequest(long borrowerId, long itemId);

    List<BorrowRequest> getIncomingRequests(long ownerId);

    List<BorrowRequest> getOutgoingRequests(long borrowerId);

    int countPendingIncoming(long ownerId);

    /** Starts the borrowing, marks the item borrowed and turns down other pending requests. */
    void acceptRequest(long actingUserId, long requestId) throws RepositoryException;

    void rejectRequest(long actingUserId, long requestId) throws RepositoryException;

    void cancelRequest(long actingUserId, long requestId) throws RepositoryException;

    // Borrowings

    List<Borrowing> getBorrowedBy(long borrowerId);

    List<Borrowing> getLentBy(long ownerId);

    /** Either side can record the return. The item becomes available again. */
    void markReturned(long actingUserId, long borrowingId) throws RepositoryException;
}
