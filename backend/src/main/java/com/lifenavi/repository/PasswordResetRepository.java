package com.lifenavi.repository;

import com.lifenavi.entity.PasswordReset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * パスワードリセットリポジトリ
 */
@Repository
public interface PasswordResetRepository extends JpaRepository<PasswordReset, Long> {

    /**
     * ユーザーIDで有効なパスワードリセット情報を検索
     * @param userId ユーザーID
     * @param now 現在時刻
     * @return パスワードリセット情報のリスト
     */
    List<PasswordReset> findByUserIdAndIsUsedFalseAndExpiresAtAfter(Long userId, LocalDateTime now);

    /**
     * ユーザーIDで最新のパスワードリセット情報を検索
     * @param userId ユーザーID
     * @return パスワードリセット情報（Optional）
     */
    Optional<PasswordReset> findTopByUserIdOrderByCreatedAtDesc(Long userId);
}
