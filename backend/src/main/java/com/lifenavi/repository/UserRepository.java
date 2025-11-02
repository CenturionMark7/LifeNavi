package com.lifenavi.repository;

import com.lifenavi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * ユーザーリポジトリ
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * メールアドレスでユーザーを検索
     * @param email メールアドレス
     * @return ユーザー（Optional）
     */
    Optional<User> findByEmail(String email);

    /**
     * メールアドレスの存在チェック
     * @param email メールアドレス
     * @return 存在する場合true
     */
    boolean existsByEmail(String email);

    /**
     * メールアドレスでユーザーを検索（論理削除されていないもの）
     * @param email メールアドレス
     * @return ユーザー（Optional）
     */
    Optional<User> findByEmailAndIsDeletedFalse(String email);

    /**
     * ユーザー名でユーザーを検索
     * @param username ユーザー名
     * @return ユーザー（Optional）
     */
    Optional<User> findByUsername(String username);
}
