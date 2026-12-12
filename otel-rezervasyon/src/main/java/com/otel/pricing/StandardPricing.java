package com.otel.pricing;

import com.otel.model.Room;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Gece sayısı x gecelik fiyat. */
public class StandardPricing implements PricingStrategy {

    @Override
    public String getName() { return "Standart Fiyat"; }

    @Override
    public BigDecimal calculate(Room room, LocalDate checkIn, LocalDate checkOut) {
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        return room.getNightlyPrice().multiply(BigDecimal.valueOf(nights));
    }
}
