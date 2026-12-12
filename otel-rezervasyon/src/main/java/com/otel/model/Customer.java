package com.otel.model;

public class Customer extends User {

    private String customerNo;

    @Override
    public Role getRole() { return Role.CUSTOMER; }

    @Override
    public String getDashboardFxml() { return "customer-dashboard.fxml"; }

    @Override
    public boolean canManageHotel() { return false; }

    public String getCustomerNo() { return customerNo; }
    public void setCustomerNo(String customerNo) { this.customerNo = customerNo; }
}
