package org.example;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class UserService {
    private final UserDao userDao;
    private final Scanner scanner;

    public UserService() {
        this.userDao = new UserDao();
        this.scanner = new Scanner(System.in);
    }

    public UserService(UserDao userDao) {
        this.userDao = userDao;
        this.scanner = null;
    }

    private void validateName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Name cannot be null");
        }
        if (name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        if (name.length() > 100) {
            throw new IllegalArgumentException("Name cannot be longer than 100 characters");
        }
    }

    private void validateEmail(String email) {
        if (email == null) {
            throw new IllegalArgumentException("Email cannot be null");
        }
        if (email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        if (email.length() > 255) {
            throw new IllegalArgumentException("Email cannot be longer than 255 characters");
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
    }

    private void validateAge(Integer age) {
        if (age == null) {
            throw new IllegalArgumentException("Age cannot be null");
        }
        if (age < 0 || age > 150) {
            throw new IllegalArgumentException("Age must be between 0 and 150");
        }
    }

    private void validateId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be positive");
        }
    }

    public User createUserInternal(String name, String email, int age) {
        validateName(name);
        validateEmail(email);
        validateAge(age);

        Optional<User> existingUser = userDao.findByEmail(email);
        if (existingUser.isPresent()) {
            throw new IllegalStateException("already exists");
        }

        User user = new User(name, email, age);
        userDao.save(user);
        return user;
    }

    public Optional<User> getUserByIdInternal(Long id) {
        validateId(id);
        return userDao.findById(id);
    }

    public List<User> getAllUsersInternal() {
        return userDao.findAll();
    }

    public User updateUserInternal(Long id, String name, String email, Integer age) {
        validateId(id);

        User user = userDao.findById(id)
            .orElseThrow(() -> new IllegalStateException("User not found with ID: " + id));

        if (email != null) {
            validateEmail(email);
            if (!email.equals(user.getEmail())) {
                Optional<User> existingUser = userDao.findByEmail(email);
                if (existingUser.isPresent() && !existingUser.get().getId().equals(id)) {
                    throw new IllegalStateException("Email " + email + " is already taken by another user");
                }
                user.setEmail(email);
            }
        }

        if (name != null) {
            validateName(name);
            user.setName(name);
        }

        if (age != null) {
            validateAge(age);
            user.setAge(age);
        }

        userDao.update(user);
        return user;
    }

    public void deleteUserInternal(Long id) {
        validateId(id);

        if (!userDao.findById(id).isPresent()) {
            throw new IllegalStateException("User not found with ID: " + id);
        }

        userDao.delete(id);
    }

    public Optional<User> findUserByEmailInternal(String email) {
        validateEmail(email);
        return userDao.findByEmail(email);
    }

    public boolean userExistsInternal(String email) {
        validateEmail(email);
        return userDao.findByEmail(email).isPresent();
    }

    public long getUserCountInternal() {
        return userDao.findAll().size();
    }

    public void createUser() {
        try {
            System.out.println("\n=== Create New User ===");

            System.out.print("Enter name: ");
            String name = scanner.nextLine().trim();

            System.out.print("Enter email: ");
            String email = scanner.nextLine().trim();

            System.out.print("Enter age: ");
            int age;
            try {
                age = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Error: Age must be a valid number!");
                return;
            }

            User user = createUserInternal(name, email, age);
            System.out.println("User created successfully with ID: " + user.getId());

        } catch (IllegalArgumentException e) {
            System.out.println("Validation error: " + e.getMessage());
        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Unexpected error creating user: " + e.getMessage());
        }
    }

    public void getUserById() {
        try {
            System.out.println("\n=== Find User by ID ===");
            System.out.print("Enter user ID: ");
            Long id;
            try {
                id = Long.parseLong(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Error: ID must be a valid number!");
                return;
            }

            Optional<User> user = getUserByIdInternal(id);
            if (user.isPresent()) {
                System.out.println("User found: " + user.get());
            } else {
                System.out.println("User not found with ID: " + id);
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Validation error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error finding user: " + e.getMessage());
        }
    }

    public void getAllUsers() {
        try {
            System.out.println("\n=== All Users ===");
            List<User> users = getAllUsersInternal();

            if (users.isEmpty()) {
                System.out.println("No users found.");
            } else {
                users.forEach(System.out::println);
                System.out.println("Total users: " + users.size());
            }

        } catch (Exception e) {
            System.out.println("Error retrieving users: " + e.getMessage());
        }
    }

    public void updateUser() {
        try {
            System.out.println("\n=== Update User ===");
            System.out.print("Enter user ID to update: ");
            Long id;
            try {
                id = Long.parseLong(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Error: ID must be a valid number!");
                return;
            }

            Optional<User> userOpt = getUserByIdInternal(id);
            if (userOpt.isEmpty()) {
                System.out.println("User not found with ID: " + id);
                return;
            }

            User user = userOpt.get();
            System.out.println("Current user: " + user);

            System.out.print("Enter new name (current: " + user.getName() + "): ");
            String name = scanner.nextLine().trim();

            System.out.print("Enter new email (current: " + user.getEmail() + "): ");
            String email = scanner.nextLine().trim();

            System.out.print("Enter new age (current: " + user.getAge() + "): ");
            String ageInput = scanner.nextLine().trim();

            String newName = name.isEmpty() ? null : name;
            String newEmail = email.isEmpty() ? null : email;
            Integer newAge = null;

            if (!ageInput.isEmpty()) {
                try {
                    newAge = Integer.parseInt(ageInput);
                } catch (NumberFormatException e) {
                    System.out.println("Error: Age must be a valid number!");
                    return;
                }
            }

            User updatedUser = updateUserInternal(id, newName, newEmail, newAge);
            System.out.println("User updated successfully! Updated user: " + updatedUser);

        } catch (IllegalArgumentException e) {
            System.out.println("Validation error: " + e.getMessage());
        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error updating user: " + e.getMessage());
        }
    }

    public void deleteUser() {
        try {
            System.out.println("\n=== Delete User ===");
            System.out.print("Enter user ID to delete: ");
            Long id;
            try {
                id = Long.parseLong(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Error: ID must be a valid number!");
                return;
            }

            Optional<User> user = getUserByIdInternal(id);
            if (user.isPresent()) {
                System.out.println("User to delete: " + user.get());
                System.out.print("Are you sure? (yes/no): ");
                String confirmation = scanner.nextLine().trim();

                if ("yes".equalsIgnoreCase(confirmation)) {
                    deleteUserInternal(id);
                    System.out.println("User deleted successfully!");
                } else {
                    System.out.println("Deletion cancelled.");
                }
            } else {
                System.out.println("User not found with ID: " + id);
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Validation error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error deleting user: " + e.getMessage());
        }
    }

    public void findUserByEmail() {
        try {
            System.out.println("\n=== Find User by Email ===");
            System.out.print("Enter user email: ");
            String email = scanner.nextLine().trim();

            Optional<User> user = findUserByEmailInternal(email);
            if (user.isPresent()) {
                System.out.println("User found: " + user.get());
            } else {
                System.out.println("User not found with email: " + email);
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Validation error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error finding user: " + e.getMessage());
        }
    }

    public void showUserCount() {
        try {
            System.out.println("\n=== User Count ===");
            long count = getUserCountInternal();
            System.out.println("Total users in database: " + count);

        } catch (Exception e) {
            System.out.println("Error getting user count: " + e.getMessage());
        }
    }

    public void checkUserExists() {
        try {
            System.out.println("\n=== Check User Existence ===");
            System.out.print("Enter email to check: ");
            String email = scanner.nextLine().trim();

            boolean exists = userExistsInternal(email);
            if (exists) {
                System.out.println("User with email '" + email + "' exists in database");
            } else {
                System.out.println("User with email '" + email + "' does not exist");
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Validation error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error checking user existence: " + e.getMessage());
        }
    }
}
