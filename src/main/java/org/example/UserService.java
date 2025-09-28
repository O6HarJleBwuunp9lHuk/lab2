package org.example;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class UserService {
    private static final Logger logger = LogManager.getLogger(UserService.class);
    private final UserDao userDao;
    private final Scanner scanner;

    public UserService() {
        this.userDao = new UserDao();
        this.scanner = new Scanner(System.in);
    }

    public void createUser() {
        try {
            System.out.println("\n=== Create New User ===");
            System.out.print("Enter name: ");
            String name = scanner.nextLine();

            System.out.print("Enter email: ");
            String email = scanner.nextLine();

            System.out.print("Enter age: ");
            int age = Integer.parseInt(scanner.nextLine());

            Optional<User> existingUser = userDao.findByEmail(email);
            if (existingUser.isPresent()) {
                System.out.println("Error: User with this email already exists!");
                return;
            }

            User user = new User(name, email, age);
            Long id = userDao.save(user);
            System.out.println("User created successfully with ID: " + id);

        } catch (NumberFormatException e) {
            System.out.println("Error: Age must be a valid number!");
        } catch (Exception e) {
            System.out.println("Error creating user: " + e.getMessage());
            logger.error("Error in createUser: {}", e.getMessage(), e);
        }
    }

    public void getUserById() {
        try {
            System.out.println("\n=== Find User by ID ===");
            System.out.print("Enter user ID: ");
            Long id = Long.parseLong(scanner.nextLine());

            Optional<User> user = userDao.findById(id);
            if (user.isPresent()) {
                System.out.println("User found: " + user.get());
            } else {
                System.out.println("User not found with ID: " + id);
            }

        } catch (NumberFormatException e) {
            System.out.println("Error: ID must be a valid number!");
        } catch (Exception e) {
            System.out.println("Error finding user: " + e.getMessage());
            logger.error("Error in getUserById: {}", e.getMessage(), e);
        }
    }

    public void getAllUsers() {
        try {
            System.out.println("\n=== All Users ===");
            List<User> users = userDao.findAll();

            if (users.isEmpty()) {
                System.out.println("No users found.");
            } else {
                users.forEach(System.out::println);
            }

        } catch (Exception e) {
            System.out.println("Error retrieving users: " + e.getMessage());
            logger.error("Error in getAllUsers: {}", e.getMessage(), e);
        }
    }

    public void updateUser() {
        try {
            System.out.println("\n=== Update User ===");
            System.out.print("Enter user ID to update: ");
            Long id = Long.parseLong(scanner.nextLine());

            Optional<User> userOpt = userDao.findById(id);
            if (userOpt.isEmpty()) {
                System.out.println("User not found with ID: " + id);
                return;
            }

            User user = userOpt.get();
            System.out.println("Current user: " + user);

            System.out.print("Enter new name (current: " + user.getName() + "): ");
            String name = scanner.nextLine();
            if (!name.trim().isEmpty()) {
                user.setName(name);
            }

            System.out.print("Enter new email (current: " + user.getEmail() + "): ");
            String email = scanner.nextLine();
            if (!email.trim().isEmpty()) {
                Optional<User> existingUser = userDao.findByEmail(email);
                if (existingUser.isPresent() && !existingUser.get().getId().equals(id)) {
                    System.out.println("Error: Another user with this email already exists!");
                    return;
                }
                user.setEmail(email);
            }

            System.out.print("Enter new age (current: " + user.getAge() + "): ");
            String ageInput = scanner.nextLine();
            if (!ageInput.trim().isEmpty()) {
                user.setAge(Integer.parseInt(ageInput));
            }

            userDao.update(user);
            System.out.println("User updated successfully!");

        } catch (NumberFormatException e) {
            System.out.println("Error: Age must be a valid number!");
        } catch (Exception e) {
            System.out.println("Error updating user: " + e.getMessage());
            logger.error("Error in updateUser: {}", e.getMessage(), e);
        }
    }

    public void deleteUser() {
        try {
            System.out.println("\n=== Delete User ===");
            System.out.print("Enter user ID to delete: ");
            Long id = Long.parseLong(scanner.nextLine());

            Optional<User> user = userDao.findById(id);
            if (user.isPresent()) {
                System.out.println("User to delete: " + user.get());
                System.out.print("Are you sure? (yes/no): ");
                String confirmation = scanner.nextLine();

                if ("yes".equalsIgnoreCase(confirmation)) {
                    userDao.delete(id);
                    System.out.println("User deleted successfully!");
                } else {
                    System.out.println("Deletion cancelled.");
                }
            } else {
                System.out.println("User not found with ID: " + id);
            }

        } catch (NumberFormatException e) {
            System.out.println("Error: ID must be a valid number!");
        } catch (Exception e) {
            System.out.println("Error deleting user: " + e.getMessage());
            logger.error("Error in deleteUser: {}", e.getMessage(), e);
        }
    }
}
