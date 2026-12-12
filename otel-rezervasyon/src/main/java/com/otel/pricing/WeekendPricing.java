package com.otel.pricing;

import com.otel.model.Room;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;

/** Cuma ve cumartesi geceleri %20 fazladır. */
public class WeekendPricing implements PricingStrategy {

    private static final BigDecimal WEEKEND_MULTIPLIER = new BigDecimal("1.20");

    @Override
    public String getName() { return "Hafta Sonu Fiyatı"; }

    @Override
    public BigDecimal calculate(Room room, LocalDate checkIn, LocalDate checkOut) {
        BigDecimal total = BigDecimal.ZERO;
        for (LocalDate night = checkIn; night.isBefore(checkOut); night = night.plusDays(1)) {
            DayOfWeek d = night.getDayOfWeek();
            boolean weekend = d == DayOfWeek.FRIDAY || d == DayOfWeek.SATURDAY;
            total = total.add(weekend ? room.getNightlyPrice().multiply(WEEKEND_MULTIPLIER)
                                      : room.getNightlyPrice());
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
