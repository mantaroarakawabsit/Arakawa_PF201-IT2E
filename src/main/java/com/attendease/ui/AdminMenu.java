package com.attendease.ui;

import com.attendease.dao.UserDao;
import com.attendease.model.User;
import java.util.List;
import java.util.Scanner;

public class AdminMenu {
    private final UserDao userDao;
    private final Scanner scanner;
    private final User currentUser;

    public AdminMenu(UserDao userDao, Scanner scanner, User currentUser) {
        this.userDao = userDao;
        this.scanner = scanner;
        this.currentUser = currentUser;
    }

    public void show() {
        while (true) {
            System.out.println("\n=== Administrator Menu (" + currentUser.getUsername() + ") ===");
            System.out.println("1. View PENDING Users");
            System.out.println("2. Approve User Account");
            System.out.println("3. Reject User Account");
            System.out.println("4. Logout");
            System.out.print("Select option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> printPendingUsers();
                case "2" -> setStatus("APPROVED");
                case "3" -> setStatus("REJECTED");
                case "4" -> {
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void printPendingUsers() {
        List<User> pending = userDao.getPendingUsers();
        if (pending.isEmpty()) {
            System.out.println("No PENDING users found.");
            return;
        }
        for (User u : pending) {
            System.out.println("ID: " + u.getUserId() + " | Username: " + u.getUsername() +
                    " | Name: " + u.getFullName() + " | Role: " + u.getRole());
        }
    }

    private void setStatus(String targetStatus) {
        printPendingUsers();
        System.out.print("Enter User ID to mark as " + targetStatus + ": ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            boolean updated = userDao.updateUserStatus(id, targetStatus);
            System.out.println(updated ? "User status updated to " + targetStatus + "." : "User ID not found.");
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid numeric User ID.");
        }
    }
}
