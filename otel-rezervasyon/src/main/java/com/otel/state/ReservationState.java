package com.otel.state;

import com.otel.model.Reservation;

/**
 * STATE DESENİ - soyut durum (aynı zamanda ABSTRACT CLASS #3).
 * Varsayılan olarak her geçiş "geçersiz" kabul edilir; her somut durum
 * yalnızca kendisi için anlamlı olan geçişleri override eder.
 *
 *   CONFIRMED --checkIn--> CHECKED_IN --checkOut--> CHECKED_OUT
 *       |
 *       +------cancel----> CANCELLED
 *
 * Desen olmasaydı: Reservation sınıfında her metotta
 * "if (durum == ...) else if ..." blokları olur, yeni durum eklemek tüm metotları değiştirmeyi gerektirirdi.
 */
public abstract class ReservationState {

    /** Veritabanında saklanan kod (reservations.state kolonu). */
    public abstract String getCode();

    /** Ekranda gösterilecek Türkçe ad. */
    public abstract String getDisplayName();

    public void checkIn(Reservation r) {
        throw invalid("check-in");
    }

    public void checkOut(Reservation r) {
        throw invalid("check-out");
    }

    public void cancel(Reservation r) {
        throw invalid("iptal");
    }

    public boolean isCancellable() {
        return false;
    }

    /** Bu durumdaki rezervasyon odayı ilgili tarihlerde meşgul eder mi? */
    public boolean blocksRoom() {
        return true;
    }

    protected IllegalStateException invalid(String action) {
        return new IllegalStateException(
                "'" + getDisplayName() + "' durumundaki rezervasyon için " + action + " yapılamaz.");
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
