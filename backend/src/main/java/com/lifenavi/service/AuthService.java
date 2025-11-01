package com.lifenavi.service;

import com.lifenavi.dto.request.LoginRequest;
import com.lifenavi.dto.request.RegisterRequest;
import com.lifenavi.dto.response.AuthResponse;
import com.lifenavi.dto.response.UserResponse;
import com.lifenavi.entity.User;
import com.lifenavi.entity.UserProfile;
import com.lifenavi.exception.BadRequestException;
import com.lifenavi.exception.ResourceNotFoundException;
import com.lifenavi.repository.UserProfileRepository;
import com.lifenavi.repository.UserRepository;
import com.lifenavi.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 認証サービス
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * ログイン処理
     * @param request ログインリクエスト
     * @return 認証レスポンス（トークンとユーザー情報）
     */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt for email: {}", request.getEmail());

        // ユーザーを検索（論理削除されていないもの）
        User user = userRepository.findByEmailAndIsDeletedFalse(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("メールアドレスまたはパスワードが正しくありません"));

        // パスワード検証
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            log.warn("Failed login attempt for email: {}", request.getEmail());
            throw new BadRequestException("メールアドレスまたはパスワードが正しくありません");
        }

        // JWTトークン生成
        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail());

        log.info("User logged in successfully: {}", user.getEmail());

        return AuthResponse.builder()
                .token(token)
                .user(convertToUserResponse(user))
                .build();
    }

    /**
     * ユーザー登録処理
     * @param request 登録リクエスト
     * @return 認証レスポンス（トークンとユーザー情報）
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Registration attempt for email: {}", request.getEmail());

        // メールアドレスの重複チェック
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Email already exists: {}", request.getEmail());
            throw new BadRequestException("このメールアドレスは既に登録されています");
        }

        // ユーザー作成
        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .username(request.getUsername())
                .gender(request.getGender())
                .birthDate(request.getBirthDate())
                .isDeleted(false)
                .build();

        user = userRepository.save(user);

        // ユーザープロフィール作成
        UserProfile userProfile = UserProfile.builder()
                .user(user)
                .build();

        userProfileRepository.save(userProfile);

        // JWTトークン生成
        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail());

        log.info("User registered successfully: {}", user.getEmail());

        return AuthResponse.builder()
                .token(token)
                .user(convertToUserResponse(user))
                .build();
    }

    /**
     * UserエンティティをUserResponseに変換
     * @param user ユーザーエンティティ
     * @return ユーザーレスポンスDTO
     */
    private UserResponse convertToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .gender(user.getGender())
                .birthDate(user.getBirthDate())
                .build();
    }
}
