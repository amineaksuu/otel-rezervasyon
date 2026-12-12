package com.otel.observer;

import com.otel.dao.RoomDAO;
import com.otel.model.RoomStatus;

import java.util.EnumMap;
import java.util.Map;

/**
 * Somut gözlemci: rezervasyon olaylarına göre odanın anlık durumunu günceller.
 * (İleri tarihli müsaitlik araması rezervasyon tarihlerinden hesaplanır; bu kolon odanın şu anki durumudur.)
 */
public class RoomStatusUpdater implements ReservationListener {

    private static final Map<ReservationEventType, RoomStatus> NEXT_STATUS = new EnumMap<>(Map.of(
            ReservationEventType.CREATED, RoomStatus.RESERVED,
            ReservationEventType.CANCELLED, RoomStatus.AVAILABLE,
            ReservationEventType.CHECKED_IN, RoomStatus.OCCUPIED,
            ReservationEventType.CHECKED_OUT, RoomStatus.CLEANING
    ));

    private final RoomDAO roomDAO;

    public RoomStatusUpdater(RoomDAO roomDAO) {
        this.roomDAO = roomDAO;
    }

    @Override
    public void onReservationEvent(ReservationEvent event) {
        RoomStatus next = NEXT_STATUS.get(event.type());
        if (next != null) {
            roomDAO.updateStatus(event.reservation().getRoomId(), next);
        }
    }
}
