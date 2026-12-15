package com.otel.ui;

import com.otel.dao.DataAccessException;
import com.otel.model.Reservation;
import com.otel.model.Room;
import com.otel.service.Services;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Müşterinin tamamlanmış (check-out yapılmış) konaklamalarını gördüğü sekme (Kişi C). */
public class PastStaysController {

    @FXML private TableView<Reservation> table;
    @FXML private Label countLabel;

    /** Rezervasyon yalnızca oda id'si taşır; oda no ve tip buradan okunur. */
    private final Map<Integer, Room> roomsById = new HashMap<>();

    @FXML
    private void initialize() {
        table.getColumns().add(Columns.of("Giriş", r -> Columns.date(r.getCheckInDate()), 110));
        table.getColumns().add(Columns.of("Çıkış", r -> Columns.date(r.getCheckOutDate()), 110));
        table.getColumns().add(Columns.of("Gece", Reservation::getNights, 60));
        table.getColumns().add(Columns.of("Oda", r -> roomsById.get(r.getRoomId()).getRoomNumber(), 80));
        table.getColumns().add(Columns.of("Tip", r -> roomsById.get(r.getRoomId()).getType().getDisplayName(), 110));
        table.getColumns().add(Columns.of("Kişi", Reservation::getGuestCount, 60));
        table.getColumns().add(Columns.of("Ücret", r -> Columns.money(r.getTotalPrice()), 130));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        load();
    }

    @FXML
    private void onRefresh() {
        load();
    }

    private void load() {
        try {
            List<Reservation> stays = Services.reservations().myPastStays();
            Services.reservations().rooms().listAll().forEach(room -> roomsById.put(room.getId(), room));
            table.setItems(FXCollections.observableArrayList(stays));
            countLabel.setText(stays.size() + " tamamlanan konaklama");
        } catch (DataAccessException e) {
            SceneNavigator.error("Geçmiş konaklamalar yüklenemedi.\n\n" + e.getMessage());
        }
    }
}
