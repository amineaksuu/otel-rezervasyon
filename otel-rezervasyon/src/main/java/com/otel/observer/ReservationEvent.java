package com.otel.observer;

import com.otel.model.Reservation;

public record ReservationEvent(ReservationEventType type, Reservation reservation) { }
