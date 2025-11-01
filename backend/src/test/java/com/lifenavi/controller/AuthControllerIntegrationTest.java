package com.lifenavi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lifenavi.dto.request.LoginRequest;
import com.lifenavi.dto.request.RegisterRequest;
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
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * AuthControllerの統合テスト
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        // テストごとにデータベースをクリーンアップ
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("ユーザー登録に成功する")
    void register_Success() throws Exception {
        // Given
        RegisterRequest request = new RegisterRequest(
                "newuser@example.com",
                "password123",
                "New User",
                Gender.MALE,
                LocalDate.of(1990, 1, 1)
        );

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.email").value("newuser@example.com"))
                .andExpect(jsonPath("$.user.username").value("New User"))
                .andExpect(jsonPath("$.user.gender").value("MALE"));
    }

    @Test
    @DisplayName("既存のメールアドレスでユーザー登録に失敗する")
    void register_EmailAlreadyExists_Fails() throws Exception {
        // Given - 先に1人登録
        RegisterRequest firstRequest = new RegisterRequest(
                "existing@example.com",
                "password123",
                "Existing User",
                Gender.FEMALE,
                LocalDate.of(1990, 1, 1)
        );

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(firstRequest)));

        // 同じメールアドレスで再度登録
        RegisterRequest secondRequest = new RegisterRequest(
                "existing@example.com",
                "password456",
                "Another User",
                Gender.MALE,
                LocalDate.of(1995, 5, 5)
        );

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(secondRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("このメールアドレスは既に登録されています"));
    }

    @Test
    @DisplayName("バリデーションエラー - メールアドレスが不正")
    void register_InvalidEmail_Fails() throws Exception {
        // Given
        RegisterRequest request = new RegisterRequest(
                "invalid-email",
                "password123",
                "Test User",
                Gender.MALE,
                LocalDate.of(1990, 1, 1)
        );

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    @DisplayName("バリデーションエラー - パスワードが短すぎる")
    void register_PasswordTooShort_Fails() throws Exception {
        // Given
        RegisterRequest request = new RegisterRequest(
                "test@example.com",
                "short",
                "Test User",
                Gender.MALE,
                LocalDate.of(1990, 1, 1)
        );

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    @DisplayName("ログインに成功する")
    void login_Success() throws Exception {
        // Given - 先にユーザーを登録
        RegisterRequest registerRequest = new RegisterRequest(
                "login@example.com",
                "password123",
                "Login User",
                Gender.MALE,
                LocalDate.of(1990, 1, 1)
        );

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)));

        // ログインリクエスト
        LoginRequest loginRequest = new LoginRequest("login@example.com", "password123");

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.email").value("login@example.com"));
    }

    @Test
    @DisplayName("存在しないユーザーでログインに失敗する")
    void login_UserNotFound_Fails() throws Exception {
        // Given
        LoginRequest loginRequest = new LoginRequest("notfound@example.com", "password123");

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("メールアドレスまたはパスワードが正しくありません"));
    }

    @Test
    @DisplayName("パスワードが間違っている場合ログインに失敗する")
    void login_WrongPassword_Fails() throws Exception {
        // Given - 先にユーザーを登録
        RegisterRequest registerRequest = new RegisterRequest(
                "user@example.com",
                "correctpassword",
                "Test User",
                Gender.MALE,
                LocalDate.of(1990, 1, 1)
        );

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)));

        // 間違ったパスワードでログイン
        LoginRequest loginRequest = new LoginRequest("user@example.com", "wrongpassword");

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("メールアドレスまたはパスワードが正しくありません"));
    }

    @Test
    @DisplayName("ログアウトに成功する")
    void logout_Success() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("ログアウトしました"));
    }
}
