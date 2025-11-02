package com.lifenavi.entity.enums;

/**
 * 目標タイプを表すEnum
 */
public enum GoalType {
    WEIGHT_LOSS("減量"),
    WEIGHT_GAIN("増量"),
    MUSCLE_GAIN("筋肉増量"),
    MAINTENANCE("維持");

    private final String displayName;

    GoalType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
