package com.borrowbox.app.models;

/** Something a member is willing to lend. */
public class Item {

    /** Stored by name in Items.availability. */
    public enum Availability {
        /** Can be requested. */
        AVAILABLE,
        /** Someone has it right now. Only accepting or returning changes this. */
        BORROWED,
        /** The owner has paused lending. */
        UNAVAILABLE
    }

    public long id;
    public long ownerId;
    public String name;
    /** One of the keys in {@link com.borrowbox.app.utils.Categories}. */
    public String category;
    public String description;
    /** Absolute path of a photo in app storage, or null for the category placeholder. */
    public String imagePath;
    public Availability availability = Availability.AVAILABLE;
    /** How many days the owner would like to lend the item for. */
    public int preferredDays = 7;
    /** ISO local date-time. */
    public String createdAt;

    // Joined from Users
    public String ownerName;
    public String ownerEmail;
    public String ownerPhone;
    public String ownerImage;
}
