package com.lifenavi.service;

import com.lifenavi.dto.request.ChangePasswordRequest;
import com.lifenavi.dto.request.UpdateProfileRequest;
import com.lifenavi.dto.response.UserProfileResponse;
import com.lifenavi.entity.User;
import com.lifenavi.entity.UserProfile;
import com.lifenavi.entity.enums.Gender;
import com.lifenavi.exception.BadRequestException;
import com.lifenavi.exception.ResourceNotFoundException;
import com.lifenavi.repository.UserProfileRepository;
import com.lifenavi.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * UserServiceのテスト
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserProfileRepository userProfileRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private UserProfile testUserProfile;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .passwordHash("$2a$10$hashedPassword")
                .username("Test User")
                .gender(Gender.MALE)
                .birthDate(LocalDate.of(1990, 1, 1))
                .isDeleted(false)
                .build();

        testUserProfile = UserProfile.builder()
                .id(1L)
                .user(testUser)
                .activityLevel(new BigDecimal("1.55"))
                .build();
    }

    @Test
    @DisplayName("プロフィール取得に成功する")
    void getProfile_Success() {
        // Given
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(testUser));
        when(userProfileRepository.findByUserId(anyLong())).thenReturn(Optional.of(testUserProfile));

        // When
        UserProfileResponse response = userService.getProfile(1L);

        // Then
        assertNotNull(response);
        assertEquals(testUser.getId(), response.getId());
        assertEquals(testUser.getEmail(), response.getEmail());
        assertEquals(testUser.getUsername(), response.getUsername());
        assertEquals(testUser.getGender(), response.getGender());
        assertEquals(testUser.getBirthDate(), response.getBirthDate());
        assertEquals(testUserProfile.getActivityLevel(), response.getActivityLevel());

        verify(userRepository).findById(1L);
        verify(userProfileRepository).findByUserId(1L);
    }

    @Test
    @DisplayName("存在しないユーザーのプロフィール取得で例外が発生する")
    void getProfile_UserNotFound_ThrowsException() {
        // Given
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> userService.getProfile(999L));
        verify(userRepository).findById(999L);
    }

    @Test
    @DisplayName("論理削除されたユーザーのプロフィール取得で例外が発生する")
    void getProfile_DeletedUser_ThrowsException() {
        // Given
        testUser.setIsDeleted(true);
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(testUser));

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> userService.getProfile(1L));
        verify(userRepository).findById(1L);
    }

    @Test
    @DisplayName("プロフィール更新に成功する")
    void updateProfile_Success() {
        // Given
        UpdateProfileRequest request = new UpdateProfileRequest(
                "Updated User",
                new BigDecimal("1.75")
        );

        when(userRepository.findById(anyLong())).thenReturn(Optional.of(testUser));
        when(userProfileRepository.findByUserId(anyLong())).thenReturn(Optional.of(testUserProfile));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(testUserProfile);

        // When
        UserProfileResponse response = userService.updateProfile(1L, request);

        // Then
        assertNotNull(response);
        assertEquals("Updated User", response.getUsername());
        assertEquals(new BigDecimal("1.75"), response.getActivityLevel());

        verify(userRepository).findById(1L);
        verify(userRepository).save(any(User.class));
        verify(userProfileRepository).save(any(UserProfile.class));
    }

    @Test
    @DisplayName("パスワード変更に成功する")
    void changePassword_Success() {
        // Given
        ChangePasswordRequest request = new ChangePasswordRequest("oldPassword", "newPassword123");

        when(userRepository.findById(anyLong())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("oldPassword", testUser.getPasswordHash())).thenReturn(true);
        when(passwordEncoder.matches("newPassword123", testUser.getPasswordHash())).thenReturn(false);
        when(passwordEncoder.encode("newPassword123")).thenReturn("$2a$10$newHashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        assertDoesNotThrow(() -> userService.changePassword(1L, request));

        // Then
        verify(userRepository).findById(1L);
        verify(passwordEncoder).matches("oldPassword", testUser.getPasswordHash());
        verify(passwordEncoder).encode("newPassword123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("現在のパスワードが間違っている場合パスワード変更に失敗する")
    void changePassword_WrongCurrentPassword_ThrowsException() {
        // Given
        ChangePasswordRequest request = new ChangePasswordRequest("wrongPassword", "newPassword123");

        when(userRepository.findById(anyLong())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrongPassword", testUser.getPasswordHash())).thenReturn(false);

        // When & Then
        assertThrows(BadRequestException.class, () -> userService.changePassword(1L, request));
        verify(userRepository).findById(1L);
        verify(passwordEncoder).matches("wrongPassword", testUser.getPasswordHash());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("新しいパスワードが現在のパスワードと同じ場合パスワード変更に失敗する")
    void changePassword_SamePassword_ThrowsException() {
        // Given
        ChangePasswordRequest request = new ChangePasswordRequest("oldPassword", "oldPassword");

        when(userRepository.findById(anyLong())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("oldPassword", testUser.getPasswordHash())).thenReturn(true);

        // When & Then
        assertThrows(BadRequestException.class, () -> userService.changePassword(1L, request));
        verify(userRepository).findById(1L);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("基礎代謝量（BMR）の計算 - 男性")
    void calculateBMR_Male() {
        // Given
        String gender = "MALE";
        int age = 30;
        double heightCm = 175.0;
        double weightKg = 70.0;

        // When
        int bmr = userService.calculateBMR(gender, age, heightCm, weightKg);

        // Then
        // 男性: BMR = 88.362 + (13.397 × 70) + (4.799 × 175) - (5.677 × 30)
        // = 88.362 + 937.79 + 839.825 - 170.31 = 1695.667 ≈ 1696
        assertEquals(1696, bmr);
    }

    @Test
    @DisplayName("基礎代謝量（BMR）の計算 - 女性")
    void calculateBMR_Female() {
        // Given
        String gender = "FEMALE";
        int age = 25;
        double heightCm = 160.0;
        double weightKg = 55.0;

        // When
        int bmr = userService.calculateBMR(gender, age, heightCm, weightKg);

        // Then
        // 女性: BMR = 447.593 + (9.247 × 55) + (3.098 × 160) - (4.330 × 25)
        // = 447.593 + 508.585 + 495.68 - 108.25 = 1343.608 ≈ 1344
        assertEquals(1344, bmr);
    }
}
