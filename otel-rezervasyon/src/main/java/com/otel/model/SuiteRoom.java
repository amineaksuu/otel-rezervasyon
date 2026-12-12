package com.otel.model;

public class SuiteRoom extends Room {
    @Override public RoomType getType() { return RoomType.SUITE; }
    @Override public int getDefaultCapacity() { return 4; }
    @Override public String getDefaultFeatures() { return "Salon, Jakuzi, Minibar, Deniz manzarası"; }
}
