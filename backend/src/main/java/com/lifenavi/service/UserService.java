package com.lifenavi.service;

import com.lifenavi.dto.request.ChangePasswordRequest;
import com.lifenavi.dto.request.UpdateProfileRequest;
import com.lifenavi.dto.response.UserProfileResponse;
import com.lifenavi.entity.User;
import com.lifenavi.entity.UserProfile;
import com.lifenavi.exception.BadRequestException;
import com.lifenavi.exception.ResourceNotFoundException;
import com.lifenavi.repository.UserProfileRepository;
import com.lifenavi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

/**
 * ユーザーサービス
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * プロフィール取得
     * @param userId ユーザーID
     * @return ユーザープロフィール
     */
    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(Long userId) {
        log.info("Getting profile for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        if (user.getIsDeleted()) {
            throw new ResourceNotFoundException("ユーザーが見つかりません");
        }

        UserProfile userProfile = userProfileRepository.findByUserId(userId)
                .orElse(null);

        return UserProfileResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .gender(user.getGender())
                .birthDate(user.getBirthDate())
                .activityLevel(userProfile != null ? userProfile.getActivityLevel() : null)
                .bmr(null) // 基礎代謝は将来的にbody_measurementsから取得
                .build();
    }

    /**
     * プロフィール更新
     * @param userId ユーザーID
     * @param request 更新リクエスト
     * @return 更新後のプロフィール
     */
    @Transactional
    public UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        log.info("Updating profile for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        if (user.getIsDeleted()) {
            throw new ResourceNotFoundException("ユーザーが見つかりません");
        }

        // ユーザー名更新
        user.setUsername(request.getUsername());
        userRepository.save(user);

        // プロフィール更新
        UserProfile userProfile = userProfileRepository.findByUserId(userId)
                .orElseGet(() -> {
                    UserProfile newProfile = UserProfile.builder()
                            .user(user)
                            .build();
                    return newProfile;
                });

        if (request.getActivityLevel() != null) {
            userProfile.setActivityLevel(request.getActivityLevel());
            userProfile.setActivityLevelUpdatedAt(LocalDateTime.now());
        }

        userProfileRepository.save(userProfile);

        log.info("Profile updated successfully for user: {}", userId);

        return UserProfileResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .gender(user.getGender())
                .birthDate(user.getBirthDate())
                .activityLevel(userProfile.getActivityLevel())
                .bmr(null)
                .build();
    }

    /**
     * パスワード変更
     * @param userId ユーザーID
     * @param request パスワード変更リクエスト
     */
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        log.info("Changing password for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));

        if (user.getIsDeleted()) {
            throw new ResourceNotFoundException("ユーザーが見つかりません");
        }

        // 現在のパスワード確認
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            log.warn("Failed password change attempt for user: {}", userId);
            throw new BadRequestException("現在のパスワードが正しくありません");
        }

        // 新しいパスワードが現在のパスワードと同じでないことを確認
        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            throw new BadRequestException("新しいパスワードは現在のパスワードと異なるものを設定してください");
        }

        // パスワード更新
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        log.info("Password changed successfully for user: {}", userId);
    }

    /**
     * 年齢を計算
     * @param birthDate 生年月日
     * @return 年齢
     */
    private int calculateAge(LocalDate birthDate) {
        return Period.between(birthDate, LocalDate.now()).getYears();
    }

    /**
     * 基礎代謝量（BMR）を計算
     * Harris-Benedict式を使用
     *
     * @param gender 性別
     * @param age 年齢
     * @param heightCm 身長（cm）
     * @param weightKg 体重（kg）
     * @return 基礎代謝量（kcal）
     */
    public int calculateBMR(String gender, int age, double heightCm, double weightKg) {
        double bmr;

        if ("MALE".equals(gender)) {
            // 男性: BMR = 88.362 + (13.397 × 体重kg) + (4.799 × 身長cm) - (5.677 × 年齢)
            bmr = 88.362 + (13.397 * weightKg) + (4.799 * heightCm) - (5.677 * age);
        } else {
            // 女性: BMR = 447.593 + (9.247 × 体重kg) + (3.098 × 身長cm) - (4.330 × 年齢)
            bmr = 447.593 + (9.247 * weightKg) + (3.098 * heightCm) - (4.330 * age);
        }

        return (int) Math.round(bmr);
    }
}
