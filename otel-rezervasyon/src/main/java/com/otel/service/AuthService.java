package com.otel.service;

import com.otel.config.SessionManager;
import com.otel.dao.ReservationViewDAO;
import com.otel.dao.UserDAO;
import com.otel.factory.UserFactory;
import com.otel.model.Customer;
import com.otel.model.ReservationView;
import com.otel.model.Role;
import com.otel.model.User;
import com.otel.util.PasswordHasher;
import com.otel.util.Validator;

import java.util.List;

/** Kişi A: giriş, kayıt, profil ve müşteri yönetimi. */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();
    private final ReservationViewDAO reservationViewDAO = new ReservationViewDAO();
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
        if (userDAO.emailExistsForOther(email.trim(), me.getId())) {
            throw new IllegalArgumentException("Bu e-posta başka bir kullanıcı tarafından kullanılıyor.");
        }
        userDAO.updateContact(me.getId(), email.trim(), phone.trim());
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

    /** Personel müşteri adına kayıt açar (şifreyi müşteriye iletir, müşteri sonra değiştirebilir). */
    public Customer createCustomerByStaff(String firstName, String lastName, String email,
                                          String phone, String password) {
        session.requireRole(Role.STAFF);
        return registerCustomer(firstName, lastName, email, phone, password);
    }

    /** Personel müşterinin ad, soyad ve iletişim bilgilerini günceller. */
    public void updateCustomerByStaff(User customer) {
        session.requireRole(Role.STAFF);
        Validator.notBlank(customer.getFirstName(), "Ad");
        Validator.notBlank(customer.getLastName(), "Soyad");
        Validator.email(customer.getEmail());
        Validator.phone(customer.getPhone());
        if (userDAO.emailExistsForOther(customer.getEmail(), customer.getId())) {
            throw new IllegalArgumentException("Bu e-posta başka bir kullanıcı tarafından kullanılıyor.");
        }
        userDAO.updateProfile(customer);
    }

    /** Müşteri detayı: tüm rezervasyonları, ödeme durumlarıyla birlikte. */
    public List<ReservationView> customerReservations(int customerId) {
        session.requireRole(Role.STAFF);
        return reservationViewDAO.byCustomer(customerId);
    }

    /** Müşteri detayı: tamamlanmış (check-out yapılmış) konaklamalar. */
    public List<ReservationView> customerPastStays(int customerId) {
        session.requireRole(Role.STAFF);
        return reservationViewDAO.pastStays(customerId);
    }

    /** İş kuralı: rezervasyon geçmişi olan müşteri silinemez (kayıt bütünlüğü). */
    public void deleteCustomer(int customerId) {
        session.requireRole(Role.STAFF);
        if (userDAO.hasReservations(customerId)) {
            throw new IllegalArgumentException("Rezervasyon kaydı olan müşteri silinemez.");
        }
        userDAO.delete(customerId);
    }
}
