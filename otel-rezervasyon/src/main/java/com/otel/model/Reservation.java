package com.otel.model;

import com.otel.state.ConfirmedState;
import com.otel.state.ReservationState;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * State deseninin "Context" sınıfı.
 * checkIn / checkOut / cancel çağrıları mevcut durum nesnesine devredilir;
 * hangi geçişin geçerli olduğuna durum sınıfları karar verir (if-else yok).
 */
public class Reservation {

    private int id;
    private int customerId;
    private int roomId;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private int guestCount;
    private BigDecimal totalPrice;
    private ReservationState state = new ConfirmedState();

    public void checkIn()  { state.checkIn(this); }
    public void checkOut() { state.checkOut(this); }
    public void cancel()   { state.cancel(this); }

    public boolean isCancellable() { return state.isCancellable(); }

    public long getNights() {
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }

    public ReservationState getState() { return state; }
    /** Yalnızca durum sınıfları ve DAO tarafından çağrılmalı. */
    public void setState(ReservationState state) { this.state = state; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public void setCheckInDate(LocalDate checkInDate) { this.checkInDate = checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(LocalDate checkOutDate) { this.checkOutDate = checkOutDate; }
    public int getGuestCount() { return guestCount; }
    public void setGuestCount(int guestCount) { this.guestCount = guestCount; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
}
