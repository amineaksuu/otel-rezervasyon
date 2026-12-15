package com.otel.model;

import com.otel.state.ReservationState;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Ekran tabloları için rezervasyonun okunabilir hali:
 * müşteri adı, oda numarası ve ödenen tutar birleştirilmiş olarak gelir (JOIN sorgusu).
 */
public record ReservationView(
        int id,
        int customerId,
        String customerName,
        String customerNo,
        int roomId,
        String roomNumber,
        RoomType roomType,
        LocalDate checkIn,
        LocalDate checkOut,
        int guestCount,
        BigDecimal totalPrice,
        ReservationState state,
        BigDecimal paid) {

    public long nights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public BigDecimal remaining() {
        return totalPrice.subtract(paid).max(BigDecimal.ZERO);
    }

    public String paymentStatus() {
        if (paid.signum() == 0) return "Ödenmedi";
        return remaining().signum() == 0 ? "Ödendi" : "Kısmi ödendi";
    }
}
