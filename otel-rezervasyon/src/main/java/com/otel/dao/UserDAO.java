package com.otel.dao;

import com.otel.factory.UserFactory;
import com.otel.model.Customer;
import com.otel.model.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UserDAO extends BaseDAO<User> {

    @Override
    protected User mapRow(ResultSet rs) throws SQLException {
        User u = UserFactory.create(rs.getString("role"));   // Factory burada kullanılıyor
        u.setId(rs.getInt("id"));
        u.setFirstName(rs.getString("first_name"));
        u.setLastName(rs.getString("last_name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setPasswordHash(rs.getString("password_hash"));
        if (u instanceof Customer c) {
            c.setCustomerNo(rs.getString("customer_no"));
        }
        return u;
    }

    /** E-posta veya müşteri numarası ile kullanıcı bulur. */
    public Optional<User> findByLogin(String login) {
        return queryOne("SELECT * FROM users WHERE email = ? OR customer_no = ?", login, login);
    }

    public Optional<User> findById(int id) {
        return queryOne("SELECT * FROM users WHERE id = ?", id);
    }

    public boolean emailExists(String email) {
        return exists("SELECT 1 FROM users WHERE email = ?", email);
    }

    public int insert(User u) {
        String customerNo = (u instanceof Customer c) ? c.getCustomerNo() : null;
        return insert("INSERT INTO users (role, customer_no, first_name, last_name, email, phone, password_hash) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                u.getRole().name(), customerNo, u.getFirstName(), u.getLastName(),
                u.getEmail(), u.getPhone(), u.getPasswordHash());
    }

    public void updateContact(int userId, String email, String phone) {
        update("UPDATE users SET email = ?, phone = ? WHERE id = ?", email, phone, userId);
    }

    public void updatePassword(int userId, String newHash) {
        update("UPDATE users SET password_hash = ? WHERE id = ?", newHash, userId);
    }

    /** Personel ekranı: ad, soyad, telefon veya müşteri no ile müşteri arama. */
    public List<User> searchCustomers(String keyword) {
        String like = "%" + keyword + "%";
        return queryList("SELECT * FROM users WHERE role = 'CUSTOMER' AND "
                        + "(first_name LIKE ? OR last_name LIKE ? OR phone LIKE ? OR customer_no LIKE ?) "
                        + "ORDER BY first_name, last_name",
                like, like, like, like);
    }

    public void updateProfile(User u) {
        update("UPDATE users SET first_name = ?, last_name = ?, email = ?, phone = ? WHERE id = ?",
                u.getFirstName(), u.getLastName(), u.getEmail(), u.getPhone(), u.getId());
    }

    public boolean emailExistsForOther(String email, int userId) {
        return exists("SELECT 1 FROM users WHERE email = ? AND id <> ?", email, userId);
    }

    public void delete(int userId) {
        update("DELETE FROM users WHERE id = ?", userId);
    }

    public boolean hasReservations(int userId) {
        return exists("SELECT 1 FROM reservations WHERE customer_id = ?", userId);
    }

    public String nextCustomerNo() {
        return queryOne("SELECT * FROM users WHERE role = 'CUSTOMER' ORDER BY id DESC LIMIT 1")
                .map(u -> ((Customer) u).getCustomerNo())
                .map(no -> String.format("M%04d", Integer.parseInt(no.substring(1)) + 1))
                .orElse("M0001");
    }
}
