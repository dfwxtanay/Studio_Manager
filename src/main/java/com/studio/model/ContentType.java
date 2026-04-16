package com.studio.model;

// Enum - TYPE OF VIDEO CONTENT
public enum ContentType {
    SHORT_FORM("Short Form"),
    LONG_FORM("Long Form"),
    DOCUMENTARY("Documentary"),
    PODCAST("Podcast");

    private final String displayName;

    ContentType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
