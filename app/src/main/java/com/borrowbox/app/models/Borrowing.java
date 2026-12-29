package com.borrowbox.app.models;

import java.time.LocalDate;

/** An accepted request: the item has changed hands and is due back on a date. */
public class Borrowing {

    /** Stored by name in Borrowings.return_status. Overdue is worked out from the date. */
    public enum ReturnStatus { BORROWED, RETURNED }

    public long id;
    public long requestId;
    public long itemId;
    public long borrowerId;
    public LocalDate borrowDate;
    public LocalDate returnDate;
    public ReturnStatus returnStatus;

    // Joined from Items and Users
    public long ownerId;
    public String itemName;
    public String itemCategory;
    public String itemImage;
    public String borrowerName;
    public String borrowerPhone;
    public String ownerName;
    public String ownerPhone;

    public boolean isActive() {
        return returnStatus == ReturnStatus.BORROWED;
    }
}
