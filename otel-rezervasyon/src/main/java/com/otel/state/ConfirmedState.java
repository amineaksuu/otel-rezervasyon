package com.otel.state;

import com.otel.model.Reservation;

public class ConfirmedState extends ReservationState {

    @Override public String getCode() { return "CONFIRMED"; }
    @Override public String getDisplayName() { return "Onaylandı"; }

    @Override
    public void checkIn(Reservation r) {
        r.setState(new CheckedInState());
    }

    @Override
    public void cancel(Reservation r) {
        r.setState(new CancelledState());
    }

    @Override
    public boolean isCancellable() { return true; }
}
