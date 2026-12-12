package com.otel.model;

/**
 * ABSTRACT CLASS #1
 * Müşteri ve personelin ortak alanlarını ve davranışlarını tanımlar.
 * Rol farkı if-else ile değil, alt sınıfların kendi davranışlarıyla (polimorfizm) belirlenir:
 * örneğin giriş sonrası hangi ekranın açılacağını her alt sınıf kendisi söyler.
 */
public abstract class User {

    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String passwordHash;

    public abstract Role getRole();

    /** Giriş yapıldıktan sonra açılacak ana ekran (FXML dosyası). */
    public abstract String getDashboardFxml();

    /** Otel yönetim işlemlerini (oda, müşteri, check-in) yapabilir mi? */
    public abstract boolean canManageHotel();

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
}
