package com.borrowbox.app.database;

/** Table and column names, in one place so queries cannot drift from the schema. */
final class DatabaseContract {

    static final String DATABASE_NAME = "BorrowBoxDB";
    static final int DATABASE_VERSION = 1;

    private DatabaseContract() {
    }

    static final class Users {
        static final String TABLE = "Users";
        static final String ID = "id";
        static final String FULL_NAME = "full_name";
        static final String EMAIL = "email";
        static final String PHONE = "phone";
        static final String PASSWORD = "password";
        static final String PROFILE_IMAGE = "profile_image";

        private Users() {
        }
    }

    static final class Items {
        static final String TABLE = "Items";
        static final String ID = "id";
        static final String OWNER_ID = "owner_id";
        static final String ITEM_NAME = "item_name";
        static final String CATEGORY = "category";
        static final String DESCRIPTION = "description";
        static final String IMAGE_PATH = "image_path";
        static final String AVAILABILITY = "availability";
        static final String PREFERRED_DAYS = "preferred_days";
        static final String CREATED_AT = "created_at";

        private Items() {
        }
    }

    static final class Requests {
        static final String TABLE = "BorrowRequests";
        static final String ID = "id";
        static final String ITEM_ID = "item_id";
        static final String BORROWER_ID = "borrower_id";
        static final String OWNER_ID = "owner_id";
        static final String REQUEST_DATE = "request_date";
        static final String RETURN_DATE = "return_date";
        static final String STATUS = "status";

        private Requests() {
        }
    }

    static final class Borrowings {
        static final String TABLE = "Borrowings";
        static final String ID = "id";
        static final String REQUEST_ID = "request_id";
        static final String ITEM_ID = "item_id";
        static final String BORROWER_ID = "borrower_id";
        static final String BORROW_DATE = "borrow_date";
        static final String RETURN_DATE = "return_date";
        static final String RETURN_STATUS = "return_status";

        private Borrowings() {
        }
    }
}
