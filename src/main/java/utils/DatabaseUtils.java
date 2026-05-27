package utils;

import java.sql.*;
import java.time.LocalDateTime;

public class DatabaseUtils {

    private static final String DB_URL = "jdbc:sqlite:test_automation.db";

    public static void initializeDatabase() {
        String sql = """
            CREATE TABLE IF NOT EXISTS test_results (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                test_name TEXT UNIQUE,
                status TEXT,
                execution_time DATETIME
                );
            """;

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Database creation failed: " + e.getMessage());
        }
    }

    public static void saveOrUpdateTestResult(String testName, String status) {
        String timestamp = LocalDateTime.now().toString();

        String upsertSql = """
                INSERT INTO test_results (test_name, status, execution_time)
                VALUES (?, ?, ?)
                ON CONFLICT(test_name) DO UPDATE SET
                status = excluded.status,
                execution_time = excluded.execution_time;
                """;

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(upsertSql)) {

            pstmt.setString(1, testName);
            pstmt.setString(2, status);
            pstmt.setString(3, timestamp);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Saving the test case result failed: " + e.getMessage());
        }
    }
}