package com.borrowbox.app.models;

/** A community member. The password hash never leaves the database package. */
public class User {
    public long id;
    public String fullName;
    public String email;
    public String phone;
    /** Absolute path of a photo in app storage, or null. */
    public String profileImage;
}
