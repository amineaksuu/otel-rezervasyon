package com.otel.dao;

import com.otel.model.ReservationView;
import com.otel.model.RoomType;
import com.otel.state.ReservationStates;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Rezervasyon, müşteri, oda ve ödeme tablolarını birleştirerek müşteri detay ekranı için liste üretir (Kişi A). */
public class ReservationViewDAO extends BaseDAO<ReservationView> {

    private static final String BASE_SQL =
            "SELECT r.*, u.first_name, u.last_name, u.customer_no, ro.room_number, ro.room_type, "
          + "  COALESCE((SELECT SUM(p.amount) FROM payments p WHERE p.reservation_id = r.id), 0) AS paid "
          + "FROM reservations r "
          + "JOIN users u  ON u.id = r.customer_id "
          + "JOIN rooms ro ON ro.id = r.room_id "
          + "WHERE 1 = 1 ";

    @Override
    protected ReservationView mapRow(ResultSet rs) throws SQLException {
        return new ReservationView(
                rs.getInt("id"),
                rs.getInt("customer_id"),
                rs.getString("first_name") + " " + rs.getString("last_name"),
                rs.getString("customer_no"),
                rs.getInt("room_id"),
                rs.getString("room_number"),
                RoomType.valueOf(rs.getString("room_type")),
                rs.getDate("check_in_date").toLocalDate(),
                rs.getDate("check_out_date").toLocalDate(),
                rs.getInt("guest_count"),
                rs.getBigDecimal("total_price"),
                ReservationStates.fromCode(rs.getString("state")),
                rs.getBigDecimal("paid"));
    }

    /** Müşteri detayı: müşterinin tüm rezervasyonları (en yeni en üstte). */
    public List<ReservationView> byCustomer(int customerId) {
        return queryList(BASE_SQL + "AND r.customer_id = ? ORDER BY r.check_in_date DESC, r.id DESC", customerId);
    }

    public List<ReservationView> pastStays(int customerId) {
        return queryList(BASE_SQL + "AND r.customer_id = ? AND r.state = 'CHECKED_OUT' "
                + "ORDER BY r.check_out_date DESC", customerId);
    }
}
