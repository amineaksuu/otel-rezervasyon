package com.otel.service;

import com.otel.config.SessionManager;
import com.otel.dao.RoomDAO;
import com.otel.factory.RoomFactory;
import com.otel.model.Role;
import com.otel.model.Room;
import com.otel.model.RoomType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Kişi B: oda yönetimi ve müsait oda araması. */
public class RoomService {

    private final RoomDAO roomDAO;

    public RoomService(RoomDAO roomDAO) {
        this.roomDAO = roomDAO;
    }

    public Room createRoom(RoomType type, String number, int capacity, BigDecimal price, String features) {
        SessionManager.getInstance().requireRole(Role.STAFF);
        validate(number, capacity, price);
        if (roomDAO.roomNumberExists(number.trim())) {
            throw new IllegalArgumentException(number + " numaralı oda zaten kayıtlı.");
        }
        Room room = RoomFactory.create(type);
        room.setRoomNumber(number.trim());
        room.setCapacity(capacity);
        room.setNightlyPrice(price);
        room.setFeatures(features);
        room.setId(roomDAO.insert(room));
        return room;
    }

    public void updateRoom(Room room) {
        SessionManager.getInstance().requireRole(Role.STAFF);
        validate(room.getRoomNumber(), room.getCapacity(), room.getNightlyPrice());
        roomDAO.update(room);
    }

    public List<Room> listAll() {
        return roomDAO.findAll();
    }

    public List<Room> searchAvailable(LocalDate checkIn, LocalDate checkOut, int guests, RoomType typeOrNull) {
        ReservationService.validateDates(checkIn, checkOut);
        if (guests <= 0) {
            throw new IllegalArgumentException("Kişi sayısı en az 1 olmalı.");
        }
        return roomDAO.findAvailable(checkIn, checkOut, guests, typeOrNull);
    }

    private void validate(String number, int capacity, BigDecimal price) {
        if (number == null || number.isBlank()) throw new IllegalArgumentException("Oda numarası boş olamaz.");
        if (capacity <= 0) throw new IllegalArgumentException("Kapasite en az 1 olmalı.");
        if (price == null || price.signum() <= 0) throw new IllegalArgumentException("Gecelik fiyat pozitif olmalı.");
    }
}
