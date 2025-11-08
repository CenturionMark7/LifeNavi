package com.lifenavi.demo;

import com.lifenavi.dto.MealRecordRequest;
import com.lifenavi.entity.enums.MealType;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * リフレクションのデモコード
 * Springがどうやってオブジェクトを自動生成・操作しているかを理解する
 */
public class ReflectionDemo {

    public static void main(String[] args) throws Exception {
        System.out.println("=== リフレクションデモ ===\n");

        // ==========================================
        // 1. 通常の方法（明示的）
        // ==========================================
        System.out.println("【1. 通常の方法】");
        MealRecordRequest normal = new MealRecordRequest();
        normal.setMealType(MealType.BREAKFAST);
        normal.setRecordedAt(LocalDateTime.now());
        normal.setNotes("通常の方法で設定");
        System.out.println("結果: " + normal);
        System.out.println();

        // ==========================================
        // 2. リフレクションを使った方法（Spring内部の処理）
        // ==========================================
        System.out.println("【2. リフレクションを使った方法（Spring内部の処理）】");

        // (1) クラス名から Class オブジェクトを取得
        Class<?> clazz = Class.forName("com.lifenavi.dto.MealRecordRequest");
        System.out.println("クラス名: " + clazz.getName());

        // (2) コンストラクタを取得してインスタンス生成
        Constructor<?> constructor = clazz.getDeclaredConstructor();  // 引数なしコンストラクタ
        Object instance = constructor.newInstance();  // ← new を使わずにインスタンス生成！
        System.out.println("インスタンス生成成功: " + instance.getClass().getSimpleName());

        // (3) フィールドを取得して値を設定
        Field mealTypeField = clazz.getDeclaredField("mealType");
        mealTypeField.setAccessible(true);  // private フィールドにアクセス可能にする
        mealTypeField.set(instance, MealType.LUNCH);  // ← setter を使わずに値を設定！

        Field recordedAtField = clazz.getDeclaredField("recordedAt");
        recordedAtField.setAccessible(true);
        recordedAtField.set(instance, LocalDateTime.now());

        Field notesField = clazz.getDeclaredField("notes");
        notesField.setAccessible(true);
        notesField.set(instance, "リフレクションで設定");

        System.out.println("結果: " + instance);
        System.out.println();

        // ==========================================
        // 3. クラスの構造を動的に調査
        // ==========================================
        System.out.println("【3. クラスの構造を動的に調査（Springが起動時に行う処理）】");

        System.out.println("\n■ フィールド一覧:");
        for (Field field : clazz.getDeclaredFields()) {
            System.out.println("  - " + field.getType().getSimpleName() + " " + field.getName());
        }

        System.out.println("\n■ メソッド一覧（Lombokが自動生成したもの含む）:");
        for (Method method : clazz.getDeclaredMethods()) {
            if (method.getName().startsWith("get") ||
                method.getName().startsWith("set") ||
                method.getName().equals("builder")) {
                System.out.println("  - " + method.getName() + "()");
            }
        }

        System.out.println("\n■ コンストラクタ一覧:");
        for (Constructor<?> ctor : clazz.getDeclaredConstructors()) {
            System.out.println("  - " + ctor.getName() + " (パラメータ数: " + ctor.getParameterCount() + ")");
        }

        // ==========================================
        // 4. JSONライブラリ（Jackson）の動作イメージ
        // ==========================================
        System.out.println("\n【4. JSONからJavaオブジェクトへの変換イメージ】");
        String json = """
                {
                    "mealType": "DINNER",
                    "recordedAt": "2025-11-08T18:30:00",
                    "notes": "夕食"
                }
                """;
        System.out.println("受信したJSON:");
        System.out.println(json);

        // 簡易的なJSON→Objectマッピングのイメージ
        Object jsonInstance = clazz.getDeclaredConstructor().newInstance();

        // JSONのキー名とフィールド名を照合して値を設定
        Field field1 = clazz.getDeclaredField("mealType");
        field1.setAccessible(true);
        field1.set(jsonInstance, MealType.DINNER);  // 実際はJSON文字列から変換

        Field field2 = clazz.getDeclaredField("notes");
        field2.setAccessible(true);
        field2.set(jsonInstance, "夕食");

        System.out.println("\n変換後のJavaオブジェクト:");
        System.out.println(jsonInstance);

        System.out.println("\n=== デモ終了 ===");
    }
}
