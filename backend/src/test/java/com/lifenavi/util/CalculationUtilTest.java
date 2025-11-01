package com.lifenavi.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CalculationUtilの単体テスト
 *
 * @author Claude (Anthropic)
 * @version 1.0
 */
@DisplayName("CalculationUtil 単体テスト")
class CalculationUtilTest {

    @Test
    @DisplayName("BMI計算: 正常系 - 標準的な値")
    void testCalculateBMI_Normal() {
        // 身長160cm、体重60kg → BMI = 60 / (1.6 * 1.6) = 23.44
        double bmi = CalculationUtil.calculateBMI(160, 60);
        assertEquals(23.44, bmi, 0.01);
    }

    @ParameterizedTest
    @CsvSource({
        "170, 65, 22.49",  // 身長170cm、体重65kg
        "175, 70, 22.86",  // 身長175cm、体重70kg
        "180, 80, 24.69",  // 身長180cm、体重80kg
        "155, 50, 20.81"   // 身長155cm、体重50kg
    })
    @DisplayName("BMI計算: 正常系 - パラメータ化テスト")
    void testCalculateBMI_ParameterizedTest(double height, double weight, double expectedBMI) {
        double bmi = CalculationUtil.calculateBMI(height, weight);
        assertEquals(expectedBMI, bmi, 0.01);
    }

    @Test
    @DisplayName("BMI計算: 異常系 - 身長が0以下")
    void testCalculateBMI_InvalidHeight() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            CalculationUtil.calculateBMI(0, 60);
        });
        assertEquals("身長と体重は0より大きい値である必要があります", exception.getMessage());
    }

    @Test
    @DisplayName("BMI計算: 異常系 - 体重が0以下")
    void testCalculateBMI_InvalidWeight() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            CalculationUtil.calculateBMI(170, -10);
        });
        assertEquals("身長と体重は0より大きい値である必要があります", exception.getMessage());
    }

    @Test
    @DisplayName("基礎代謝量計算: 正常系 - 男性")
    void testCalculateBMR_Male() {
        // 男性、身長170cm、体重65kg、30歳
        // BMR = 88.362 + (13.397 × 65) + (4.799 × 170) - (5.677 × 30)
        //     = 88.362 + 870.805 + 815.83 - 170.31 = 1604.687 ≒ 1605
        int bmr = CalculationUtil.calculateBMR(true, 170, 65, 30);
        assertEquals(1605, bmr);
    }

    @Test
    @DisplayName("基礎代謝量計算: 正常系 - 女性")
    void testCalculateBMR_Female() {
        // 女性、身長160cm、体重55kg、25歳
        // BMR = 447.593 + (9.247 × 55) + (3.098 × 160) - (4.330 × 25)
        //     = 447.593 + 508.585 + 495.68 - 108.25 = 1343.608 ≒ 1344
        int bmr = CalculationUtil.calculateBMR(false, 160, 55, 25);
        assertEquals(1344, bmr);
    }

    @ParameterizedTest
    @CsvSource({
        "true, 180, 75, 25, 1790",   // 男性
        "false, 165, 58, 28, 1368"   // 女性
    })
    @DisplayName("基礎代謝量計算: 正常系 - パラメータ化テスト")
    void testCalculateBMR_ParameterizedTest(boolean isMale, double height, double weight, int age, int expectedBMR) {
        int bmr = CalculationUtil.calculateBMR(isMale, height, weight, age);
        assertEquals(expectedBMR, bmr, 1); // 誤差±1kcal
    }

    @Test
    @DisplayName("基礎代謝量計算: 異常系 - 年齢が0以下")
    void testCalculateBMR_InvalidAge() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            CalculationUtil.calculateBMR(true, 170, 65, 0);
        });
        assertEquals("身長、体重、年齢は0より大きい値である必要があります", exception.getMessage());
    }

    @Test
    @DisplayName("カロリー計算: 正常系")
    void testCalculateCalories_Normal() {
        // タンパク質20g、脂質10g、炭水化物50g
        // カロリー = (20 × 4) + (10 × 9) + (50 × 4) = 80 + 90 + 200 = 370kcal
        int calories = CalculationUtil.calculateCalories(20, 10, 50);
        assertEquals(370, calories);
    }

    @ParameterizedTest
    @CsvSource({
        "25, 15, 60, 475",  // タンパク質25g、脂質15g、炭水化物60g
        "30, 20, 70, 540",  // タンパク質30g、脂質20g、炭水化物70g
        "15, 5, 40, 265"    // タンパク質15g、脂質5g、炭水化物40g
    })
    @DisplayName("カロリー計算: 正常系 - パラメータ化テスト")
    void testCalculateCalories_ParameterizedTest(double protein, double fat, double carbs, int expectedCalories) {
        int calories = CalculationUtil.calculateCalories(protein, fat, carbs);
        assertEquals(expectedCalories, calories);
    }

    @Test
    @DisplayName("カロリー計算: 正常系 - 0の場合")
    void testCalculateCalories_Zero() {
        int calories = CalculationUtil.calculateCalories(0, 0, 0);
        assertEquals(0, calories);
    }
}
