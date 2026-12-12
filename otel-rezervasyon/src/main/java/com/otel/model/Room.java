package com.otel.model;

import java.math.BigDecimal;

/**
 * ABSTRACT CLASS #2
 * Tüm oda tiplerinin ortak özellikleri (numara, kapasite, fiyat, durum) ve
 * ortak davranışı (kapasite kontrolü) burada; tipe özgü bilgiler alt sınıflarda.
 */
public abstract class Room {

    private int id;
    private String roomNumber;
    private int capacity;
    private BigDecimal nightlyPrice;
    private String features;
    private RoomStatus status = RoomStatus.AVAILABLE;

    public abstract RoomType getType();

    /** Yeni oda oluşturulurken önerilen varsayılan kapasite. */
    public abstract int getDefaultCapacity();

    /** Yeni oda oluşturulurken önerilen varsayılan özellikler. */
    public abstract String getDefaultFeatures();

    /** İş kuralı: kişi sayısı oda kapasitesini aşamaz. */
    public boolean canAccommodate(int guestCount) {
        return guestCount > 0 && guestCount <= capacity;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public BigDecimal getNightlyPrice() { return nightlyPrice; }
    public void setNightlyPrice(BigDecimal nightlyPrice) { this.nightlyPrice = nightlyPrice; }
    public String getFeatures() { return features; }
    public void setFeatures(String features) { this.features = features; }
    public RoomStatus getStatus() { return status; }
    public void setStatus(RoomStatus status) { this.status = status; }
}
