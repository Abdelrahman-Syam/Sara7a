package storage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:sara7a.db";

    public Connection connect() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public void loadDataAtStartup() {
        try (Connection conn = connect()) {
            System.out.println("Connected to SQLite database. Loading data...");
            // TODO: Query users, contacts, messages, and favorites into your Java collections
        } catch (SQLException e) {
            System.err.println("Failed to load database on startup: " + e.getMessage());
        }
    }

    public void saveDataAtShutdown() {
        try (Connection conn = connect()) {
            System.out.println("Saving data back to SQLite database...");
            // TODO: Sync updated users, contacts, messages, and favorites back to SQLite
        } catch (SQLException e) {
            System.err.println("Failed to save database on exit: " + e.getMessage());
        }
    }
}