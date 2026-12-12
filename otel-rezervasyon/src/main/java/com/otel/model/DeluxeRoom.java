package com.otel.model;

public class DeluxeRoom extends Room {
    @Override public RoomType getType() { return RoomType.DELUXE; }
    @Override public int getDefaultCapacity() { return 3; }
    @Override public String getDefaultFeatures() { return "Klima, TV, Minibar, Balkon"; }
}
