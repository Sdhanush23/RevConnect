package com.revconnect.controller;

import com.revconnect.model.User;
import com.revconnect.exception.UserAlreadyExistsException;
import com.revconnect.service.*;
import com.revconnect.model.Notification;
import com.revconnect.ui.Dashboard;
import com.revconnect.ui.DashboardFactory;


import java.util.Scanner;

public class Main {

    private static int readInt(Scanner sc, String message) {

        while (true) {
            System.out.print(message);

            if (sc.hasNextInt()) {
                int value = sc.nextInt();
                sc.nextLine(); // consume newline
                return value;
            } else {
                System.out.println("Invalid input. Please enter a number. ❌");
                sc.nextLine(); // clear invalid input
            }
        }
    }


    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        UserService userService = new UserService();

        while (true) {

            System.out.println("\n==== RevConnect ====");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Forgot Password");
            System.out.println("4. Exit");

            int choice = readInt(sc, "Enter choice: ");

            if (choice == 1) {

                System.out.print("Username: ");
                String username = sc.nextLine();

                System.out.print("Email: ");
                String email = sc.nextLine();

                System.out.print("Password: ");
                String password = sc.nextLine();

                System.out.print("Security Question (e.g. Your pet name?): ");
                String securityQuestion = sc.nextLine();

                System.out.print("Security Answer: ");
                String securityAnswer = sc.nextLine();

                System.out.println("Select User Type:");
                System.out.println("1. Personal");
                System.out.println("2. Creator");
                System.out.println("3. Business");

                int typeChoice = readInt(sc, "Enter choice: ");

                String userType;

                switch (typeChoice) {
                    case 1 -> userType = "PERSONAL";
                    case 2 -> userType = "CREATOR";
                    case 3 -> userType = "BUSINESS";
                    default -> {
                        System.out.println("Invalid type. Defaulting to PERSONAL.");
                        userType = "PERSONAL";
                    }
                }

                User user = new User(username, email, password, userType, securityQuestion, securityAnswer);

                try {
                    boolean result = userService.registerUser(user);

                    if (result) {
                        System.out.println("Registration Successful ✅");
                    }

                } catch (UserAlreadyExistsException e) {
                    System.out.println(e.getMessage() + " ❌");
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage() + " ❌");
                }

            }

            else if (choice == 2) {

                System.out.print("Email: ");
                String email = sc.nextLine();

                System.out.print("Password: ");
                String password = sc.nextLine();

                try {
                    User user = userService.loginUser(email, password);

                    if (user != null) {

                        System.out.println("Login Successful 🎉 Welcome " + user.getUsername());

                        NotificationService notificationService = new NotificationService();
                        var notifications = notificationService.getUnreadNotifications(user.getUserId());

                        if (!notifications.isEmpty()) {

                            System.out.println("\n🔔 You have " + notifications.size() + " new notification(s):");

                            for (Notification n : notifications) {
                                System.out.println("- " + n.getMessage());
                            }
                        }

                        Dashboard dashboard = DashboardFactory.create(user);
                        dashboard.start(user, sc);

                    } else {
                        System.out.println("Invalid Credentials ❌");
                    }

                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage() + " ❌");
                }
            }

            else if (choice == 3) {

                System.out.print("Enter your registered email: ");
                String email = sc.nextLine();

                try {

                    String question = userService.getSecurityQuestion(email);

                    if (question == null) {
                        System.out.println("Email not registered ❌");
                        continue;
                    }

                    System.out.println("🔐 Security Question: " + question);

                    System.out.print("Enter your security answer: ");
                    String answer = sc.nextLine();

                    boolean valid = userService.validateSecurityAnswer(email, answer);

                    if (!valid) {
                        System.out.println("Incorrect security answer ❌");
                        continue;
                    }

                    System.out.print("Enter new password: ");
                    String newPassword = sc.nextLine();

                    if (userService.resetPassword(email, newPassword)) {
                        System.out.println("Password reset successfully ✅");
                    }

                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage() + " ❌");
                }
            }

            else if (choice == 4) {
                System.out.println("Exiting RevConnect 👋");
                break;
            }

            else {
                System.out.println("Invalid choice ❌ Please select 1-4.");
            }
        }

        sc.close();
    }

}
