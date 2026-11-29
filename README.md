# Sara7a

Sara7a is a purple-themed JavaFX desktop application for anonymous messaging. Messages identify the sender by user ID. The app uses SQLite for persistent storage and loads the saved data at startup, keeps operations in memory while running, then saves the data when it closes.

## Features

- Register and sign in with a username and password. Passwords are stored as salted hashes.
- Send messages to another registered user without first saving them as a contact.
- View all received messages, including messages from users who are not contacts. Received message views show the sender's ID.
- View sent messages, newest first, and undo the latest sent message.
- Add a user to contacts only after receiving a message from that user.
- Search and sort saved contacts. Contacts are sorted by the number of messages between the two users.
- Remove a contact while keeping the conversation history.
- View all messages in a conversation or filter it to messages received from that user.
- Add and remove favorite messages, list favorites, and remove the oldest favorite.

## Technology

- Java 25
- JavaFX 25
- Maven
- SQLite with SQLite JDBC
- JUnit 5
- Lombok

JavaFX and the database driver are declared in Maven, so a separate JavaFX SDK setup is not required when running through Maven.

## Project layout

```text
Sara7a/
├── pom.xml
├── sql/
│   └── schema_sqlite.sql
└── src/
    ├── main/java/
    │   ├── app/       # JavaFX login, registration, branding, and main app UI
    │   ├── model/     # User and Message models
    │   ├── service/   # Authentication, messaging, contact, and favorite logic
    │   └── storage/   # SQLite loading and saving
    └── test/java/
        └── com/sara7a/ # Unit, integration, and database persistence tests
```

The application entry point is `app.Sara7aApplication`. `storage.DatabaseManager` creates the schema from the bundled SQL resource when needed and stores application data in `sara7a.db` in the application's working directory. The local database file is ignored by Git.

## Requirements

- JDK 25
- Maven 3.9 or later

## Build, test, and run

Run these commands from the project root:

```bash
# Compile the project
mvn compile

# Run unit, integration, and persistence tests
mvn test

# Launch the JavaFX desktop application
mvn javafx:run
```

The database and its tables are initialized automatically on the first run. No SQLite CLI setup is needed.

## Notes

- The GUI is a JavaFX desktop app, not a website.
- Data changes are saved when the application shuts down normally. The app reads the database at startup and uses in-memory data during the session.
- Tests use isolated temporary or in-memory databases; they do not need the user's local `sara7a.db`.
