package com.fogoltor.module;

public enum Category {
    HUD("HUD"),
    VISUALS("Visuals"),
    WORLD("World"),
    CLIENT("Client");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
