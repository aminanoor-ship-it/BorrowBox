# BorrowBox

An Android app for borrowing and lending items within a community. Written in Java with XML layouts
and SQLite.

**This is a local prototype.** All accounts, items and requests live in one database on one phone.
To see both sides of a request, log out and log in as the other person on the same phone. People on
different phones cannot reach each other until a server is added.

## Run it

1. In Android Studio (Meerkat 2024.3.1 or newer), choose **File > Open** and pick this folder.
2. Wait for the Gradle sync to finish. It downloads what the project needs.
3. Pick an emulator or a phone with Android 8.0 or newer and press **Run**.

From a terminal: `./gradlew assembleDebug` builds the APK, and `./gradlew testDebugUnitTest` runs
the tests (Java 17 or newer).

### Demo accounts

| Name | Email | Password |
| --- | --- | --- |
| Sara Ahmed | sara@borrowbox.demo | demo1234 |
| Omar Khan | omar@borrowbox.demo | demo1234 |
| Lina Haddad | lina@borrowbox.demo | demo1234 |

You can log in with the email or the full name. To start over, clear the app's storage in Android
settings.

## Where each file goes

In Android Studio's **Android** view, Java files are under **app > java > com.borrowbox.app** and XML
files are under **app > res**. On disk they are in `app/src/main/java/com/borrowbox/app/` and
`app/src/main/res/`. To make a new class, right-click its package and choose **New > Java Class**; for
a layout, right-click `res/layout` and choose **New > Layout Resource File**.

This is the order to read the project in, or to rebuild it by hand:

| Step | Where | What |
| --- | --- | --- |
| 1 | `build.gradle`, `settings.gradle`, `app/build.gradle` | Gradle setup and libraries |
| 2 | `models/` | `User`, `Item`, `BorrowRequest`, `Borrowing` |
| 3 | `database/` | Tables, queries, borrowing rules and demo data |
| 4 | `utils/` | Session, validation, dates, photos, password hashing, background work |
| 5 | `res/values`, `res/drawable`, `res/font` | Colours, styles, text, icons and the Figtree font |
| 6 | `res/layout`, `res/menu` | One `activity_*.xml` per screen and one `item_*.xml` per list row |
| 7 | `adapters/` | One RecyclerView adapter per kind of row |
| 8 | `activities/` | One Activity per screen, plus the two base classes they share |
| 9 | `AndroidManifest.xml` | Every Activity is registered here |

### Screens

| Screen | Activity | Layout |
| --- | --- | --- |
| Splash | `SplashActivity` | `activity_splash.xml` |
| Login | `LoginActivity` | `activity_login.xml` |
| Registration | `RegisterActivity` | `activity_register.xml` |
| Home | `HomeActivity` | `activity_home.xml` |
| Browse items | `BrowseActivity` | `activity_browse.xml` |
| Item details | `ItemDetailsActivity` | `activity_item_details.xml` |
| Add or edit item | `AddEditItemActivity` | `activity_add_edit_item.xml` |
| My items | `MyItemsActivity` | `activity_my_items.xml` |
| Borrowing requests | `RequestsActivity` | `activity_requests.xml` |
| My borrowings | `MyBorrowingsActivity` | `activity_my_borrowings.xml` |
| Profile | `ProfileActivity` | `activity_profile.xml` |
| Edit profile | `EditProfileActivity` | `activity_edit_profile.xml` |

## Database

`BorrowBoxDB` has four tables, `Users`, `Items`, `BorrowRequests` and `Borrowings`, created in
`DatabaseHelper`. `Items.preferred_days` holds the preferred borrowing duration from the Add Item
form. `Users.password` holds a salted hash, never the password itself.

The rules are in `LocalRepository`, and each change runs in one transaction:

- Nobody can request their own item, an unavailable item, or the same item twice at once.
- Accepting a request starts a borrowing, marks the item borrowed and rejects other pending requests.
- The borrower or the owner can record a return. The item is then available again.
- A borrowed item cannot be deleted or marked available by editing it.

## Permissions

The app asks for none. The system photo picker hands over only the photo the user taps. Online sync
would need `android.permission.INTERNET`.

## Adding online sync later

Activities only know the `BorrowBoxRepository` interface, and every call already runs off the main
thread through `Async`. Write a second implementation that talks to a server and return it from
`RepositoryProvider`. The server must check the same rules itself, and handle login, because a phone
cannot be trusted to do either.

## Credits

Icons: Material Icons by Google (Apache License 2.0). Font: Figtree (SIL Open Font License 1.1).
