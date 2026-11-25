# Sara7a

A collaborative desktop messaging application built with **Java**, **JavaFX**, and **SQLite**.

**Repository:** [github.com/Abdelrahman-Syam/Sara7a](https://github.com/Abdelrahman-Syam/Sara7a)

## Features

- **User Authentication:** Secure account registration and login system.
- **Messaging:** Send and receive messages between registered users.
- **Unread Message Tracking:** Keep track of new and unread messages at a glance.
- **Contacts & Favorites:** Manage your contact list and mark frequent contacts as favorites.
- **Search & Filtering:** Quickly locate specific conversations or messages using keyword-based search and filtering.

## Tech Stack

- **Language:** Java 25
- **Build:** Maven ([`pom.xml`](pom.xml))
- **UI Framework:** JavaFX
- **Database:** SQLite ([`org.xerial:sqlite-jdbc`](https://github.com/xerial/sqlite-jdbc) via Maven)
- **IDE:** IntelliJ IDEA

## Project Structure

```text
Sara7a/
├── pom.xml
├── sql/
│   └── schema_sqlite.sql      # Relational database schema
├── src/
│   ├── main/java/
│   │   ├── model/             # Domain models (User, Message)
│   │   └── storage/           # SQLite access (DatabaseManager)
│   └── test/java/
│       └── com/sara7a/         # Tests (e.g. DbConnectionTest)
└── README.md
```

Key files:

| Path | Description |
|------|-------------|
| [`pom.xml`](pom.xml) | Maven build and dependencies (SQLite JDBC, Lombok) |
| [`sql/schema_sqlite.sql`](sql/schema_sqlite.sql) | Table definitions for users, contacts, messages, and favorites |
| [`src/main/java/storage/DatabaseManager.java`](src/main/java/storage/DatabaseManager.java) | SQLite connection (`sara7a.db`) |
| [`src/main/java/model/User.java`](src/main/java/model/User.java) | User model |
| [`src/main/java/model/Message.java`](src/main/java/model/Message.java) | Message model |

## Getting Started

### Prerequisites

- **JDK 25** (matches `maven.compiler.source` / `target` in [`pom.xml`](pom.xml))
- **Maven 3.9+**
- **JavaFX SDK** configured in IntelliJ (or added as a Maven dependency)
- **SQLite CLI** (optional, only if you initialize the database by hand)

### Setup & Installation

1. **Clone the repository**

   ```bash
   git clone https://github.com/Abdelrahman-Syam/Sara7a.git
   cd Sara7a
   ```

2. **Initialize the local SQLite database** (optional)

   The app uses a local file named `sara7a.db` in the project root ([`DatabaseManager`](src/main/java/storage/DatabaseManager.java)). Create tables from the schema:

   ```bash
   sqlite3 sara7a.db < sql/schema_sqlite.sql
   ```

   Local `.db` files should not be committed. If you change the schema, update [`sql/schema_sqlite.sql`](sql/schema_sqlite.sql) and share that file instead.

3. **Build with Maven**

   ```bash
   mvn compile
   ```

4. **Open in IntelliJ IDEA**

   - Open the `Sara7a` folder (or import as a Maven project).
   - Set the Project SDK to **JDK 25**.
   - Add the JavaFX SDK libraries and VM options (`--module-path` / `--add-modules`) for your local JavaFX install.
   - Run the main application class (or tests under `src/test/java`).

## Team Collaboration Guidelines

- Do **not** commit local `.db`, `.sqlite`, or `.sqlite3` database files.
- If you modify the database structure, update [`sql/schema_sqlite.sql`](sql/schema_sqlite.sql) and commit those changes so teammates can stay in sync.
- Create feature branches for new tasks and open Pull Requests before merging into `main`.
