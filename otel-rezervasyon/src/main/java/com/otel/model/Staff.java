package com.otel.model;

public class Staff extends User {

    @Override
    public Role getRole() { return Role.STAFF; }

    @Override
    public String getDashboardFxml() { return "staff-dashboard.fxml"; }

    @Override
    public boolean canManageHotel() { return true; }
}
