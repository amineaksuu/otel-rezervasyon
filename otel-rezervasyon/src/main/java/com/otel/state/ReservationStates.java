package com.otel.state;

import java.util.Map;
import java.util.function.Supplier;

/** Veritabanından okunan durum kodunu doğru durum nesnesine çevirir. */
public final class ReservationStates {

    private static final Map<String, Supplier<ReservationState>> REGISTRY = Map.of(
            "CONFIRMED", ConfirmedState::new,
            "CHECKED_IN", CheckedInState::new,
            "CHECKED_OUT", CheckedOutState::new,
            "CANCELLED", CancelledState::new
    );

    private ReservationStates() { }

    public static ReservationState fromCode(String code) {
        Supplier<ReservationState> s = REGISTRY.get(code);
        if (s == null) {
            throw new IllegalArgumentException("Bilinmeyen rezervasyon durumu: " + code);
        }
        return s.get();
    }
}
