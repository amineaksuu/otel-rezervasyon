package com.otel.model;

public class StandardRoom extends Room {
    @Override public RoomType getType() { return RoomType.STANDARD; }
    @Override public int getDefaultCapacity() { return 2; }
    @Override public String getDefaultFeatures() { return "Klima, TV"; }
}
