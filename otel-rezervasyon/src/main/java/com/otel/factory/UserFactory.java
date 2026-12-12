package com.otel.factory;

import com.otel.model.Customer;
import com.otel.model.Role;
import com.otel.model.Staff;
import com.otel.model.User;

import java.util.Map;
import java.util.function.Supplier;

/**
 * FACTORY DESENİ
 * Veritabanındaki role değerine göre doğru User alt sınıfını üretir.
 * DAO, LoginController vb. "new Customer()" / "new Staff()" bilmez; yeni bir rol (ör. ADMIN)
 * eklendiğinde yalnızca bu tabloya bir satır eklenir.
 */
public final class UserFactory {

    private static final Map<Role, Supplier<User>> CREATORS = Map.of(
            Role.CUSTOMER, Customer::new,
            Role.STAFF, Staff::new
    );

    private UserFactory() { }

    public static User create(Role role) {
        Supplier<User> creator = CREATORS.get(role);
        if (creator == null) {
            throw new IllegalArgumentException("Desteklenmeyen rol: " + role);
        }
        return creator.get();
    }

    public static User create(String roleCode) {
        return create(Role.valueOf(roleCode));
    }
}
