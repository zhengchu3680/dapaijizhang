package com.example.dapaijizhang.model;

public enum PublicTargetType {
    TABLE("台板"),
    TEA("茶"),
    MEAL("饭");

    private final String displayName;

    PublicTargetType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
