package com.lifenavi.repository;

import com.lifenavi.entity.ExpenseCategory;
import com.lifenavi.entity.ExpenseItem;
import com.lifenavi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 支出項目Repository
 */
@Repository
public interface ExpenseItemRepository extends JpaRepository<ExpenseItem, Long> {

    /**
     * ユーザーIDで項目を検索（削除されていないもののみ、作成日順）
     */
    List<ExpenseItem> findByUserAndIsDeletedFalseOrderByCreatedAtDesc(User user);

    /**
     * ユーザーIDと項目IDで検索（削除されていないもののみ）
     */
    Optional<ExpenseItem> findByIdAndUserAndIsDeletedFalse(Long id, User user);

    /**
     * ユーザーIDと項目名で検索（削除されていないもののみ）
     */
    Optional<ExpenseItem> findByUserAndItemNameAndIsDeletedFalse(User user, String itemName);

    /**
     * ユーザーIDとカテゴリIDで項目を検索
     */
    List<ExpenseItem> findByUserAndCategoryAndIsDeletedFalse(User user, ExpenseCategory category);

    /**
     * カテゴリ未設定の項目を検索
     */
    List<ExpenseItem> findByUserAndCategoryIsNullAndIsDeletedFalseOrderByCreatedAtDesc(User user);

    /**
     * 項目名で部分一致検索
     */
    List<ExpenseItem> findByUserAndItemNameContainingAndIsDeletedFalse(User user, String keyword);
}
