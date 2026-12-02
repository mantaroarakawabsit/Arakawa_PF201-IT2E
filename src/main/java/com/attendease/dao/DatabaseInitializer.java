package com.attendease.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public void initialize() {
        String createUsersSql = """
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL UNIQUE,
                    password TEXT NOT NULL,
                    roles TEXT NOT NULL,
                    full_name TEXT NOT NULL,
                    status TEXT NOT NULL DEFAULT 'PENDING'
                );
                """;

        String createStudentsSql = """
                CREATE TABLE IF NOT EXISTS students (
                    student_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    full_name TEXT NOT NULL,
                    section TEXT NOT NULL,
                    contact_no TEXT,
                    email TEXT,
                    status TEXT NOT NULL DEFAULT 'ACTIVE'
                );
                """;

        String createAttendanceSql = """
                CREATE TABLE IF NOT EXISTS attendance (
                    attendance_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    student_id INTEGER NOT NULL,
                    user_id INTEGER NOT NULL,
                    class_date TEXT NOT NULL,
                    status TEXT NOT NULL,
                    remarks TEXT,
                    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT
                );
                """;

        String createActivityLogsSql = """
                CREATE TABLE IF NOT EXISTS activity_logs (
                    log_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    action TEXT NOT NULL,
                    table_affected TEXT NOT NULL,
                    record_id INTEGER,
                    log_datetime TEXT NOT NULL,
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                );
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute(createUsersSql);
            stmt.execute(createStudentsSql);
            stmt.execute(createAttendanceSql);
            stmt.execute(createActivityLogsSql);
            seedDefaultAdmin(conn);
            System.out.println("[DB] Database initialized (students.db, PRAGMA foreign_keys = ON).");
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize database", e);
        }
    }

    private void seedDefaultAdmin(Connection conn) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM users WHERE roles = ?";
        try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
            checkPs.setString(1, "ADMIN");
            try (ResultSet rs = checkPs.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    String insertSql = "INSERT INTO users (username, password, roles, full_name, status) VALUES (?, ?, ?, ?, ?)";
                    try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                        insertPs.setString(1, "admin");
                        insertPs.setString(2, "admin123");
                        insertPs.setString(3, "ADMIN");
                        insertPs.setString(4, "System Administrator");
                        insertPs.setString(5, "APPROVED");
                        insertPs.executeUpdate();
                    }
                }
            }
        }
    }
}
