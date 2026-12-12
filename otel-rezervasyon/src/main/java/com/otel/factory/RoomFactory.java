package com.otel.factory;

import com.otel.model.DeluxeRoom;
import com.otel.model.Room;
import com.otel.model.RoomType;
import com.otel.model.StandardRoom;
import com.otel.model.SuiteRoom;

import java.util.Map;
import java.util.function.Supplier;

/**
 * FACTORY DESENİ (ikinci kullanım)
 * Oda tipine göre doğru Room alt sınıfını üretir. Hem DAO (veritabanından okurken)
 * hem de personelin "yeni oda" ekranı (varsayılan kapasite/özellikleri doldurmak için) kullanır.
 */
public final class RoomFactory {

    private static final Map<RoomType, Supplier<Room>> CREATORS = Map.of(
            RoomType.STANDARD, StandardRoom::new,
            RoomType.DELUXE, DeluxeRoom::new,
            RoomType.SUITE, SuiteRoom::new
    );

    private RoomFactory() { }

    public static Room create(RoomType type) {
        Supplier<Room> creator = CREATORS.get(type);
        if (creator == null) {
            throw new IllegalArgumentException("Desteklenmeyen oda tipi: " + type);
        }
        return creator.get();
    }

    /** Yeni oda formu için tipin varsayılan değerleriyle doldurulmuş oda üretir. */
    public static Room createWithDefaults(RoomType type) {
        Room room = create(type);
        room.setCapacity(room.getDefaultCapacity());
        room.setFeatures(room.getDefaultFeatures());
        return room;
    }
}
