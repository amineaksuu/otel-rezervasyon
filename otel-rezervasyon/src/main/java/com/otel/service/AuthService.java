package com.otel.service;

import com.otel.config.SessionManager;
import com.otel.dao.UserDAO;
import com.otel.factory.UserFactory;
import com.otel.model.Customer;
import com.otel.model.Role;
import com.otel.model.User;
import com.otel.util.PasswordHasher;
import com.otel.util.Validator;

import java.util.List;

/** Kişi A: giriş, kayıt, profil ve müşteri yönetimi. */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();
    private final SessionManager session = SessionManager.getInstance();

    public User login(String login, String password) {
        Validator.notBlank(login, "E-posta / müşteri no");
        Validator.notBlank(password, "Şifre");
        User user = userDAO.findByLogin(login.trim())
                .filter(u -> PasswordHasher.matches(password, u.getPasswordHash()))
                .orElseThrow(() -> new IllegalArgumentException("E-posta/müşteri no veya şifre hatalı."));
        session.login(user);
        return user;
    }

    public void logout() {
        session.logout();
    }

    /** Müşterinin kendi kaydı veya personelin müşteri adına kayıt oluşturması. */
    public Customer registerCustomer(String firstName, String lastName, String email,
                                     String phone, String password) {
        Validator.notBlank(firstName, "Ad");
        Validator.notBlank(lastName, "Soyad");
        Validator.email(email);
        Validator.phone(phone);
        Validator.password(password);
        if (userDAO.emailExists(email)) {
            throw new IllegalArgumentException("Bu e-posta ile kayıtlı bir kullanıcı zaten var.");
        }
        Customer c = (Customer) UserFactory.create(Role.CUSTOMER);
        c.setFirstName(firstName.trim());
        c.setLastName(lastName.trim());
        c.setEmail(email.trim());
        c.setPhone(phone.trim());
        c.setPasswordHash(PasswordHasher.hash(password));
        c.setCustomerNo(userDAO.nextCustomerNo());
        c.setId(userDAO.insert(c));
        return c;
    }

    public void updateMyContact(String email, String phone) {
        Validator.email(email);
        Validator.phone(phone);
        User me = session.getCurrentUser();
        userDAO.updateContact(me.getId(), email, phone);
        me.setEmail(email);
        me.setPhone(phone);
    }

    public void changeMyPassword(String oldPassword, String newPassword) {
        User me = session.getCurrentUser();
        if (!PasswordHasher.matches(oldPassword, me.getPasswordHash())) {
            throw new IllegalArgumentException("Mevcut şifre hatalı.");
        }
        Validator.password(newPassword);
        String hash = PasswordHasher.hash(newPassword);
        userDAO.updatePassword(me.getId(), hash);
        me.setPasswordHash(hash);
    }

    public List<User> searchCustomers(String keyword) {
        session.requireRole(Role.STAFF);
        return userDAO.searchCustomers(keyword == null ? "" : keyword.trim());
    }
}
