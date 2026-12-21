package com.simitclient;

public enum SimitModule {
    FPS_MONITOR("FPS Monitor", true),
    KEYSTROKES("Keystrokes", true),
    CPS_COUNTER("CPS Counter", true),
    ARMOR_HUD("Armor HUD", true),
    TARGET_HUD("Target HUD", true),
    COORDINATES("Coordinates", true),
    FULLBRIGHT("Fullbright", false),
    ZOOM("Zoom", false),
    AUTO_MINER("Auto Miner", false);

    private final String title;
    private final boolean defaultEnabled;

    SimitModule(String title, boolean defaultEnabled) {
        this.title = title;
        this.defaultEnabled = defaultEnabled;
    }

    public String title() {
        return title;
    }

    public boolean defaultEnabled() {
        return defaultEnabled;
    }
}
