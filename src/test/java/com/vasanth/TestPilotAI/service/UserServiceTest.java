package com.vasanth.TestPilotAI.service;

import com.vasanth.TestPilotAI.entity.User;
import com.vasanth.TestPilotAI.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private PasswordEncoder passwordEncoder;
    private UserService userService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        userService = new UserService(userRepository, passwordEncoder);
    }

    @Test
    void saveUser_hashesPasswordWithBcrypt() {
        User user = new User();
        user.setEmail("qa@example.com");
        user.setPassword("plain-password");

        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User saved = userService.saveUser(user);

        assertThat(saved.getPassword()).isNotEqualTo("plain-password");
        assertThat(saved.getPassword()).startsWith("$2");
        assertThat(passwordEncoder.matches("plain-password", saved.getPassword())).isTrue();
    }

    @Test
    void loginUser_returnsUserWhenBcryptPasswordMatches() {
        User user = new User();
        user.setEmail("qa@example.com");
        user.setPassword(passwordEncoder.encode("secret-pass"));

        when(userRepository.findByEmail("qa@example.com")).thenReturn(user);

        User loggedIn = userService.loginUser("qa@example.com", "secret-pass");

        assertThat(loggedIn).isSameAs(user);
    }

    @Test
    void loginUser_returnsNullWhenPasswordDoesNotMatch() {
        User user = new User();
        user.setEmail("qa@example.com");
        user.setPassword(passwordEncoder.encode("secret-pass"));

        when(userRepository.findByEmail("qa@example.com")).thenReturn(user);

        assertThat(userService.loginUser("qa@example.com", "wrong-pass")).isNull();
    }

    @Test
    void loginUser_returnsNullWhenEmailNotFound() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(null);

        assertThat(userService.loginUser("missing@example.com", "any")).isNull();
    }

    @Test
    void updateUser_hashesNewPasswordAndReturnsNullWhenMissing() {
        User existing = new User();
        existing.setId(1L);
        existing.setName("Old");
        existing.setPassword(passwordEncoder.encode("old-pass"));

        User updates = new User();
        updates.setName("New");
        updates.setEmail("new@example.com");
        updates.setPassword("updated-pass");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(existing)).thenReturn(existing);
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        User updated = userService.updateUser(1L, updates);
        assertThat(updated).isNotNull();
        assertThat(updated.getName()).isEqualTo("New");
        assertThat(updated.getEmail()).isEqualTo("new@example.com");
        assertThat(passwordEncoder.matches("updated-pass", updated.getPassword())).isTrue();

        assertThat(userService.updateUser(99L, updates)).isNull();
        verify(userRepository).save(existing);
    }

    @Test
    void getAllUsersAndDeleteUser_delegateToRepository() {
        User user = new User();
        when(userRepository.findAll()).thenReturn(List.of(user));

        assertThat(userService.getAllUsers()).containsExactly(user);

        userService.deleteUser(3L);
        verify(userRepository).deleteById(3L);
        verify(userRepository, never()).save(any());
    }
}
