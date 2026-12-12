package com.otel.pricing;

import com.otel.model.Room;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Month;
import java.util.EnumSet;
import java.util.Set;

/** Haziran-Ağustos arası geceler %30 fazladır. */
public class SeasonalPricing implements PricingStrategy {

    private static final Set<Month> HIGH_SEASON = EnumSet.of(Month.JUNE, Month.JULY, Month.AUGUST);
    private static final BigDecimal SEASON_MULTIPLIER = new BigDecimal("1.30");

    @Override
    public String getName() { return "Sezon Fiyatı"; }

    @Override
    public BigDecimal calculate(Room room, LocalDate checkIn, LocalDate checkOut) {
        BigDecimal total = BigDecimal.ZERO;
        for (LocalDate night = checkIn; night.isBefore(checkOut); night = night.plusDays(1)) {
            boolean high = HIGH_SEASON.contains(night.getMonth());
            total = total.add(high ? room.getNightlyPrice().multiply(SEASON_MULTIPLIER)
                                   : room.getNightlyPrice());
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
