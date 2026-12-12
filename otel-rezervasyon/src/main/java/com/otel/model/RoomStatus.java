package com.otel.model;

public enum RoomStatus {
    AVAILABLE("Müsait"), RESERVED("Rezerve"), OCCUPIED("Dolu"),
    CLEANING("Temizlikte"), MAINTENANCE("Bakımda");

    private final String displayName;

    RoomStatus(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }
}
