package com.otel.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ActivityLogDAO extends BaseDAO<String> {

    @Override
    protected String mapRow(ResultSet rs) throws SQLException {
        return rs.getTimestamp("created_at") + "  " + rs.getString("message");
    }

    public void insert(int reservationId, String eventType, String message) {
        insert("INSERT INTO activity_logs (reservation_id, event_type, message) VALUES (?, ?, ?)",
                reservationId, eventType, message);
    }

    public List<String> latest(int limit) {
        return queryList("SELECT * FROM activity_logs ORDER BY id DESC LIMIT ?", limit);
    }
}
