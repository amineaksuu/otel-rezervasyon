package com.otel.observer;

import com.otel.dao.ActivityLogDAO;

/** Somut gözlemci: her rezervasyon olayını activity_logs tablosuna yazar. */
public class ActivityLogger implements ReservationListener {

    private final ActivityLogDAO logDAO;

    public ActivityLogger(ActivityLogDAO logDAO) {
        this.logDAO = logDAO;
    }

    @Override
    public void onReservationEvent(ReservationEvent event) {
        var r = event.reservation();
        String msg = "Rezervasyon #" + r.getId() + " -> " + r.getState().getDisplayName();
        logDAO.insert(r.getId(), event.type().name(), msg);
    }
}
