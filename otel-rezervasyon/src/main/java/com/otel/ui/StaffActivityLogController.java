package com.otel.ui;

import com.otel.dao.DataAccessException;
import com.otel.service.Services;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.List;

/**
 * Personelin işlem günlüğü sekmesi (Kişi B). Kayıtları OBSERVER deseni üretir:
 * ReservationEventPublisher -> ActivityLogger -> activity_logs tablosu. Bu ekran yalnızca okur.
 */
public class StaffActivityLogController {

    private static final int LIMIT = 100;

    @FXML private ListView<String> logList;
    @FXML private Label countLabel;

    @FXML
    private void initialize() {
        load();
    }

    @FXML
    private void onRefresh() {
        load();
    }

    private void load() {
        try {
            List<String> logs = Services.reservations().recentActivity(LIMIT);
            logList.setItems(FXCollections.observableArrayList(logs));
            countLabel.setText("Son " + logs.size() + " kayıt (en yeni üstte)");
        } catch (DataAccessException e) {
            SceneNavigator.error("İşlem günlüğü yüklenemedi.\n\n" + e.getMessage());
        }
    }
}
