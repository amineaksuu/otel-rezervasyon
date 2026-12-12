package com.otel.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * SINGLETON DESENİ
 * Veritabanı bağlantı bilgileri ve bağlantının kendisi uygulama boyunca tek bir nesne üzerinden yönetilir.
 * Desen olmasaydı: her DAO kendi bağlantısını açar, ayarlar dağınık olur, gereksiz bağlantı sayısı artar.
 */
public final class DatabaseConnection {

    private static volatile DatabaseConnection instance;

    private final String url;
    private final String user;
    private final String password;
    private Connection connection;

    private DatabaseConnection() {
        Properties props = new Properties();
        try (InputStream in = getClass().getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new IllegalStateException("db.properties bulunamadı (src/main/resources).");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("db.properties okunamadı", e);
        }
        this.url = props.getProperty("db.url");
        this.user = props.getProperty("db.user");
        this.password = props.getProperty("db.password", "");
    }

    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(url, user, password);
        }
        return connection;
    }
}
