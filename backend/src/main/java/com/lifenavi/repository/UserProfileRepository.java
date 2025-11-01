package com.lifenavi.repository;

import com.lifenavi.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * ユーザープロフィールリポジトリ
 */
@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    /**
     * ユーザーIDでプロフィールを検索
     * @param userId ユーザーID
     * @return ユーザープロフィール（Optional）
     */
    Optional<UserProfile> findByUserId(Long userId);
}
