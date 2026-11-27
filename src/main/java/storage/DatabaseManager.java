package storage;

import lombok.Getter;
import model.Message;
import model.User;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Getter
public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:sara7a.db";
    private static final String SCHEMA_RESOURCE = "/schema_sqlite.sql";

    private final String dbUrl;

    private Map<Integer, User> users = new LinkedHashMap<>();

    public DatabaseManager() {
        this(DB_URL);
    }

    /** Allows tests to use an isolated database file. */
    public DatabaseManager(String dbUrl) {
        this.dbUrl = dbUrl;
    }

    public Connection connect() throws SQLException {
        Connection conn = DriverManager.getConnection(dbUrl);
        try (Statement stm = conn.createStatement()) {
            stm.execute("PRAGMA FOREIGN_KEYS = ON");
        }
        try {
            initializeSchema(conn);
        } catch (SQLException | IOException e) {
            try {
                conn.close();
            } catch (SQLException closeError) {
                e.addSuppressed(closeError);
            }
            throw new SQLException("Failed to initialize database schema", e);
        }
        return conn;
    }

    public void loadDataAtStartup() {
        try (Connection conn = connect()) {
            initializeSchema(conn);
            users.clear();
            loadUsers(conn);
            loadContacts(conn);
            loadMessages(conn);
            loadFavorites(conn);
            System.out.printf("Successfully Loaded %d user(s) from SQLite.%n", users.size());
        } catch (SQLException | IOException e) {
            throw new IllegalStateException("Failed to load application data", e);
        }
    }

    public void saveDataAtShutdown() {
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try{
                saveUsers(conn);
                saveContacts(conn);
                saveMessages(conn);
                saveFavorites(conn);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save application data",e);
        }
    }

    private void initializeSchema(Connection conn) throws IOException, SQLException {
        String schema;
        try (var input = DatabaseManager.class.getResourceAsStream(SCHEMA_RESOURCE)) {
            if (input == null) {
                throw new IOException("Database schema resource not found: " + SCHEMA_RESOURCE);
            }
            schema = new String(input.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
        try (Statement stm = conn.createStatement()) {
            for (String sql : schema.split(";")) {
                String command = sql.strip();
                if (!command.isEmpty() && !command.startsWith("--")) {
                    stm.execute(command);
                }
            }
        }
    }

    private void loadUsers(Connection conn) throws SQLException {
        try (Statement stm = conn.createStatement();
            ResultSet rs = stm.executeQuery("SELECT user_id , username, password FROM users ORDER BY user_id")) {
            while(rs.next()) {
                User user = new User(rs.getInt("user_id"), rs.getString("username"), rs.getString("password"));
                users.put(user.getUserId(), user);
            }
        }
    }

    private void loadContacts(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT owner_id, contact_id FROM contacts ORDER BY owner_id, contact_id")) {
            while (rs.next()) {
                User owner = users.get(rs.getInt("owner_id"));
                if (owner != null) owner.getContactIds().add(rs.getInt("contact_id"));
            }
        }
    }

    private void loadMessages(Connection conn) throws SQLException {
        String sql = "SELECT * FROM messages ORDER BY message_id";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int senderId = rs.getInt("sender_id");
                int receiverId = rs.getInt("receiver_id");
                User sender = users.get(senderId);
                User receiver = users.get(receiverId);
                if (sender == null || receiver == null) continue;

                String sentAt = rs.getString("sent_at");
                LocalDateTime timestamp = sentAt == null ? LocalDateTime.now() : parseTimestamp(sentAt);
                Message message = new Message(rs.getInt("message_id"), senderId, receiverId,
                        rs.getString("content"), rs.getInt("is_read") != 0, timestamp);
                sender.getSentMessages().addLast(message);
                receiver.getReceivedMessages().add(message);
            }
        }
    }

    private LocalDateTime parseTimestamp(String value) {
        try {
            return LocalDateTime.parse(value.replace(' ', 'T'));
        } catch (RuntimeException ignored) {
            return LocalDateTime.now();
        }
    }

    private void loadFavorites(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT user_id, message_id FROM favorites ORDER BY fav_id")) {
            while (rs.next()) {
                User user = users.get(rs.getInt("user_id"));
                if (user != null) user.getFavoriteMessageIds().add(rs.getInt("message_id"));
            }
        }
    }

    private void saveUsers(Connection conn) throws SQLException {
        String sql = "INSERT INTO users(user_id, username, password) VALUES(?,?,?) " + "ON CONFLICT(user_id) DO UPDATE SET "
                + "username = excluded.username, password = excluded.password";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (User user : users.values()) {
                ps.setInt(1, user.getUserId());
                ps.setString(2, user.getUsername());
                ps.setString(3, user.getPassword());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void saveMessages(Connection conn) throws SQLException {
        String sql = "INSERT INTO messages(message_id, sender_id, receiver_id, content, is_read, sent_at) " +
                "VALUES(?, ?, ?, ?, ?, ?) ON CONFLICT(message_id) DO UPDATE SET " +
                "content=excluded.content, is_read=excluded.is_read, sent_at=excluded.sent_at";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (User user : users.values()) {
                for (Message message : user.getSentMessages()) {
                    ps.setInt(1, message.getMessageId());
                    ps.setInt(2, message.getSenderId());
                    ps.setInt(3, message.getReceiverId());
                    ps.setString(4, message.getContent());
                    ps.setInt(5, message.isRead() ? 1 : 0);
                    ps.setString(6, message.getSentAt().toString());
                    ps.addBatch();
                }
            }
            ps.executeBatch();
        }
    }

    private void saveContacts(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM contacts");
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO contacts(owner_id, contact_id) VALUES(?, ?)")) {
            for (User user : users.values()) {
                for (Integer contactId : user.getContactIds()) {
                    ps.setInt(1, user.getUserId());
                    ps.setInt(2, contactId);
                    ps.addBatch();
                }
            }
            ps.executeBatch();
        }
    }

    private void saveFavorites(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM favorites");
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO favorites(user_id, message_id) VALUES(?, ?)")) {
            for (User user : users.values()) {
                for (Integer messageId : user.getFavoriteMessageIds()) {
                    ps.setInt(1, user.getUserId());
                    ps.setInt(2, messageId);
                    ps.addBatch();
                }
            }
            ps.executeBatch();
        }
    }
}
