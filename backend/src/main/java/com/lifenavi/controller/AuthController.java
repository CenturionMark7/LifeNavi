package com.lifenavi.controller;

import com.lifenavi.dto.request.LoginRequest;
import com.lifenavi.dto.request.RegisterRequest;
import com.lifenavi.dto.response.AuthResponse;
import com.lifenavi.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 認証コントローラー
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    /**
     * ログイン
     * @param request ログインリクエスト
     * @return 認証レスポンス
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("POST /api/auth/login - email: {}", request.getEmail());
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    /**
     * ユーザー登録
     * @param request 登録リクエスト
     * @return 認証レスポンス
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("POST /api/auth/register - email: {}", request.getEmail());
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * ログアウト
     * （JWTはステートレスなので、クライアント側でトークンを削除するだけ）
     * @return 成功メッセージ
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        log.info("POST /api/auth/logout");
        Map<String, String> response = new HashMap<>();
        response.put("message", "ログアウトしました");
        return ResponseEntity.ok(response);
    }
}
