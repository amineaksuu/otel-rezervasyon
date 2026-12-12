package com.otel.dao;

import com.otel.model.Payment;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class PaymentDAO extends BaseDAO<Payment> {

    @Override
    protected Payment mapRow(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setId(rs.getInt("id"));
        p.setReservationId(rs.getInt("reservation_id"));
        p.setAmount(rs.getBigDecimal("amount"));
        p.setMethod(Payment.Method.valueOf(rs.getString("method")));
        p.setPaidAt(rs.getTimestamp("paid_at").toLocalDateTime());
        return p;
    }

    public int insert(int reservationId, BigDecimal amount, Payment.Method method) {
        return insert("INSERT INTO payments (reservation_id, amount, method) VALUES (?, ?, ?)",
                reservationId, amount, method.name());
    }

    public List<Payment> findByReservation(int reservationId) {
        return queryList("SELECT * FROM payments WHERE reservation_id = ? ORDER BY paid_at", reservationId);
    }

    public BigDecimal totalPaid(int reservationId) {
        return findByReservation(reservationId).stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
