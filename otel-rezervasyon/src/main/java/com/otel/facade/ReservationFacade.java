package com.otel.facade;

import com.otel.config.SessionManager;
import com.otel.dao.ActivityLogDAO;
import com.otel.dao.PaymentDAO;
import com.otel.dao.ReservationDAO;
import com.otel.dao.RoomDAO;
import com.otel.model.Payment;
import com.otel.model.Reservation;
import com.otel.model.Role;
import com.otel.model.Room;
import com.otel.model.RoomType;
import com.otel.model.User;
import com.otel.observer.ActivityLogger;
import com.otel.observer.ReservationEventPublisher;
import com.otel.observer.RoomStatusUpdater;
import com.otel.pricing.WeekendPricing;
import com.otel.service.ReservationService;
import com.otel.service.RoomService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * FACADE DESENİ (ekibin seçtiği ek desen #2)
 * Rezervasyon sürecindeki alt sistemleri (oda arama, rezervasyon kuralları, fiyat stratejisi,
 * olay yayını, ödeme kaydı) tek ve basit bir arayüzün arkasına gizler.
 * Ekran controller'ları yalnızca bu sınıfı bilir.
 * Desen olmasaydı: her controller 5-6 farklı servis/DAO'yu tanımak ve doğru sırayla çağırmak zorunda kalırdı.
 */
public class ReservationFacade {

    private final RoomService roomService;
    private final ReservationService reservationService;
    private final PaymentDAO paymentDAO = new PaymentDAO();

    public ReservationFacade() {
        RoomDAO roomDAO = new RoomDAO();
        ReservationEventPublisher publisher = new ReservationEventPublisher();
        publisher.subscribe(new RoomStatusUpdater(roomDAO));        // Observer kayıtları
        publisher.subscribe(new ActivityLogger(new ActivityLogDAO()));

        this.roomService = new RoomService(roomDAO);
        this.reservationService = new ReservationService(
                new ReservationDAO(), roomDAO, publisher, new WeekendPricing());
    }

    // ---- Müşteri ----
    public List<Room> searchAvailableRooms(LocalDate in, LocalDate out, int guests, RoomType typeOrNull) {
        return roomService.searchAvailable(in, out, guests, typeOrNull);
    }

    /** Giriş yapan müşteri kendisi için rezervasyon yapar. */
    public Reservation bookForMe(int roomId, LocalDate in, LocalDate out, int guests) {
        User me = SessionManager.getInstance().getCurrentUser();
        return reservationService.create(me.getId(), roomId, in, out, guests);
    }

    public List<Reservation> myReservations() {
        return reservationService.findByCustomer(SessionManager.getInstance().getCurrentUser().getId());
    }

    public List<Reservation> myPastStays() {
        return reservationService.findPastStays(SessionManager.getInstance().getCurrentUser().getId());
    }

    public void cancel(int reservationId) {
        reservationService.cancel(reservationId);
    }

    // ---- Personel ----
    public Reservation bookForCustomer(int customerId, int roomId, LocalDate in, LocalDate out, int guests) {
        SessionManager.getInstance().requireRole(Role.STAFF);
        return reservationService.create(customerId, roomId, in, out, guests);
    }

    public void checkIn(int reservationId) {
        reservationService.checkIn(reservationId);
    }

    /** Check-out yapar ve kalan tutarı seçilen yöntemle ödenmiş olarak kaydeder. */
    public void checkOutAndPay(int reservationId, Payment.Method method) {
        Reservation r = reservationService.checkOut(reservationId);
        BigDecimal remaining = r.getTotalPrice().subtract(paymentDAO.totalPaid(reservationId));
        if (remaining.signum() > 0) {
            paymentDAO.insert(reservationId, remaining, method);
        }
    }

    public void recordPayment(int reservationId, BigDecimal amount, Payment.Method method) {
        SessionManager.getInstance().requireRole(Role.STAFF);
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Ödeme tutarı pozitif olmalı.");
        }
        reservationService.load(reservationId);  // var mı kontrolü
        paymentDAO.insert(reservationId, amount, method);
    }

    public List<Payment> paymentsOf(int reservationId) {
        return paymentDAO.findByReservation(reservationId);
    }

    public List<Reservation> reservationsBetween(LocalDate from, LocalDate to) {
        return reservationService.findByDateRange(from, to);
    }

    public RoomService rooms() {
        return roomService;
    }

    public ReservationService reservations() {
        return reservationService;
    }

    private final ActivityLogDAO activityLogDAO = new ActivityLogDAO();

    public List<String> recentActivity(int limit) {
        return activityLogDAO.latest(limit);
    }
}



