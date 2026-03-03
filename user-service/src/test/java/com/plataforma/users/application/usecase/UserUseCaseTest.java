package com.plataforma.users.application.usecase;

import com.plataforma.users.domain.model.User;
import com.plataforma.users.domain.port.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserUseCase userUseCase;

    private User mockUser;

    @BeforeEach
    void setUp() {
        mockUser = new User(UUID.randomUUID(), "Test User", "test@example.com",
                "encodedPassword", User.Role.USER, LocalDateTime.now());
    }

    @Test
    void register_ShouldCreateUser_WhenEmailNotExists() {
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("rawPassword")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(mockUser);

        User result = userUseCase.register("Test User", "test@example.com", "rawPassword");

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void register_ShouldThrow_WhenEmailAlreadyExists() {
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            userUseCase.register("Test User", "test@example.com", "rawPassword")
        );

        assertTrue(ex.getMessage().contains("already registered"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void findById_ShouldReturnUser_WhenExists() {
        UUID id = mockUser.getId();
        when(userRepository.findById(id)).thenReturn(Optional.of(mockUser));

        User result = userUseCase.findById(id);

        assertEquals(id, result.getId());
    }

    @Test
    void findById_ShouldThrow_WhenNotFound() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> userUseCase.findById(id));
    }
}
