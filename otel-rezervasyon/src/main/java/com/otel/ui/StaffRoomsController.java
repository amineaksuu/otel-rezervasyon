package com.otel.ui;

import com.otel.dao.DataAccessException;
import com.otel.model.Room;
import com.otel.model.RoomStatus;
import com.otel.model.RoomType;
import com.otel.pricing.PricingStrategy;
import com.otel.pricing.SeasonalPricing;
import com.otel.pricing.StandardPricing;
import com.otel.pricing.WeekendPricing;
import com.otel.service.Services;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;

/**
 * Personelin oda yönetimi sekmesi (Kişi B).
 * Create: Yeni Oda · Read: liste + arama · Update: Düzenle, durum değiştirme.
 * Ayrıca Strategy desenini çalışma zamanında seçtiren fiyat stratejisi kutusu burada.
 */
public class StaffRoomsController {

    @FXML private TextField numberField;
    @FXML private ComboBox<RoomType> typeCombo;
    @FXML private TextField capacityField;
    @FXML private TableView<Room> table;
    @FXML private Label countLabel;
    @FXML private Button editButton;
    @FXML private Button maintenanceButton;
    @FXML private Button availableButton;
    @FXML private ComboBox<PricingStrategy> strategyCombo;

    private boolean strategyInitializing;

    @FXML
    private void initialize() {
        table.getColumns().add(Columns.of("Oda No", Room::getRoomNumber, 90));
        table.getColumns().add(Columns.of("Tip", (Room r) -> r.getType().getDisplayName(), 100));
        table.getColumns().add(Columns.of("Kapasite", Room::getCapacity, 80));
        table.getColumns().add(Columns.of("Gecelik Fiyat", (Room r) -> Columns.money(r.getNightlyPrice()), 120));
        table.getColumns().add(Columns.of("Özellikler", Room::getFeatures, 260));
        table.getColumns().add(Columns.of("Durum", (Room r) -> r.getStatus().getDisplayName(), 110));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        typeCombo.setItems(FXCollections.observableArrayList(RoomType.values()));
        typeCombo.setConverter(new StringConverter<>() {
            @Override public String toString(RoomType t) { return t == null ? "" : t.getDisplayName(); }
            @Override public RoomType fromString(String s) { return null; }
        });

        // Seçim yokken butonlar pasif; seçili odanın durumuna göre durum butonları açılır
        var noSelection = table.getSelectionModel().selectedItemProperty().isNull();
        editButton.disableProperty().bind(noSelection);
        maintenanceButton.disableProperty().bind(noSelection);
        availableButton.disableProperty().bind(noSelection);

        setupStrategyCombo();
        load();
    }

    // ---------- Fiyat stratejisi (Strategy deseni) ----------

    private void setupStrategyCombo() {
        strategyInitializing = true;
        strategyCombo.setItems(FXCollections.observableArrayList(
                new StandardPricing(), new WeekendPricing(), new SeasonalPricing()));
        strategyCombo.setConverter(new StringConverter<>() {
            @Override public String toString(PricingStrategy s) { return s == null ? "" : s.getName(); }
            @Override public PricingStrategy fromString(String s) { return null; }
        });
        PricingStrategy current = Services.reservations().reservations().getPricingStrategy();
        for (PricingStrategy s : strategyCombo.getItems()) {
            if (current != null && s.getClass() == current.getClass()) {
                strategyCombo.setValue(s);
            }
        }
        strategyInitializing = false;
    }

    @FXML
    private void onStrategyChanged() {
        if (strategyInitializing || strategyCombo.getValue() == null) {
            return;
        }
        Services.reservations().reservations().setPricingStrategy(strategyCombo.getValue());
        SceneNavigator.info("Fiyat stratejisi \"" + strategyCombo.getValue().getName()
                + "\" olarak değiştirildi.\nYeni rezervasyonların tutarı bu stratejiye göre hesaplanır.");
    }

    // ---------- Arama ----------

    @FXML
    private void onSearch() {
        load();
    }

    @FXML
    private void onShowAll() {
        numberField.clear();
        capacityField.clear();
        typeCombo.setValue(null);
        load();
    }

    // ---------- CRUD ----------

    @FXML
    private void onNew() {
        RoomFormDialog.showNew().ifPresent(room -> {
            load();
            SceneNavigator.info(room.getRoomNumber() + " numaralı oda eklendi.");
        });
    }

    @FXML
    private void onEdit() {
        Room selected = table.getSelectionModel().getSelectedItem();
        RoomFormDialog.showEdit(selected);
        load();   // iptal edilse bile tabloyu veritabanındaki son haliyle yenile
    }

    @FXML
    private void onMaintenance() {
        Room room = table.getSelectionModel().getSelectedItem();
        if (room.getStatus() == RoomStatus.RESERVED || room.getStatus() == RoomStatus.OCCUPIED) {
            SceneNavigator.error("Rezerve veya dolu oda bakıma alınamaz.\nÖnce rezervasyonun check-out/iptal edilmesi gerekir.");
            return;
        }
        changeStatus(room, RoomStatus.MAINTENANCE);
    }

    @FXML
    private void onMakeAvailable() {
        Room room = table.getSelectionModel().getSelectedItem();
        if (room.getStatus() != RoomStatus.CLEANING && room.getStatus() != RoomStatus.MAINTENANCE) {
            SceneNavigator.error("Yalnızca Temizlikte veya Bakımda olan odalar müsait yapılabilir.\n"
                    + "Seçili oda şu an: " + room.getStatus().getDisplayName());
            return;
        }
        changeStatus(room, RoomStatus.AVAILABLE);
    }

    private void changeStatus(Room room, RoomStatus newStatus) {
        try {
            room.setStatus(newStatus);
            Services.reservations().rooms().updateRoom(room);
        } catch (IllegalArgumentException | DataAccessException e) {
            SceneNavigator.error("Durum değiştirilemedi.\n\n" + e.getMessage());
        }
        load();
    }

    // ---------- Yükleme / filtreleme ----------

    private void load() {
        try {
            List<Room> all = Services.reservations().rooms().listAll();
            List<Room> filtered = new ArrayList<>();
            String number = numberField.getText() == null ? "" : numberField.getText().trim().toLowerCase();
            int minCapacity = parseMinCapacity();
            RoomType type = typeCombo.getValue();
            for (Room r : all) {
                boolean ok = r.getRoomNumber().toLowerCase().contains(number)
                        && (type == null || r.getType() == type)
                        && r.getCapacity() >= minCapacity;
                if (ok) filtered.add(r);
            }
            table.setItems(FXCollections.observableArrayList(filtered));
            countLabel.setText(filtered.size() + " oda listeleniyor (toplam " + all.size() + ")");
        } catch (DataAccessException e) {
            SceneNavigator.error("Odalar yüklenemedi.\n\n" + e.getMessage());
        }
    }

    private int parseMinCapacity() {
        try {
            String t = capacityField.getText();
            return t == null || t.isBlank() ? 0 : Integer.parseInt(t.trim());
        } catch (NumberFormatException e) {
            SceneNavigator.error("Kapasite alanına sayı girin.");
            return 0;
        }
    }
}
