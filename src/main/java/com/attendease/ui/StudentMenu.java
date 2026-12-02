package com.attendease.ui;

import com.attendease.dao.ActivityLogDao;
import com.attendease.dao.UserDao;
import com.attendease.model.User;
import java.util.Scanner;

public class StudentMenu {
    private final UserDao userDao;
    private final ActivityLogDao activityLogDao;
    private final Scanner scanner;
    private final User currentUser;

    public StudentMenu(UserDao userDao, ActivityLogDao activityLogDao, Scanner scanner, User currentUser) {
        this.userDao = userDao;
        this.activityLogDao = activityLogDao;
        this.scanner = scanner;
        this.currentUser = currentUser;
    }

    public void show() {
        while (true) {
            System.out.println("\n=== Student Menu (" + currentUser.getFullName() + ") ===");
            System.out.println("1. View Account Profile");
            System.out.println("2. Logout");
            System.out.print("Select option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> System.out.println(currentUser);
                case "2" -> {
                    activityLogDao.logAction(currentUser.getId(), "USER_LOGOUT", "Student " + currentUser.getUsername() + " logged out");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }
}
