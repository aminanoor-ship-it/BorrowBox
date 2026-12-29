package com.borrowbox.app.models;

import java.time.LocalDate;

/** One member asking another to lend an item until a given date. */
public class BorrowRequest {

    /** Stored by name in BorrowRequests.status. */
    public enum Status { PENDING, ACCEPTED, REJECTED, CANCELLED }

    public long id;
    public long itemId;
    public long borrowerId;
    public long ownerId;
    public LocalDate requestDate;
    public LocalDate returnDate;
    public Status status;

    // Joined from Items and Users
    public String itemName;
    public String itemCategory;
    public String itemImage;
    public String borrowerName;
    public String ownerName;
}
