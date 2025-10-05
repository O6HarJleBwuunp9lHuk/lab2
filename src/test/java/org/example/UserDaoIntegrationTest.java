package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class UserDaoIntegrationTest extends BaseDaoTest {

    @Test
    @DisplayName("Should save user")
    void shouldSaveUser() {
        // Given
        User user = new User("John Doe", "john@example.com", 30);

        // When
        Long userId = userDao.save(user);

        // Then
        assertThat(userId).isNotNull();
        assertThat(user.getId()).isEqualTo(userId);
    }

    @Test
    @DisplayName("Should find user by ID")
    void shouldFindUserById() {
        // Given
        User user = new User("Jane Smith", "jane@example.com", 25);
        Long userId = userDao.save(user);

        // When
        Optional<User> foundUser = userDao.findById(userId);

        // Then
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getName()).isEqualTo("Jane Smith");
        assertThat(foundUser.get().getEmail()).isEqualTo("jane@example.com");
    }

    @Test
    @DisplayName("Should perform CRUD")
    void shouldPerformCrudOperations() {
        // Create
        User user = new User("Test User", "test@example.com", 30);
        Long userId = userDao.save(user);

        // Read
        Optional<User> found = userDao.findById(userId);
        assertThat(found).isPresent();

        // Update
        User toUpdate = found.get();
        toUpdate.setName("Updated Name");
        userDao.update(toUpdate);

        // Verify update
        Optional<User> updated = userDao.findById(userId);
        assertThat(updated).isPresent();
        assertThat(updated.get().getName()).isEqualTo("Updated Name");

        // Delete
        userDao.delete(userId);

        // Verify delete
        Optional<User> deleted = userDao.findById(userId);
        assertThat(deleted).isEmpty();
    }
}
