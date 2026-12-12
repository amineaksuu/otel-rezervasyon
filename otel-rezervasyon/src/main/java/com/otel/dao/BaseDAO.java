package com.otel.dao;

import com.otel.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ABSTRACT CLASS #4 (generic)
 * Tüm DAO'ların ortak JDBC kodunu (bağlantı alma, parametre bağlama, hata yönetimi) toplar.
 * Alt sınıflar yalnızca bir satırın nesneye nasıl dönüşeceğini (mapRow) ve kendi SQL'lerini yazar.
 */
public abstract class BaseDAO<T> {

    protected abstract T mapRow(ResultSet rs) throws SQLException;

    protected Connection connection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    protected List<T> queryList(String sql, Object... params) {
        try (PreparedStatement ps = prepare(sql, params);
             ResultSet rs = ps.executeQuery()) {
            List<T> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Sorgu çalıştırılamadı: " + e.getMessage(), e);
        }
    }

    protected Optional<T> queryOne(String sql, Object... params) {
        List<T> list = queryList(sql, params);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    protected int update(String sql, Object... params) {
        try (PreparedStatement ps = prepare(sql, params)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Güncelleme yapılamadı: " + e.getMessage(), e);
        }
    }

    /** INSERT çalıştırır ve oluşan id değerini döndürür. */
    protected int insert(String sql, Object... params) {
        try (PreparedStatement ps = connection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Kayıt eklenemedi: " + e.getMessage(), e);
        }
    }

    protected boolean exists(String sql, Object... params) {
        try (PreparedStatement ps = prepare(sql, params);
             ResultSet rs = ps.executeQuery()) {
            return rs.next();
        } catch (SQLException e) {
            throw new DataAccessException("Sorgu çalıştırılamadı: " + e.getMessage(), e);
        }
    }

    private PreparedStatement prepare(String sql, Object... params) throws SQLException {
        PreparedStatement ps = connection().prepareStatement(sql);
        bind(ps, params);
        return ps;
    }

    private void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}
