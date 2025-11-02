package com.lifenavi.repository;

import com.lifenavi.entity.ExpenseCategory;
import com.lifenavi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 支出カテゴリRepository
 */
@Repository
public interface ExpenseCategoryRepository extends JpaRepository<ExpenseCategory, Long> {

    /**
     * ユーザーIDでカテゴリを検索（削除されていないもののみ、表示順）
     */
    List<ExpenseCategory> findByUserAndIsDeletedFalseOrderByDisplayOrderAsc(User user);

    /**
     * ユーザーIDとカテゴリIDで検索（削除されていないもののみ）
     */
    Optional<ExpenseCategory> findByIdAndUserAndIsDeletedFalse(Long id, User user);

    /**
     * ユーザーIDとカテゴリ名で検索（削除されていないもののみ）
     */
    Optional<ExpenseCategory> findByUserAndCategoryNameAndIsDeletedFalse(User user, String categoryName);

    /**
     * ユーザーのカテゴリ数をカウント（削除されていないもののみ）
     */
    long countByUserAndIsDeletedFalse(User user);
}
