package com.lifenavi.util;

/**
 * 計算用ユーティリティクラス
 *
 * @author Claude (Anthropic)
 * @version 1.0
 */
public class CalculationUtil {

    /**
     * BMI（Body Mass Index）を計算する
     *
     * @param heightCm 身長（cm）
     * @param weightKg 体重（kg）
     * @return BMI値
     * @throws IllegalArgumentException 身長または体重が0以下の場合
     */
    public static double calculateBMI(double heightCm, double weightKg) {
        if (heightCm <= 0 || weightKg <= 0) {
            throw new IllegalArgumentException("身長と体重は0より大きい値である必要があります");
        }

        double heightM = heightCm / 100.0;
        double bmi = weightKg / (heightM * heightM);

        // 小数点第2位まで四捨五入
        return Math.round(bmi * 100.0) / 100.0;
    }

    /**
     * 基礎代謝量（BMR）を計算する（Harris-Benedict式）
     * 男性: BMR = 88.362 + (13.397 × 体重kg) + (4.799 × 身長cm) - (5.677 × 年齢)
     * 女性: BMR = 447.593 + (9.247 × 体重kg) + (3.098 × 身長cm) - (4.330 × 年齢)
     *
     * @param isMale   性別（true: 男性、false: 女性）
     * @param heightCm 身長（cm）
     * @param weightKg 体重（kg）
     * @param age      年齢
     * @return 基礎代謝量（kcal）
     * @throws IllegalArgumentException パラメータが不正な場合
     */
    public static int calculateBMR(boolean isMale, double heightCm, double weightKg, int age) {
        if (heightCm <= 0 || weightKg <= 0 || age <= 0) {
            throw new IllegalArgumentException("身長、体重、年齢は0より大きい値である必要があります");
        }

        double bmr;
        if (isMale) {
            bmr = 88.362 + (13.397 * weightKg) + (4.799 * heightCm) - (5.677 * age);
        } else {
            bmr = 447.593 + (9.247 * weightKg) + (3.098 * heightCm) - (4.330 * age);
        }

        return (int) Math.round(bmr);
    }

    /**
     * PFC（タンパク質・脂質・炭水化物）バランスのカロリーを計算する
     *
     * @param proteinG タンパク質（g）
     * @param fatG     脂質（g）
     * @param carbsG   炭水化物（g）
     * @return 総カロリー（kcal）
     */
    public static int calculateCalories(double proteinG, double fatG, double carbsG) {
        // タンパク質: 4kcal/g, 脂質: 9kcal/g, 炭水化物: 4kcal/g
        double calories = (proteinG * 4) + (fatG * 9) + (carbsG * 4);
        return (int) Math.round(calories);
    }

    private CalculationUtil() {
        // ユーティリティクラスのためインスタンス化を防ぐ
    }
}
