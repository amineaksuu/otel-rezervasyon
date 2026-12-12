package com.otel.dao;

import com.otel.model.Reservation;
import com.otel.state.ReservationStates;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ReservationDAO extends BaseDAO<Reservation> {

    @Override
    protected Reservation mapRow(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getInt("id"));
        r.setCustomerId(rs.getInt("customer_id"));
        r.setRoomId(rs.getInt("room_id"));
        r.setCheckInDate(rs.getDate("check_in_date").toLocalDate());
        r.setCheckOutDate(rs.getDate("check_out_date").toLocalDate());
        r.setGuestCount(rs.getInt("guest_count"));
        r.setTotalPrice(rs.getBigDecimal("total_price"));
        r.setState(ReservationStates.fromCode(rs.getString("state")));  // State nesnesi geri kurulur
        return r;
    }

    public int insert(Reservation r) {
        return insert("INSERT INTO reservations (customer_id, room_id, check_in_date, check_out_date, "
                        + "guest_count, total_price, state) VALUES (?, ?, ?, ?, ?, ?, ?)",
                r.getCustomerId(), r.getRoomId(), Date.valueOf(r.getCheckInDate()),
                Date.valueOf(r.getCheckOutDate()), r.getGuestCount(), r.getTotalPrice(),
                r.getState().getCode());
    }

    public void updateState(Reservation r) {
        update("UPDATE reservations SET state = ? WHERE id = ?", r.getState().getCode(), r.getId());
    }

    public Optional<Reservation> findById(int id) {
        return queryOne("SELECT * FROM reservations WHERE id = ?", id);
    }

    public List<Reservation> findByCustomer(int customerId) {
        return queryList("SELECT * FROM reservations WHERE customer_id = ? ORDER BY check_in_date DESC",
                customerId);
    }

    public List<Reservation> findPastStays(int customerId) {
        return queryList("SELECT * FROM reservations WHERE customer_id = ? AND state = 'CHECKED_OUT' "
                + "ORDER BY check_out_date DESC", customerId);
    }

    /** Personel listesi: tarih aralığına göre filtre (null ise tümü). TODO(Kişi C): müşteri/oda/tip filtreleri. */
    public List<Reservation> findByDateRange(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            return queryList("SELECT * FROM reservations ORDER BY check_in_date DESC");
        }
        return queryList("SELECT * FROM reservations WHERE check_in_date < ? AND check_out_date > ? "
                + "ORDER BY check_in_date", Date.valueOf(to), Date.valueOf(from));
    }

    /** İş kuralı: aynı oda için tarihleri çakışan aktif rezervasyon var mı? */
    public boolean hasOverlap(int roomId, LocalDate checkIn, LocalDate checkOut) {
        return exists("SELECT 1 FROM reservations WHERE room_id = ? "
                        + "AND state IN ('CONFIRMED','CHECKED_IN') "
                        + "AND check_in_date < ? AND check_out_date > ?",
                roomId, Date.valueOf(checkOut), Date.valueOf(checkIn));
    }
}
