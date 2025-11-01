package com.lifenavi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 認証レスポンスDTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {

    /**
     * JWTトークン
     */
    private String token;

    /**
     * トークンタイプ（通常は"Bearer"）
     */
    @Builder.Default
    private String tokenType = "Bearer";

    /**
     * ユーザー情報
     */
    private UserResponse user;
}
