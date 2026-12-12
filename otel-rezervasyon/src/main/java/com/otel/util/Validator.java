package com.otel.util;

import java.util.regex.Pattern;

/** Ortak doğrulama yardımcıları. Hata mesajları doğrudan kullanıcıya gösterilir. */
public final class Validator {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$");
    private static final Pattern PHONE = Pattern.compile("^0?5\\d{9}$");

    private Validator() { }

    public static void notBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " boş bırakılamaz.");
        }
    }

    public static void email(String value) {
        notBlank(value, "E-posta");
        if (!EMAIL.matcher(value).matches()) {
            throw new IllegalArgumentException("Geçerli bir e-posta adresi girin.");
        }
    }

    public static void phone(String value) {
        notBlank(value, "Telefon");
        if (!PHONE.matcher(value.replace(" ", "")).matches()) {
            throw new IllegalArgumentException("Telefon 05XXXXXXXXX biçiminde olmalı.");
        }
    }

    public static void password(String value) {
        notBlank(value, "Şifre");
        if (value.length() < 6) {
            throw new IllegalArgumentException("Şifre en az 6 karakter olmalı.");
        }
    }
}
