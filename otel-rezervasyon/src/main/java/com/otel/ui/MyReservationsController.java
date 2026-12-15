package com.otel.ui;

import com.otel.dao.DataAccessException;
import com.otel.model.Reservation;
import com.otel.model.Room;
import com.otel.service.Services;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Müşterinin aktif rezervasyonlarını gördüğü ve iptal edebildiği sekme (Kişi C).
 * İptal edilebilirlik kararı State desenindedir (isCancellable); controller durum kodlarını bilmez.
 */
public class MyReservationsController {

    @FXML private TableView<Reservation> table;
    @FXML private Label countLabel;
    @FXML private Button cancelButton;

    /** Rezervasyon yalnızca oda id'si taşır; oda no ve tip buradan okunur. */
    private final Map<Integer, Room> roomsById = new HashMap<>();

    @FXML
    private void initialize() {
        table.getColumns().add(Columns.of("No", Reservation::getId, 50));
        table.getColumns().add(Columns.of("Oda", r -> roomsById.get(r.getRoomId()).getRoomNumber(), 70));
        table.getColumns().add(Columns.of("Tip", r -> roomsById.get(r.getRoomId()).getType().getDisplayName(), 100));
        table.getColumns().add(Columns.of("Giriş", r -> Columns.date(r.getCheckInDate()), 110));
        table.getColumns().add(Columns.of("Çıkış", r -> Columns.date(r.getCheckOutDate()), 110));
        table.getColumns().add(Columns.of("Gece", Reservation::getNights, 60));
        table.getColumns().add(Columns.of("Kişi", Reservation::getGuestCount, 60));
        table.getColumns().add(Columns.of("Tutar", r -> Columns.money(r.getTotalPrice()), 120));
        table.getColumns().add(Columns.of("Durum", r -> r.getState().getDisplayName(), 110));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // İptal butonu yalnızca seçili rezervasyon iptal edilebiliyorsa aktif
        cancelButton.setDisable(true);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) ->
                cancelButton.setDisable(selected == null || !selected.isCancellable()));

        load();
    }

    @FXML
    private void onRefresh() {
        load();
    }

    @FXML
    private void onCancel() {
        Reservation selected = table.getSelectionModel().getSelectedItem();
        if (!confirmCancel(selected)) {
            return;
        }
        try {
            Services.reservations().cancel(selected.getId());
            SceneNavigator.info("Rezervasyonunuz iptal edildi.");
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            SceneNavigator.error(e.getMessage());     // ör. bu sırada personel check-in yapmış olabilir
        } catch (DataAccessException e) {
            SceneNavigator.error("İptal sırasında veritabanı hatası oluştu.\n\n" + e.getMessage());
        }
        load();   // hata olsa bile tabloyu veritabanındaki son haliyle yenile
    }

    private boolean confirmCancel(Reservation r) {
        ButtonType yes = new ButtonType("Evet, iptal et", ButtonBar.ButtonData.YES);
        ButtonType no = new ButtonType("Vazgeç", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                roomsById.get(r.getRoomId()).getRoomNumber() + " numaralı oda için "
                        + Columns.date(r.getCheckInDate()) + " - " + Columns.date(r.getCheckOutDate())
                        + " tarihli rezervasyonunuz iptal edilsin mi?", yes, no);
        confirm.setTitle("Rezervasyon İptali");
        confirm.setHeaderText(null);
        SceneNavigator.applyTheme(confirm.getDialogPane());
        return confirm.showAndWait().orElse(no) == yes;
    }

    private void load() {
        try {
            // Aktif = odayı hâlâ meşgul eden (Onaylandı / Konaklıyor) rezervasyonlar
            List<Reservation> active = Services.reservations().myReservations().stream()
                    .filter(r -> r.getState().blocksRoom())
                    .toList();
            Services.reservations().rooms().listAll().forEach(room -> roomsById.put(room.getId(), room));
            table.setItems(FXCollections.observableArrayList(active));
            countLabel.setText(active.size() + " aktif rezervasyon");
        } catch (DataAccessException e) {
            SceneNavigator.error("Rezervasyonlar yüklenemedi.\n\n" + e.getMessage());
        }
    }
}
