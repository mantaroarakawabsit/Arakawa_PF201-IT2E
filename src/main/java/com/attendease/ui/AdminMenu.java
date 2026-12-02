package com.attendease.ui;

import com.attendease.dao.UserDao;
import com.attendease.model.User;
import java.util.List;
import java.util.Scanner;

public class AdminMenu {
    private static final List<String> VALID_ROLES = List.of("STUDENT", "TEACHER", "ADMIN");
    private static final List<String> VALID_STATUSES = List.of("APPROVED", "PENDING");

    private final UserDao userDao;
    private final Scanner scanner;
    private final User currentAdmin;

    public AdminMenu(UserDao userDao, Scanner scanner, User currentAdmin) {
        this.userDao = userDao;
        this.scanner = scanner;
        this.currentAdmin = currentAdmin;
    }

    public void show() {
        while (true) {
            System.out.println("\n=== Administrator Menu (" + currentAdmin.getUsername() + ") ===");
            System.out.println("1. View All System Users");
            System.out.println("2. View Pending Registrations");
            System.out.println("3. Approve User Account");
            System.out.println("4. Update User Role and Status");
            System.out.println("5. Logout");

            int choice = readIntInput("Select an option: ");
            switch (choice) {
                case 1 -> viewAllUsers();
                case 2 -> viewPendingUsers();
                case 3 -> handleApproveUser();
                case 4 -> handleUpdateUser();
                case 5 -> {
                    System.out.println("Logging out of Administrator Menu...");
                    return;
                }
                default -> System.out.println("Invalid option. Please select 1-5.");
            }
        }
    }

    private void viewAllUsers() {
        List<User> users = userDao.getAllUsers();
        System.out.println("\n--- All System Users ---");
        printUserTable(users);
    }

    private void viewPendingUsers() {
        List<User> pendingUsers = userDao.getPendingUsers();
        System.out.println("\n--- Pending User Registrations ---");
        printUserTable(pendingUsers);
    }

    private void handleApproveUser() {
        List<User> pendingUsers = userDao.getPendingUsers();
        System.out.println("\n--- Pending User Registrations ---");
        printUserTable(pendingUsers);

        if (pendingUsers.isEmpty()) {
            return;
        }

        int targetId = readIntInput("Enter Target User ID to approve (or 0 to cancel): ");
        if (targetId == 0) {
            System.out.println("Approval action cancelled.");
            return;
        }

        boolean existsInPending = pendingUsers.stream()
                .anyMatch(u -> u.getId() == targetId);

        if (!existsInPending) {
            System.out.println("User ID " + targetId + " was not found in the PENDING registrations list.");
            return;
        }

        boolean approved = userDao.approveUser(targetId);
        if (approved) {
            System.out.println("Success! User ID " + targetId + " has been APPROVED.");
        } else {
            System.out.println("Failed to approve User ID " + targetId + ".");
        }
    }

    private void handleUpdateUser() {
        List<User> users = userDao.getAllUsers();
        System.out.println("\n--- All System Users ---");
        printUserTable(users);

        if (users.isEmpty()) {
            return;
        }

        int targetUserId = readIntInput("Enter Target User ID to update (or 0 to cancel): ");
        if (targetUserId == 0) {
            System.out.println("Update cancelled.");
            return;
        }

        if (targetUserId == currentAdmin.id()) {
            System.out.println("WARNING: Modifying the currently active admin account is restricted.");
            return;
        }

        User targetUser = users.stream()
                .filter(u -> u.getId() == targetUserId)
                .findFirst()
                .orElse(null);

        if (targetUser == null) {
            System.out.println("User ID " + targetUserId + " does not exist.");
            return;
        }

        String newRole = readValidRole();
        if (newRole == null) {
            System.out.println("Update cancelled.");
            return;
        }

        String newStatus = readValidStatus();
        if (newStatus == null) {
            System.out.println("Update cancelled.");
            return;
        }

        boolean updated = userDao.updateUserRoleAndStatus(targetUserId, newRole, newStatus);
        if (updated) {
            System.out.println("Success! User ID " + targetUserId + " (" + targetUser.getUsername() +
                    ") updated to Role: " + newRole + ", Status: " + newStatus + ".");
        } else {
            System.out.println("Failed to update User ID " + targetUserId + ".");
        }
    }

    private int readIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }

    private String readValidRole() {
        while (true) {
            System.out.print("Enter new role (STUDENT, TEACHER, ADMIN or 0 to cancel): ");
            String input = scanner.nextLine().trim().toUpperCase();
            if ("0".equals(input)) {
                return null;
            }
            if (VALID_ROLES.contains(input)) {
                return input;
            }
            System.out.println("Invalid role. Allowed roles: STUDENT, TEACHER, ADMIN.");
        }
    }

    private String readValidStatus() {
        while (true) {
            System.out.print("Enter new status (APPROVED, PENDING or 0 to cancel): ");
            String input = scanner.nextLine().trim().toUpperCase();
            if ("0".equals(input)) {
                return null;
            }
            if (VALID_STATUSES.contains(input)) {
                return input;
            }
            System.out.println("Invalid status. Allowed statuses: APPROVED, PENDING.");
        }
    }

    private void printUserTable(List<User> users) {
        if (users == null || users.isEmpty()) {
            System.out.println("No user records found.");
            return;
        }

        String border = "+-------+-----------------+--------------+------------+";
        String headerFormat = "| %-5s | %-15s | %-12s | %-10s |%n";
        String rowFormat = "| %-5d | %-15s | %-12s | %-10s |%n";

        System.out.println(border);
        System.out.printf(headerFormat, "ID", "USERNAME", "ROLE", "STATUS");
        System.out.println(border);

        for (User u : users) {
            System.out.printf(
                    rowFormat,
                    u.getId(),
                    truncate(u.getUsername(), 15),
                    truncate(u.getRoles(), 12),
                    truncate(u.getStatus(), 10)
            );
        }

        System.out.println(border);
    }

    private String truncate(String value, int maxLen) {
        if (value == null) {
            return "";
        }
        return value.length() <= maxLen ? value : value.substring(0, maxLen - 3) + "...";
    }
}
