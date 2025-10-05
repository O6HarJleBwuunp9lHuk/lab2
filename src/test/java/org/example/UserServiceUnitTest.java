package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class UserServiceUnitTest {

    @Mock
    private UserDao userDao;

    private UserService testUserService;

    @BeforeEach
    void setUp() {
        testUserService = new UserService(userDao);
    }

    @Test
    @DisplayName("Should create user successfully with valid data")
    void shouldCreateUserSuccessfully() {
        // Given
        String name = "John Doe";
        String email = "john@example.com";
        int age = 30;

        when(userDao.findByEmail(email)).thenReturn(Optional.empty());
        when(userDao.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return 1L;
        });

        // When
        User createdUser = testUserService.createUserInternal(name, email, age);

        // Then
        assertThat(createdUser).isNotNull();
        assertThat(createdUser.getId()).isEqualTo(1L);
        assertThat(createdUser.getName()).isEqualTo("John Doe");
        assertThat(createdUser.getEmail()).isEqualTo("john@example.com");
        assertThat(createdUser.getAge()).isEqualTo(30);

        verify(userDao).findByEmail(email);
        verify(userDao).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when creating user with existing email")
    void shouldThrowExceptionWhenEmailExists() {
        // Given
        String name = "John Doe";
        String email = "existing@example.com";
        int age = 30;

        User existingUser = new User("Existing User", email, 25);
        when(userDao.findByEmail(email)).thenReturn(Optional.of(existingUser));

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class,
            () -> testUserService.createUserInternal(name, email, age));

        assertThat(exception.getMessage()).contains("already exists");
        verify(userDao, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when creating user with invalid age")
    void shouldThrowExceptionWhenInvalidAge() {
        // Given
        String name = "John Doe";
        String email = "john@example.com";
        int invalidAge = -5;

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> testUserService.createUserInternal(name, email, invalidAge));

        assertThat(exception.getMessage()).contains("Age must be between 0 and 150");
        verify(userDao, never()).findByEmail(anyString());
        verify(userDao, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when creating user with empty name")
    void shouldThrowExceptionWhenEmptyName() {
        // Given
        String emptyName = "   ";
        String email = "john@example.com";
        int age = 30;

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> testUserService.createUserInternal(emptyName, email, age));

        assertThat(exception.getMessage()).contains("Name cannot be empty");
        verify(userDao, never()).findByEmail(anyString());
        verify(userDao, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should get user by ID successfully")
    void shouldGetUserByIdSuccessfully() {
        // Given
        Long userId = 1L;
        User user = new User("John Doe", "john@example.com", 30);
        user.setId(userId);

        when(userDao.findById(userId)).thenReturn(Optional.of(user));

        // When
        Optional<User> result = testUserService.getUserByIdInternal(userId);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(1L);
        assertThat(result.get().getName()).isEqualTo("John Doe");
        verify(userDao).findById(userId);
    }

    @Test
    @DisplayName("Should return empty when user not found by ID")
    void shouldReturnEmptyWhenUserNotFoundById() {
        // Given
        Long nonExistentId = 999L;
        when(userDao.findById(nonExistentId)).thenReturn(Optional.empty());

        // When
        Optional<User> result = testUserService.getUserByIdInternal(nonExistentId);

        // Then
        assertThat(result).isEmpty();
        verify(userDao).findById(nonExistentId);
    }

    @Test
    @DisplayName("Should throw exception when getting user with invalid ID")
    void shouldThrowExceptionWhenInvalidId() {
        // Given
        Long invalidId = -1L;

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> testUserService.getUserByIdInternal(invalidId));

        assertThat(exception.getMessage()).contains("ID must be positive");
        verify(userDao, never()).findById(anyLong());
    }

    @Test
    @DisplayName("Should update user successfully")
    void shouldUpdateUserSuccessfully() {
        // Given
        Long userId = 1L;
        User existingUser = new User("Old Name", "old@example.com", 25);
        existingUser.setId(userId);

        when(userDao.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userDao.findByEmail("new@example.com")).thenReturn(Optional.empty());

        // When
        User updatedUser = testUserService.updateUserInternal(userId, "New Name", "new@example.com", 30);

        // Then
        assertThat(updatedUser.getName()).isEqualTo("New Name");
        assertThat(updatedUser.getEmail()).isEqualTo("new@example.com");
        assertThat(updatedUser.getAge()).isEqualTo(30);

        verify(userDao).findById(userId);
        verify(userDao).findByEmail("new@example.com");
        verify(userDao).update(existingUser);
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent user")
    void shouldThrowExceptionWhenUpdatingNonExistentUser() {
        // Given
        Long nonExistentId = 999L;
        when(userDao.findById(nonExistentId)).thenReturn(Optional.empty());

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class,
            () -> testUserService.updateUserInternal(nonExistentId, "New Name", "new@example.com", 30));

        assertThat(exception.getMessage()).contains("not found");
        verify(userDao, never()).update(any(User.class));
    }

    @Test
    @DisplayName("Should handle partial update")
    void shouldHandlePartialUpdate() {
        // Given
        Long userId = 1L;
        User existingUser = new User("Original Name", "original@example.com", 25);
        existingUser.setId(userId);

        when(userDao.findById(userId)).thenReturn(Optional.of(existingUser));

        // When
        User updatedUser = testUserService.updateUserInternal(userId, "Updated Name", null, null);

        // Then
        assertThat(updatedUser.getName()).isEqualTo("Updated Name");
        assertThat(updatedUser.getEmail()).isEqualTo("original@example.com"); // unchanged
        assertThat(updatedUser.getAge()).isEqualTo(25); // unchanged

        verify(userDao).update(existingUser);
    }

    @Test
    @DisplayName("Should delete user successfully")
    void shouldDeleteUserSuccessfully() {
        // Given
        Long userId = 1L;
        User user = new User("To Delete", "delete@example.com", 25);
        user.setId(userId);

        when(userDao.findById(userId)).thenReturn(Optional.of(user));

        // When
        testUserService.deleteUserInternal(userId);

        // Then
        verify(userDao).findById(userId);
        verify(userDao).delete(userId);
    }

    @Test
    @DisplayName("Should check if user exists by email")
    void shouldCheckUserExistsByEmail() {
        // Given
        String email = "test@example.com";
        when(userDao.findByEmail(email)).thenReturn(Optional.of(new User("Test", email, 30)));

        // When
        boolean exists = testUserService.userExistsInternal(email);

        // Then
        assertThat(exists).isTrue();
        verify(userDao).findByEmail(email);
    }

    @Test
    @DisplayName("Should get all users")
    void shouldGetAllUsers() {
        // Given
        List<User> users = List.of(
            new User("User1", "user1@example.com", 20),
            new User("User2", "user2@example.com", 30)
        );
        when(userDao.findAll()).thenReturn(users);

        // When
        List<User> result = testUserService.getAllUsersInternal();

        // Then
        assertThat(result).hasSize(2);
        verify(userDao).findAll();
    }

    @Test
    @DisplayName("Should get user count")
    void shouldGetUserCount() {
        // Given
        List<User> users = List.of(
            new User("User1", "user1@example.com", 20),
            new User("User2", "user2@example.com", 30)
        );
        when(userDao.findAll()).thenReturn(users);

        // When
        long count = testUserService.getUserCountInternal();

        // Then
        assertThat(count).isEqualTo(2);
        verify(userDao).findAll();
    }
}
