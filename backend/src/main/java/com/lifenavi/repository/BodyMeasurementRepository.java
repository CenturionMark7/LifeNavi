package com.lifenavi.repository;

import com.lifenavi.entity.BodyMeasurement;
import com.lifenavi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 身体測定Repository
 */
@Repository
public interface BodyMeasurementRepository extends JpaRepository<BodyMeasurement, Long> {

    /**
     * ユーザーIDで身体測定を検索（新しい順）
     */
    List<BodyMeasurement> findByUserOrderByMeasuredDateDesc(User user);

    /**
     * ユーザーIDと測定日範囲で検索
     */
    List<BodyMeasurement> findByUserAndMeasuredDateBetweenOrderByMeasuredDateAsc(
            User user, LocalDate startDate, LocalDate endDate);

    /**
     * ユーザーIDと身体測定IDで検索
     */
    Optional<BodyMeasurement> findByIdAndUser(Long id, User user);

    /**
     * ユーザーの最新の身体測定を取得
     */
    Optional<BodyMeasurement> findFirstByUserOrderByMeasuredDateDesc(User user);

    /**
     * ユーザーの特定日の身体測定を取得
     */
    Optional<BodyMeasurement> findByUserAndMeasuredDate(User user, LocalDate measuredDate);

    /**
     * ユーザーの身体測定数をカウント
     */
    long countByUser(User user);

    /**
     * 指定期間内の平均体重を計算
     */
    @Query("SELECT AVG(bm.weight) FROM BodyMeasurement bm WHERE bm.user = :user " +
           "AND bm.measuredDate BETWEEN :startDate AND :endDate")
    Double getAverageWeightBetweenDates(@Param("user") User user,
                                        @Param("startDate") LocalDate startDate,
                                        @Param("endDate") LocalDate endDate);

    /**
     * 指定期間内の平均BMIを計算
     */
    @Query("SELECT AVG(bm.bmi) FROM BodyMeasurement bm WHERE bm.user = :user " +
           "AND bm.measuredDate BETWEEN :startDate AND :endDate")
    Double getAverageBmiBetweenDates(@Param("user") User user,
                                     @Param("startDate") LocalDate startDate,
                                     @Param("endDate") LocalDate endDate);
}
