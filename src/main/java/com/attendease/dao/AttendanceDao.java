package com.attendease.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDao {

    public int registerStudent(String fullName, String section, String contactNo, String email) {
        String sql = "INSERT INTO students (full_name, section, contact_no, email, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, fullName);
            ps.setString(2, section);
            ps.setString(3, contactNo);
            ps.setString(4, email);
            ps.setString(5, "ACTIVE");
            if (ps.executeUpdate() > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[DAO] Failed to register student: " + e.getMessage());
        }
        return -1;
    }

    public List<String> getActiveStudents() {
        String sql = "SELECT student_id, full_name, section FROM students WHERE status = ? ORDER BY student_id ASC";
        List<String> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "ACTIVE");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add("ID: " + rs.getInt("student_id") + " | " +
                            rs.getString("full_name") + " (" + rs.getString("section") + ")");
                }
            }
        } catch (SQLException e) {
            System.err.println("[DAO] Failed to list students: " + e.getMessage());
        }
        return rows;
    }

    public int recordAttendance(int studentId, int teacherUserId, String classDate, String status, String remarks) {
        String sql = "INSERT INTO attendance (student_id, user_id, class_date, status, remarks) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, studentId);
            ps.setInt(2, teacherUserId);
            ps.setString(3, classDate);
            ps.setString(4, status.toUpperCase());
            ps.setString(5, remarks);
            if (ps.executeUpdate() > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[DAO] Failed to record attendance: " + e.getMessage());
        }
        return -1;
    }
}
