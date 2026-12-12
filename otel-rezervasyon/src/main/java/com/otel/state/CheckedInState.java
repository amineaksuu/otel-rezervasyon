package com.otel.state;

import com.otel.model.Reservation;

public class CheckedInState extends ReservationState {

    @Override public String getCode() { return "CHECKED_IN"; }
    @Override public String getDisplayName() { return "Konaklıyor"; }

    @Override
    public void checkOut(Reservation r) {
        r.setState(new CheckedOutState());
    }
}
