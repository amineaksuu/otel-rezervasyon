package com.otel.pricing;

import com.otel.model.Room;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * STRATEGY DESENİ (ekibin seçtiği ek desen #1)
 * Rezervasyon toplam tutarının nasıl hesaplanacağı değiştirilebilir bir algoritmadır.
 * Desen olmasaydı: ReservationService içinde "if (haftaSonu) ... else if (yaz) ..." zinciri büyürdü.
 */
public interface PricingStrategy {

    String getName();

    BigDecimal calculate(Room room, LocalDate checkIn, LocalDate checkOut);
}
