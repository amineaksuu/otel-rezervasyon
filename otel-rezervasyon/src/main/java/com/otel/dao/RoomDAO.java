package com.otel.dao;

import com.otel.factory.RoomFactory;
import com.otel.model.Room;
import com.otel.model.RoomStatus;
import com.otel.model.RoomType;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class RoomDAO extends BaseDAO<Room> {

    @Override
    protected Room mapRow(ResultSet rs) throws SQLException {
        Room r = RoomFactory.create(RoomType.valueOf(rs.getString("room_type")));  // Factory
        r.setId(rs.getInt("id"));
        r.setRoomNumber(rs.getString("room_number"));
        r.setCapacity(rs.getInt("capacity"));
        r.setNightlyPrice(rs.getBigDecimal("nightly_price"));
        r.setFeatures(rs.getString("features"));
        r.setStatus(RoomStatus.valueOf(rs.getString("status")));
        return r;
    }

    public List<Room> findAll() {
        return queryList("SELECT * FROM rooms ORDER BY room_number");
    }

    public Optional<Room> findById(int id) {
        return queryOne("SELECT * FROM rooms WHERE id = ?", id);
    }

    public boolean roomNumberExists(String roomNumber) {
        return exists("SELECT 1 FROM rooms WHERE room_number = ?", roomNumber);
    }

    public int insert(Room r) {
        return insert("INSERT INTO rooms (room_number, room_type, capacity, nightly_price, features, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                r.getRoomNumber(), r.getType().name(), r.getCapacity(), r.getNightlyPrice(),
                r.getFeatures(), r.getStatus().name());
    }

    public void update(Room r) {
        update("UPDATE rooms SET room_number = ?, room_type = ?, capacity = ?, nightly_price = ?, "
                        + "features = ?, status = ? WHERE id = ?",
                r.getRoomNumber(), r.getType().name(), r.getCapacity(), r.getNightlyPrice(),
                r.getFeatures(), r.getStatus().name(), r.getId());
    }

    public void updateStatus(int roomId, RoomStatus status) {
        update("UPDATE rooms SET status = ? WHERE id = ?", status.name(), roomId);
    }

    /**
     * Müsait oda araması: kapasite yeterli, bakımda değil ve verilen tarihlerde
     * iptal edilmemiş / tamamlanmamış çakışan rezervasyonu olmayan odalar.
     * Çakışma: yeniGiriş < mevcutÇıkış VE yeniÇıkış > mevcutGiriş
     */
    public List<Room> findAvailable(LocalDate checkIn, LocalDate checkOut, int guests, RoomType typeOrNull) {
        String sql = "SELECT * FROM rooms r WHERE r.capacity >= ? AND r.status <> 'MAINTENANCE' "
                + (typeOrNull != null ? "AND r.room_type = ? " : "")
                + "AND NOT EXISTS (SELECT 1 FROM reservations res WHERE res.room_id = r.id "
                + "  AND res.state IN ('CONFIRMED','CHECKED_IN') "
                + "  AND res.check_in_date < ? AND res.check_out_date > ?) "
                + "ORDER BY r.nightly_price";
        return typeOrNull != null
                ? queryList(sql, guests, typeOrNull.name(), Date.valueOf(checkOut), Date.valueOf(checkIn))
                : queryList(sql, guests, Date.valueOf(checkOut), Date.valueOf(checkIn));
    }
}
