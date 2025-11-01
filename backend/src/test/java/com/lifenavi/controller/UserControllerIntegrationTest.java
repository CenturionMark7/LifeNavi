package com.lifenavi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lifenavi.dto.request.ChangePasswordRequest;
import com.lifenavi.dto.request.RegisterRequest;
import com.lifenavi.dto.request.UpdateProfileRequest;
import com.lifenavi.dto.response.AuthResponse;
import com.lifenavi.entity.enums.Gender;
import com.lifenavi.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * UserControllerの統合テスト
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    private String authToken;

    @BeforeEach
    void setUp() throws Exception {
        // テストごとにデータベースをクリーンアップ
        userRepository.deleteAll();

        // テスト用ユーザーを登録してトークンを取得
        RegisterRequest registerRequest = new RegisterRequest(
                "testuser@example.com",
                "password123",
                "Test User",
                Gender.MALE,
                LocalDate.of(1990, 1, 1)
        );

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andReturn();

        AuthResponse authResponse = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                AuthResponse.class
        );

        authToken = authResponse.getToken();
    }

    @Test
    @DisplayName("認証済みユーザーのプロフィール取得に成功する")
    void getProfile_Authenticated_Success() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/users/profile")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("testuser@example.com"))
                .andExpect(jsonPath("$.username").value("Test User"))
                .andExpect(jsonPath("$.gender").value("MALE"));
    }

    @Test
    @DisplayName("認証なしでプロフィール取得に失敗する")
    void getProfile_Unauthenticated_Fails() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/users/profile"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("プロフィール更新に成功する")
    void updateProfile_Success() throws Exception {
        // Given
        UpdateProfileRequest request = new UpdateProfileRequest(
                "Updated User",
                new BigDecimal("1.75")
        );

        // When & Then
        mockMvc.perform(put("/api/users/profile")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("Updated User"))
                .andExpect(jsonPath("$.activityLevel").value(1.75));
    }

    @Test
    @DisplayName("バリデーションエラー - 活動強度係数が範囲外")
    void updateProfile_InvalidActivityLevel_Fails() throws Exception {
        // Given
        UpdateProfileRequest request = new UpdateProfileRequest(
                "Test User",
                new BigDecimal("3.00") // 範囲外（2.5超）
        );

        // When & Then
        mockMvc.perform(put("/api/users/profile")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.activityLevel").exists());
    }

    @Test
    @DisplayName("パスワード変更に成功する")
    void changePassword_Success() throws Exception {
        // Given
        ChangePasswordRequest request = new ChangePasswordRequest(
                "password123",
                "newPassword456"
        );

        // When & Then
        mockMvc.perform(put("/api/users/password")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("パスワードを変更しました"));
    }

    @Test
    @DisplayName("現在のパスワードが間違っている場合パスワード変更に失敗する")
    void changePassword_WrongCurrentPassword_Fails() throws Exception {
        // Given
        ChangePasswordRequest request = new ChangePasswordRequest(
                "wrongPassword",
                "newPassword456"
        );

        // When & Then
        mockMvc.perform(put("/api/users/password")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("現在のパスワードが正しくありません"));
    }

    @Test
    @DisplayName("新しいパスワードが短すぎる場合パスワード変更に失敗する")
    void changePassword_NewPasswordTooShort_Fails() throws Exception {
        // Given
        ChangePasswordRequest request = new ChangePasswordRequest(
                "password123",
                "short"
        );

        // When & Then
        mockMvc.perform(put("/api/users/password")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.newPassword").exists());
    }

    @Test
    @DisplayName("認証なしでパスワード変更に失敗する")
    void changePassword_Unauthenticated_Fails() throws Exception {
        // Given
        ChangePasswordRequest request = new ChangePasswordRequest(
                "password123",
                "newPassword456"
        );

        // When & Then
        mockMvc.perform(put("/api/users/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}
