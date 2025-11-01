package com.lifenavi.service;

import com.lifenavi.dto.request.LoginRequest;
import com.lifenavi.dto.request.RegisterRequest;
import com.lifenavi.dto.response.AuthResponse;
import com.lifenavi.entity.User;
import com.lifenavi.entity.UserProfile;
import com.lifenavi.entity.enums.Gender;
import com.lifenavi.exception.BadRequestException;
import com.lifenavi.exception.ResourceNotFoundException;
import com.lifenavi.repository.UserProfileRepository;
import com.lifenavi.repository.UserRepository;
import com.lifenavi.security.jwt.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * AuthServiceのテスト
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserProfileRepository userProfileRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private String testPassword = "password123";
    private String testPasswordHash = "$2a$10$hashedPassword";

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .passwordHash(testPasswordHash)
                .username("Test User")
                .gender(Gender.MALE)
                .birthDate(LocalDate.of(1990, 1, 1))
                .isDeleted(false)
                .build();
    }

    @Test
    @DisplayName("ログインに成功する")
    void login_Success() {
        // Given
        LoginRequest request = new LoginRequest("test@example.com", testPassword);
        when(userRepository.findByEmailAndIsDeletedFalse(anyString())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(jwtTokenProvider.generateToken(anyLong(), anyString())).thenReturn("test-token");

        // When
        AuthResponse response = authService.login(request);

        // Then
        assertNotNull(response);
        assertEquals("test-token", response.getToken());
        assertEquals("Bearer", response.getTokenType());
        assertNotNull(response.getUser());
        assertEquals(testUser.getEmail(), response.getUser().getEmail());

        verify(userRepository).findByEmailAndIsDeletedFalse("test@example.com");
        verify(passwordEncoder).matches(testPassword, testPasswordHash);
        verify(jwtTokenProvider).generateToken(1L, "test@example.com");
    }

    @Test
    @DisplayName("存在しないメールアドレスでログインに失敗する")
    void login_UserNotFound_ThrowsException() {
        // Given
        LoginRequest request = new LoginRequest("notfound@example.com", testPassword);
        when(userRepository.findByEmailAndIsDeletedFalse(anyString())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> authService.login(request));
        verify(userRepository).findByEmailAndIsDeletedFalse("notfound@example.com");
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    @DisplayName("パスワードが間違っている場合ログインに失敗する")
    void login_WrongPassword_ThrowsException() {
        // Given
        LoginRequest request = new LoginRequest("test@example.com", "wrongpassword");
        when(userRepository.findByEmailAndIsDeletedFalse(anyString())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        // When & Then
        assertThrows(BadRequestException.class, () -> authService.login(request));
        verify(userRepository).findByEmailAndIsDeletedFalse("test@example.com");
        verify(passwordEncoder).matches("wrongpassword", testPasswordHash);
    }

    @Test
    @DisplayName("ユーザー登録に成功する")
    void register_Success() {
        // Given
        RegisterRequest request = new RegisterRequest(
                "newuser@example.com",
                "password123",
                "New User",
                Gender.FEMALE,
                LocalDate.of(1995, 5, 15)
        );

        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn(testPasswordHash);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(2L);
            return user;
        });
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(new UserProfile());
        when(jwtTokenProvider.generateToken(anyLong(), anyString())).thenReturn("new-user-token");

        // When
        AuthResponse response = authService.register(request);

        // Then
        assertNotNull(response);
        assertEquals("new-user-token", response.getToken());
        assertEquals("Bearer", response.getTokenType());
        assertNotNull(response.getUser());
        assertEquals("newuser@example.com", response.getUser().getEmail());

        verify(userRepository).existsByEmail("newuser@example.com");
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
        verify(userProfileRepository).save(any(UserProfile.class));
        verify(jwtTokenProvider).generateToken(2L, "newuser@example.com");
    }

    @Test
    @DisplayName("既に存在するメールアドレスで登録に失敗する")
    void register_EmailAlreadyExists_ThrowsException() {
        // Given
        RegisterRequest request = new RegisterRequest(
                "existing@example.com",
                "password123",
                "Existing User",
                Gender.MALE,
                LocalDate.of(1990, 1, 1)
        );

        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        // When & Then
        assertThrows(BadRequestException.class, () -> authService.register(request));
        verify(userRepository).existsByEmail("existing@example.com");
        verify(userRepository, never()).save(any(User.class));
    }
}
