package com.lifenavi.repository;

import com.lifenavi.entity.Expense;
import com.lifenavi.entity.ExpenseCategory;
import com.lifenavi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 支出Repository
 */
@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    /**
     * ユーザーIDで支出を検索（削除されていないもののみ、支出日降順）
     */
    List<Expense> findByUserAndIsDeletedFalseOrderByExpenseDateDesc(User user);

    /**
     * ユーザーIDと支出IDで検索（削除されていないもののみ）
     */
    Optional<Expense> findByIdAndUserAndIsDeletedFalse(Long id, User user);

    /**
     * ユーザーIDと日付範囲で検索（削除されていないもののみ）
     */
    List<Expense> findByUserAndExpenseDateBetweenAndIsDeletedFalseOrderByExpenseDateAsc(
            User user, LocalDate startDate, LocalDate endDate);

    /**
     * ユーザーIDとカテゴリで検索
     */
    List<Expense> findByUserAndCategoryAndIsDeletedFalseOrderByExpenseDateDesc(
            User user, ExpenseCategory category);

    /**
     * カテゴリ未設定の支出を検索
     */
    List<Expense> findByUserAndCategoryIsNullAndIsDeletedFalseOrderByExpenseDateDesc(User user);

    /**
     * 特定期間の合計金額を計算
     */
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user = :user " +
           "AND e.expenseDate BETWEEN :startDate AND :endDate " +
           "AND e.isDeleted = false")
    BigDecimal sumAmountByUserAndDateRange(@Param("user") User user,
                                           @Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate);

    /**
     * 特定期間・カテゴリ別の合計金額を計算
     */
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user = :user " +
           "AND e.category = :category " +
           "AND e.expenseDate BETWEEN :startDate AND :endDate " +
           "AND e.isDeleted = false")
    BigDecimal sumAmountByUserAndCategoryAndDateRange(@Param("user") User user,
                                                      @Param("category") ExpenseCategory category,
                                                      @Param("startDate") LocalDate startDate,
                                                      @Param("endDate") LocalDate endDate);

    /**
     * 特定期間の支出数をカウント
     */
    long countByUserAndExpenseDateBetweenAndIsDeletedFalse(
            User user, LocalDate startDate, LocalDate endDate);

    /**
     * 特定年月の支出を取得
     */
    @Query("SELECT e FROM Expense e WHERE e.user = :user " +
           "AND YEAR(e.expenseDate) = :year " +
           "AND MONTH(e.expenseDate) = :month " +
           "AND e.isDeleted = false " +
           "ORDER BY e.expenseDate DESC")
    List<Expense> findByUserAndYearAndMonth(@Param("user") User user,
                                            @Param("year") int year,
                                            @Param("month") int month);
}
