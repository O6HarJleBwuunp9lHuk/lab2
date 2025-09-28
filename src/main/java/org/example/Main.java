package org.example;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Scanner;

public class Main {
    private static final Logger logger = LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        logger.info("Application started");

        try {
            UserService userService = new UserService();
            Scanner scanner = new Scanner(System.in);
            boolean running = true;

            System.out.println("=== User Service Application ===");

            while (running) {
                printMenu();
                System.out.print("Choose an option: ");
                String choice = scanner.nextLine();

                switch (choice) {
                    case "1":
                        userService.createUser();
                        break;
                    case "2":
                        userService.getUserById();
                        break;
                    case "3":
                        userService.getAllUsers();
                        break;
                    case "4":
                        userService.updateUser();
                        break;
                    case "5":
                        userService.deleteUser();
                        break;
                    case "6":
                        running = false;
                        System.out.println("Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }

                if (running) {
                    System.out.println("\nPress Enter to continue...");
                    scanner.nextLine();
                }
            }

        } catch (Exception e) {
            logger.error("Application error: {}", e.getMessage(), e);
            System.err.println("Critical error: " + e.getMessage());
        } finally {
            HibernateUtil.shutdown();
            logger.info("Application stopped");
        }
    }

    private static void printMenu() {
        System.out.println("\n=== Main Menu ===");
        System.out.println("1. Create User");
        System.out.println("2. Find User by ID");
        System.out.println("3. List All Users");
        System.out.println("4. Update User");
        System.out.println("5. Delete User");
        System.out.println("6. Exit");
    }
}
