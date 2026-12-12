package com.otel.model;

public enum RoomType {
    STANDARD("Standart"), DELUXE("Deluxe"), SUITE("Suit");

    private final String displayName;

    RoomType(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }
}
