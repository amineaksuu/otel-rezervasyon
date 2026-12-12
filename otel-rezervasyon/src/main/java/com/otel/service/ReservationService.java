package com.otel.service;

import com.otel.config.SessionManager;
import com.otel.dao.ReservationDAO;
import com.otel.dao.RoomDAO;
import com.otel.model.Reservation;
import com.otel.model.Role;
import com.otel.model.Room;
import com.otel.model.RoomStatus;
import com.otel.model.User;
import com.otel.observer.ReservationEvent;
import com.otel.observer.ReservationEventPublisher;
import com.otel.observer.ReservationEventType;
import com.otel.pricing.PricingStrategy;

import java.time.LocalDate;
import java.util.List;

/** Kişi C: rezervasyon iş kuralları, durum geçişleri ve olay yayını. */
public class ReservationService {

    private final ReservationDAO reservationDAO;
    private final RoomDAO roomDAO;
    private final ReservationEventPublisher publisher;
    private PricingStrategy pricingStrategy;

    public ReservationService(ReservationDAO reservationDAO, RoomDAO roomDAO,
                              ReservationEventPublisher publisher, PricingStrategy pricingStrategy) {
        this.reservationDAO = reservationDAO;
        this.roomDAO = roomDAO;
        this.publisher = publisher;
        this.pricingStrategy = pricingStrategy;
    }

    /** Strategy çalışma zamanında değiştirilebilir (ör. personel ayar ekranından). */
    public void setPricingStrategy(PricingStrategy strategy) {
        this.pricingStrategy = strategy;
    }

    public PricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }

    public static void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("Giriş ve çıkış tarihi seçilmelidir.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Çıkış tarihi giriş tarihinden sonra olmalıdır.");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Geçmiş bir tarih için rezervasyon yapılamaz.");
        }
    }

    public Reservation create(int customerId, int roomId, LocalDate checkIn, LocalDate checkOut, int guests) {
        validateDates(checkIn, checkOut);
        Room room = roomDAO.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Oda bulunamadı."));
        if (room.getStatus() == RoomStatus.MAINTENANCE) {
            throw new IllegalArgumentException("Oda bakımda olduğu için rezerve edilemez.");
        }
        if (!room.canAccommodate(guests)) {
            throw new IllegalArgumentException("Kişi sayısı oda kapasitesini (" + room.getCapacity() + ") aşıyor.");
        }
        if (reservationDAO.hasOverlap(roomId, checkIn, checkOut)) {
            throw new IllegalArgumentException("Bu oda seçilen tarihlerde dolu.");
        }

        Reservation r = new Reservation();
        r.setCustomerId(customerId);
        r.setRoomId(roomId);
        r.setCheckInDate(checkIn);
        r.setCheckOutDate(checkOut);
        r.setGuestCount(guests);
        r.setTotalPrice(pricingStrategy.calculate(room, checkIn, checkOut));   // Strategy
        r.setId(reservationDAO.insert(r));

        publisher.publish(new ReservationEvent(ReservationEventType.CREATED, r));   // Observer
        return r;
    }

    public void cancel(int reservationId) {
        Reservation r = load(reservationId);
        ensureOwnerOrStaff(r);
        r.cancel();                                     // State: geçersizse IllegalStateException
        reservationDAO.updateState(r);
        publisher.publish(new ReservationEvent(ReservationEventType.CANCELLED, r));
    }

    public void checkIn(int reservationId) {
        SessionManager.getInstance().requireRole(Role.STAFF);
        Reservation r = load(reservationId);
        r.checkIn();
        reservationDAO.updateState(r);
        publisher.publish(new ReservationEvent(ReservationEventType.CHECKED_IN, r));
    }

    public Reservation checkOut(int reservationId) {
        SessionManager.getInstance().requireRole(Role.STAFF);
        Reservation r = load(reservationId);
        r.checkOut();
        reservationDAO.updateState(r);
        publisher.publish(new ReservationEvent(ReservationEventType.CHECKED_OUT, r));
        return r;
    }

    public Reservation load(int reservationId) {
        return reservationDAO.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Rezervasyon bulunamadı."));
    }

    public List<Reservation> findByCustomer(int customerId) {
        return reservationDAO.findByCustomer(customerId);
    }

    public List<Reservation> findPastStays(int customerId) {
        return reservationDAO.findPastStays(customerId);
    }

    public List<Reservation> findByDateRange(LocalDate from, LocalDate to) {
        SessionManager.getInstance().requireRole(Role.STAFF);
        return reservationDAO.findByDateRange(from, to);
    }

    /** Müşteri yalnızca kendi rezervasyonuna işlem yapabilir. */
    private void ensureOwnerOrStaff(Reservation r) {
        User me = SessionManager.getInstance().getCurrentUser();
        if (me == null || (!me.canManageHotel() && me.getId() != r.getCustomerId())) {
            throw new SecurityException("Bu rezervasyona erişim yetkiniz yok.");
        }
    }
}
