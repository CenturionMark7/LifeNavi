package com.lifenavi.security.jwt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JwtTokenProviderのテスト
 */
class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    private static final String TEST_SECRET = "LifeNaviTestSecretKeyForJWT2025ThisIsA64CharacterLongSecretKeyForHS512";
    private static final long TEST_EXPIRATION_MS = 3600000; // 1時間

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider(TEST_SECRET, TEST_EXPIRATION_MS);
    }

    @Test
    @DisplayName("JWTトークンの生成に成功する")
    void generateToken_Success() {
        // Given
        Long userId = 1L;
        String email = "test@example.com";

        // When
        String token = jwtTokenProvider.generateToken(userId, email);

        // Then
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.split("\\.").length == 3); // Header.Payload.Signature
    }

    @Test
    @DisplayName("JWTトークンからユーザーIDを取得できる")
    void getUserIdFromToken_Success() {
        // Given
        Long userId = 1L;
        String email = "test@example.com";
        String token = jwtTokenProvider.generateToken(userId, email);

        // When
        Long extractedUserId = jwtTokenProvider.getUserIdFromToken(token);

        // Then
        assertEquals(userId, extractedUserId);
    }

    @Test
    @DisplayName("有効なJWTトークンの検証に成功する")
    void validateToken_ValidToken_ReturnsTrue() {
        // Given
        Long userId = 1L;
        String email = "test@example.com";
        String token = jwtTokenProvider.generateToken(userId, email);

        // When
        boolean isValid = jwtTokenProvider.validateToken(token);

        // Then
        assertTrue(isValid);
    }

    @Test
    @DisplayName("不正な形式のJWTトークンの検証に失敗する")
    void validateToken_InvalidToken_ReturnsFalse() {
        // Given
        String invalidToken = "invalid.token.format";

        // When
        boolean isValid = jwtTokenProvider.validateToken(invalidToken);

        // Then
        assertFalse(isValid);
    }

    @Test
    @DisplayName("空のJWTトークンの検証に失敗する")
    void validateToken_EmptyToken_ReturnsFalse() {
        // Given
        String emptyToken = "";

        // When
        boolean isValid = jwtTokenProvider.validateToken(emptyToken);

        // Then
        assertFalse(isValid);
    }

    @Test
    @DisplayName("異なるユーザーIDで生成されたトークンは異なる")
    void generateToken_DifferentUserIds_DifferentTokens() {
        // Given
        Long userId1 = 1L;
        Long userId2 = 2L;
        String email = "test@example.com";

        // When
        String token1 = jwtTokenProvider.generateToken(userId1, email);
        String token2 = jwtTokenProvider.generateToken(userId2, email);

        // Then
        assertNotEquals(token1, token2);
    }
}
