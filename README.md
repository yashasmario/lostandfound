# Campus Lost & Found System

A console-based Java application for reporting, tracking, and matching lost and found items.

## Features

- **Persistent Storage & Auto-Save**: Stores `User` and `Item` records in `Database` (`lostfound.dat`) using Java object serialization. Loads existing data on startup, saves on exit, and runs a background daemon thread that persists synchronized changes every 5 seconds.
- **User Accounts**: Supports registration (username, password, contact details) and login authentication.
- **Automatic Match Recommendations**: When a `LOST` or `FOUND` item is reported, `Main.showMatches` scans existing records of the opposite status using `Item.isSimilarTo`, which matches names by case-insensitive containment or shared words of 3+ characters (tokenized with `\\s+`).
- **Search & Regex Lookup**:
  - `Item.matches` performs case-insensitive keyword matching across item name, description, and location.
  - `Main.lookup` uses the `\\d+` regex to resolve queries either by numeric item ID or by partial name match (`Item.nameContains`).
- **Status Tracking**: Supports viewing full item details (including reporter contact and `LocalDateTime` timestamp) and updating item status between `LOST`, `FOUND`, and `CLAIMED`.
- **Custom Exception Handling**: Validates user input, credentials, and item lookups via `InvalidInputException`, `AuthenticationException`, and `ItemNotFoundException`.

## Project Structure

```text
src/lostfound/
├── app/
│   ├── Main.java        # Entry point, CLI menu, auto-save thread, matching, and persistence
│   └── Ui.java          # ANSI terminal formatting helpers
├── model/
│   ├── Database.java    # Serializable container for users and items
│   ├── Item.java        # Item model implementing Reportable (matches, isSimilarTo)
│   ├── ItemStatus.java  # LOST, FOUND, CLAIMED enum
│   ├── Reportable.java  # Summary and detail formatting interface
│   └── User.java        # User credentials and contact info
└── exception/
    ├── AuthenticationException.java
    ├── InvalidInputException.java
    └── ItemNotFoundException.java
```

## Build & Run

Compile all sources into `out/`:

```sh
javac -d out src/lostfound/exception/*.java src/lostfound/model/*.java src/lostfound/app/*.java
```

Run the application:

```sh
java -cp out lostfound.app.Main
```

Data is saved to `lostfound.dat` in the working directory from which `java` is invoked.
