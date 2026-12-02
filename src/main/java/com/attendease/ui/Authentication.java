package com.attendease.ui;

import com.attendease.dao.ActivityLogDao;
import com.attendease.dao.AttendanceDao;
import com.attendease.dao.UserDao;
import com.attendease.model.User;
import java.util.List;
import java.util.Scanner;

public class Authentication {
    private static final List<String> ALLOWED_ROLES = List.of(
            "ADMIN", "TEACHER", "STUDENT"
    );

    private final UserDao userDao;
    private final ActivityLogDao activityLogDao;
    private final AttendanceDao attendanceDao;
    private final Scanner scanner;

    public Authentication(UserDao userDao, ActivityLogDao activityLogDao, AttendanceDao attendanceDao, Scanner scanner) {
        this.userDao = userDao;
        this.activityLogDao = activityLogDao;
        this.attendanceDao = attendanceDao;
        this.scanner = scanner;
    }

    public void start() {
        while (true) {
            System.out.println("\n=== AttendEase: Student Attendance Monitoring System ===");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> handleLogin();
                case "2" -> handleRegister();
                case "3" -> {
                    System.out.println("Exiting application.");
                    return;
                }
                default -> System.out.println("Invalid option. Please choose 1, 2, or 3.");
            }
        }
    }

    private void handleLogin() {
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        if (username.isEmpty() || password.isEmpty()) {
            System.out.println("Username and password cannot be empty.");
            return;
        }

        User user = userDao.authenticate(username, password);
        if (user == null) {
            System.out.println("Invalid username or password.");
            return;
        }

        if (!"APPROVED".equalsIgnoreCase(user.getStatus())) {
            System.out.println("Account status is '" + user.getStatus() + "'. Administrator approval is required.");
            return;
        }

        activityLogDao.logAction(user.getId(), "USER_LOGIN", "User " + user.getUsername() + " logged into the system");
        routeByRole(user);
    }

    private void handleRegister() {
        System.out.print("Full Name: ");
        String fullName = scanner.nextLine().trim();
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            System.out.println("All fields are required.");
            return;
        }

        String role = selectRole();
        if (role == null) {
            System.out.println("Registration cancelled.");
            return;
        }

        int newUserId = userDao.registerUser(username, password, fullName, role);
        if (newUserId > 0) {
            activityLogDao.logAction(newUserId, "USER_REGISTERED", "New " + role + " account registered: " + username);
            System.out.println("Registration successful! Account created with status: PENDING");
        } else {
            System.out.println("Registration failed. Username may already exist.");
        }
    }

    private String selectRole() {
        System.out.println("\nSelect Role:");
        for (int i = 0; i < ALLOWED_ROLES.size(); i++) {
            System.out.println((i + 1) + ". " + ALLOWED_ROLES.get(i));
        }
        System.out.println((ALLOWED_ROLES.size() + 1) + ". Cancel");
        System.out.print("Choose role: ");

        try {
            int selection = Integer.parseInt(scanner.nextLine().trim());
            if (selection >= 1 && selection <= ALLOWED_ROLES.size()) {
                return ALLOWED_ROLES.get(selection - 1);
            }
            if (selection == ALLOWED_ROLES.size() + 1) {
                return null;
            }
        } catch (NumberFormatException ignored) {
        }

        System.out.println("Invalid role selection.");
        return null;
    }

    private void routeByRole(User user) {
        String role = user.getRoles() == null ? "" : user.getRoles().trim().toUpperCase();
        switch (role) {
            case "ADMIN" -> new AdminMenu(userDao, activityLogDao, scanner, user).show();
            case "TEACHER" -> new TeacherMenu(userDao, attendanceDao, activityLogDao, scanner, user).show();
            case "STUDENT" -> new StudentMenu(userDao, activityLogDao, scanner, user).show();
            default -> System.out.println("Unrecognized role: " + role);
        }
    }
}
