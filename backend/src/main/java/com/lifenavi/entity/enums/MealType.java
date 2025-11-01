package com.lifenavi.entity.enums;

/**
 * 食事タイプを表すEnum
 */
public enum MealType {
    BREAKFAST("朝食"),
    LUNCH("昼食"),
    DINNER("夕食"),
    SNACK("間食");

    private final String displayName;

    MealType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
