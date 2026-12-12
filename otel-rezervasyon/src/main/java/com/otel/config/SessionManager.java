package com.otel.config;

import com.otel.model.Role;
import com.otel.model.User;

/**
 * SINGLETON DESENİ (ikinci kullanım)
 * Giriş yapmış kullanıcı uygulamanın her ekranından aynı nesne üzerinden okunur.
 * Rol bazlı yetki kontrolleri buradan yapılır.
 */
public final class SessionManager {

    private static final SessionManager INSTANCE = new SessionManager();
    private User currentUser;

    private SessionManager() { }

    public static SessionManager getInstance() {
        return INSTANCE;
    }

    public void login(User user) { this.currentUser = user; }

    public void logout() { this.currentUser = null; }

    public User getCurrentUser() { return currentUser; }

    public boolean isLoggedIn() { return currentUser != null; }

    public boolean hasRole(Role role) {
        return currentUser != null && currentUser.getRole() == role;
    }

    /** Yetkisiz erişimde servis katmanında çağrılır. */
    public void requireRole(Role role) {
        if (!hasRole(role)) {
            throw new SecurityException("Bu işlem için yetkiniz yok.");
        }
    }
}
