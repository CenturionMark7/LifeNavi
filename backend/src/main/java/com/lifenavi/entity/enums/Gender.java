package com.lifenavi.entity.enums;

/**
 * 性別を表すEnum
 */
public enum Gender {
    MALE("男性"),
    FEMALE("女性"),
    OTHER("その他");

    private final String displayName;

    Gender(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
