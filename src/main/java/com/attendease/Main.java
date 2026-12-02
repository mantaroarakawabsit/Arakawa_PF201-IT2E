package com.attendease;

import com.attendease.dao.DatabaseInitializer;
import com.attendease.dao.UserDao;
import com.attendease.ui.Authentication;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        DatabaseInitializer dbInitializer = new DatabaseInitializer();
        dbInitializer.initialize();

        Scanner scanner = new Scanner(System.in);
        UserDao userDao = new UserDao();

        Authentication authentication = new Authentication(userDao, scanner);
        authentication.start();
    }
}
