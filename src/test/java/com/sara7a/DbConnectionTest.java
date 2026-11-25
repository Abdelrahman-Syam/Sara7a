package com.sara7a;

import storage.DatabaseManager;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DbConnectionTest {

    public static void main(String[] args) {
        DatabaseManager dbManager = new DatabaseManager();

        System.out.println("=== Sara7a SQLite Connection Test ===");

        try (Connection conn = dbManager.connect()) {
            System.out.println("[OK] Connected to SQLite database.");

            // 1. Verify PRAGMA foreign_keys is ON
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("PRAGMA foreign_keys;")) {
                if (rs.next()) {
                    int fkEnabled = rs.getInt(1);
                    System.out.println("[INFO] PRAGMA foreign_keys = " + fkEnabled
                            + (fkEnabled == 1 ? " (ON)" : " (OFF - check DatabaseManager.connect())"));
                }
            }

            // 2. List tables found in the database
            List<String> tables = getTableNames(conn);
            if (tables.isEmpty()) {
                System.out.println("[WARN] No tables found yet. Run your schema SQL script.");
            } else {
                System.out.println("[INFO] Tables found: " + tables);
                printRowCounts(conn, tables);
            }

        } catch (SQLException e) {
            System.err.println("[FAIL] Database error: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        // 3. Test startup load & shutdown save entry points
        dbManager.loadDataAtStartup();
        dbManager.saveDataAtShutdown();

        System.out.println("=== Test Complete ===");
    }

    private static List<String> getTableNames(Connection conn) throws SQLException {
        List<String> tables = new ArrayList<>();
        DatabaseMetaData metaData = conn.getMetaData();
        try (ResultSet rs = metaData.getTables(null, null, "%", new String[]{"TABLE"})) {
            while (rs.next()) {
                String tableName = rs.getString("TABLE_NAME");
                if (!tableName.startsWith("sqlite_")) {
                    tables.add(tableName);
                }
            }
        }
        return tables;
    }

    private static void printRowCounts(Connection conn, List<String> tables) {
        for (String table : tables) {
            String sql = "SELECT COUNT(*) FROM " + table;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                if (rs.next()) {
                    System.out.println("       - " + table + ": " + rs.getInt(1) + " row(s)");
                }
            } catch (SQLException e) {
                System.out.println("       - " + table + ": error reading count (" + e.getMessage() + ")");
            }
        }
    }
}