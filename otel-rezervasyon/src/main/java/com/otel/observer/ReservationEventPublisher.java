package com.otel.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * OBSERVER DESENİ - yayıncı (Subject).
 * Rezervasyon oluşturma, iptal, check-in ve check-out olaylarını kayıtlı gözlemcilere duyurur.
 * Desen olmasaydı: ReservationService her işlemde oda durumunu, günlüğü, ekranları
 * tek tek kendisi güncellemek zorunda kalırdı (sıkı bağlılık).
 */
public class ReservationEventPublisher {

    private final List<ReservationListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(ReservationListener listener) {
        listeners.add(listener);
    }

    public void unsubscribe(ReservationListener listener) {
        listeners.remove(listener);
    }

    public void publish(ReservationEvent event) {
        for (ReservationListener l : listeners) {
            l.onReservationEvent(event);
        }
    }
}
