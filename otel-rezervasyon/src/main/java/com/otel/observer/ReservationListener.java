package com.otel.observer;

/** OBSERVER DESENİ - gözlemci arayüzü. */
public interface ReservationListener {
    void onReservationEvent(ReservationEvent event);
}
