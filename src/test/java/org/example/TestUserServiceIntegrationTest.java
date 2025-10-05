package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TestUserServiceIntegrationTest extends BaseDaoTest {

    private UserService testUserService;

    @BeforeEach
    void setUp() {
        testUserService = getUserService();
    }

    @Test
    @DisplayName("Should perform full CRUD operations with PRODUCTION code")
    void shouldPerformFullCrudOperations() {
        User user = testUserService.createUserInternal("John Doe", "john@example.com", 30);
        assertThat(user.getId()).isNotNull();

        // Read
        Optional<User> foundUser = testUserService.getUserByIdInternal(user.getId());
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getName()).isEqualTo("John Doe");

        // Update
        User updatedUser = testUserService.updateUserInternal(user.getId(), "John Updated", "john.updated@example.com", 35);
        assertThat(updatedUser.getName()).isEqualTo("John Updated");

        // Delete
        testUserService.deleteUserInternal(user.getId());

        // Verify delete
        Optional<User> deletedUser = testUserService.getUserByIdInternal(user.getId());
        assertThat(deletedUser).isEmpty();
    }

    @Test
    @DisplayName("Should validate business rules with PRODUCTION code")
    void shouldValidateBusinessRules() {
        testUserService.createUserInternal("User1", "user1@example.com", 25);

        IllegalStateException exception = assertThrows(IllegalStateException.class,
            () -> testUserService.createUserInternal("User2", "user1@example.com", 30));

        assertThat(exception.getMessage()).contains("already exists");
    }
}
