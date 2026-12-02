package com.attendease.ui;

import com.attendease.dao.ActivityLogDao;
import com.attendease.dao.AttendanceDao;
import com.attendease.dao.UserDao;
import com.attendease.model.User;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class TeacherMenu {
    private static final List<String> ATTENDANCE_STATUSES = List.of("PRESENT", "ABSENT", "LATE", "EXCUSED");

    private final UserDao userDao;
    private final AttendanceDao attendanceDao;
    private final ActivityLogDao activityLogDao;
    private final Scanner scanner;
    private final User currentUser;

    public TeacherMenu(UserDao userDao, AttendanceDao attendanceDao, ActivityLogDao activityLogDao, Scanner scanner, User currentUser) {
        this.userDao = userDao;
        this.attendanceDao = attendanceDao;
        this.activityLogDao = activityLogDao;
        this.scanner = scanner;
        this.currentUser = currentUser;
    }

    public void show() {
        while (true) {
            System.out.println("\n=== Teacher Menu (" + currentUser.getFullName() + ") ===");
            System.out.println("1. Register New Student Record");
            System.out.println("2. Record Class Attendance");
            System.out.println("3. View Account Profile");
            System.out.println("4. Logout");
            System.out.print("Select option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> handleRegisterStudent();
                case "2" -> handleRecordAttendance();
                case "3" -> System.out.println(currentUser);
                case "4" -> {
                    activityLogDao.logAction(currentUser.getId(), "USER_LOGOUT", "Teacher " + currentUser.getUsername() + " logged out");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void handleRegisterStudent() {
        System.out.print("Student Full Name: ");
        String fullName = scanner.nextLine().trim();
        System.out.print("Section: ");
        String section = scanner.nextLine().trim();
        System.out.print("Contact No.: ");
        String contactNo = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        if (fullName.isEmpty() || section.isEmpty()) {
            System.out.println("Student name and section are required.");
            return;
        }

        int studentId = attendanceDao.registerStudent(fullName, section, contactNo, email);
        if (studentId > 0) {
            activityLogDao.logAction(
                    currentUser.getId(),
                    "STUDENT_CREATED",
                    "Teacher " + currentUser.getId() + " registered student ID " + studentId + " (" + fullName + ")"
            );
            System.out.println("Student registered successfully (Student ID: " + studentId + ").");
        } else {
            System.out.println("Failed to register student.");
        }
    }

    private void handleRecordAttendance() {
        List<String> students = attendanceDao.getActiveStudents();
        if (students.isEmpty()) {
            System.out.println("No active students found. Please register a student first.");
            return;
        }

        System.out.println("\n--- Active Students ---");
        students.forEach(System.out::println);

        System.out.print("Enter Student ID: ");
        int studentId;
        try {
            studentId = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid Student ID.");
            return;
        }

        System.out.print("Status (PRESENT, ABSENT, LATE, EXCUSED): ");
        String status = scanner.nextLine().trim().toUpperCase();
        if (!ATTENDANCE_STATUSES.contains(status)) {
            System.out.println("Invalid attendance status.");
            return;
        }

        System.out.print("Remarks (optional): ");
        String remarks = scanner.nextLine().trim();
        String classDate = LocalDate.now().toString();

        int attendanceId = attendanceDao.recordAttendance(studentId, currentUser.getId(), classDate, status, remarks);
        if (attendanceId > 0) {
            activityLogDao.logAction(
                    currentUser.getId(),
                    "ATTENDANCE_RECORDED",
                    "Teacher " + currentUser.getId() + " marked Student " + studentId + " " + status + " (" + classDate + ")"
            );
            System.out.println("Attendance recorded successfully (Record ID: " + attendanceId + ").");
        } else {
            System.out.println("Failed to record attendance. Verify the Student ID exists.");
        }
    }
}
