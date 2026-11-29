package com.sara7a;

import model.Message;
import model.User;
import org.junit.jupiter.api.Test;
import storage.DatabaseManager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDateTime;

/** Manual integration check for SQLite connection and persistence. */
public class DbConnectionTest {

    @Test
    void schemaAndPersistenceWorkWithCurrentSchema() throws Exception {
        main(new String[0]);
    }

    public static void main(String[] args) throws Exception {
        Path tempDatabase = Files.createTempFile("sara7a-persistence-", ".db");
        String url = "jdbc:sqlite:" + tempDatabase.toAbsolutePath();

        try {
            DatabaseManager manager = new DatabaseManager(url);
            manager.loadDataAtStartup(); // Also verifies schema initialization on an empty database.
            insertSampleData(manager);

            manager.loadDataAtStartup();
            verifyLoadedData(manager);
            manager.saveDataAtShutdown();

            DatabaseManager reloadedManager = new DatabaseManager(url);
            reloadedManager.loadDataAtStartup();
            verifyLoadedData(reloadedManager);

            System.out.println("[OK] SQLite connection, schema initialization, load, save, and reload passed.");
        } finally {
            Files.deleteIfExists(tempDatabase);
        }
    }

    private static void insertSampleData(DatabaseManager manager) throws Exception {
        try (Connection conn = manager.connect()) {
            conn.setAutoCommit(false);
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("INSERT INTO users(user_id, username, password) VALUES " +
                        "(1, 'alice', 'test-a'), (2, 'bob', 'test-b')");
                stmt.executeUpdate("INSERT INTO contacts(user_id, contact_id) VALUES (1, 2)");
                stmt.executeUpdate("INSERT INTO messages(message_id, sender_id, receiver_id, content, is_read, sent_at) " +
                        "VALUES (10, 1, 2, 'Hello Bob', 0, '2026-11-25T12:00:00')");
                stmt.executeUpdate("INSERT INTO favorites(user_id, message_id) VALUES (2, 10)");
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private static void verifyLoadedData(DatabaseManager manager) {
        User alice = manager.getUsers().get(1);
        User bob = manager.getUsers().get(2);
        require(manager.getUsers().size() == 2, "Expected two users");
        require(alice != null && bob != null, "Expected Alice and Bob to be loaded");
        require(alice.getContactIds().contains(2), "Expected Alice's contact to be preserved");
        require(alice.getSentMessages().size() == 1, "Expected Alice's sent message to be loaded");
        Message message = alice.getSentMessages().peekFirst();
        require(message != null && message.getMessageId() == 10, "Expected message ID 10");
        require(bob.getReceivedMessages().size() == 1, "Expected Bob's received message to be loaded");
        require(bob.getFavoriteMessageIds().contains(10), "Expected Bob's favorite to be preserved");
        require(LocalDateTime.of(2026, 11, 25, 12, 0).equals(message.getSentAt()),
                "Expected the message timestamp to be preserved");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
