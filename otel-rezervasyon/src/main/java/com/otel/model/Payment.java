package com.otel.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Payment {

    public enum Method { CASH, CREDIT_CARD, TRANSFER }

    private int id;
    private int reservationId;
    private BigDecimal amount;
    private Method method;
    private LocalDateTime paidAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getReservationId() { return reservationId; }
    public void setReservationId(int reservationId) { this.reservationId = reservationId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public Method getMethod() { return method; }
    public void setMethod(Method method) { this.method = method; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }
}
