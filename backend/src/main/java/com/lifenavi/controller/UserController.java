package com.lifenavi.controller;

import com.lifenavi.dto.request.ChangePasswordRequest;
import com.lifenavi.dto.request.UpdateProfileRequest;
import com.lifenavi.dto.response.UserProfileResponse;
import com.lifenavi.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * ユーザーコントローラー
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    /**
     * プロフィール取得
     * @param authentication 認証情報
     * @return ユーザープロフィール
     */
    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponse> getProfile(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        log.info("GET /api/users/profile - userId: {}", userId);

        UserProfileResponse profile = userService.getProfile(userId);
        return ResponseEntity.ok(profile);
    }

    /**
     * プロフィール更新
     * @param request 更新リクエスト
     * @param authentication 認証情報
     * @return 更新後のプロフィール
     */
    @PutMapping("/profile")
    public ResponseEntity<UserProfileResponse> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        log.info("PUT /api/users/profile - userId: {}", userId);

        UserProfileResponse profile = userService.updateProfile(userId, request);
        return ResponseEntity.ok(profile);
    }

    /**
     * パスワード変更
     * @param request パスワード変更リクエスト
     * @param authentication 認証情報
     * @return 成功メッセージ
     */
    @PutMapping("/password")
    public ResponseEntity<Map<String, String>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        log.info("PUT /api/users/password - userId: {}", userId);

        userService.changePassword(userId, request);

        Map<String, String> response = new HashMap<>();
        response.put("message", "パスワードを変更しました");
        return ResponseEntity.ok(response);
    }
}
