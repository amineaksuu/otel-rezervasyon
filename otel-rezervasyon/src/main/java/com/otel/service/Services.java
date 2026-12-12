package com.otel.service;

import com.otel.facade.ReservationFacade;

/** Controller'ların servislere ulaştığı tek nokta. Servisler uygulama açılışında bir kez oluşturulur. */
public final class Services {

    private static AuthService auth;
    private static ReservationFacade reservations;

    private Services() { }

    public static synchronized AuthService auth() {
        if (auth == null) auth = new AuthService();
        return auth;
    }

    public static synchronized ReservationFacade reservations() {
        if (reservations == null) reservations = new ReservationFacade();
        return reservations;
    }
}
