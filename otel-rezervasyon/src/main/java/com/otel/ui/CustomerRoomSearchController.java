package com.otel.ui;

import com.otel.dao.DataAccessException;
import com.otel.model.Room;
import com.otel.model.RoomType;
import com.otel.pricing.PricingStrategy;
import com.otel.service.Services;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableView;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Müşterinin oda arama sekmesi (Kişi B). Tarih + kişi sayısı + tip ile müsait odaları listeler;
 * tahmini toplam, personelin seçtiği fiyat stratejisiyle hesaplanır.
 * "Rezerve Et" butonu Kişi C'nin işi: seçili oda için getSelectedRoom(), getCheckIn(), getCheckOut(),
 * getGuests() kullanılarak Services.reservations().bookForMe(...) çağrılır.
 */
public class CustomerRoomSearchController {

    @FXML private DatePicker checkInPicker;
    @FXML private DatePicker checkOutPicker;
    @FXML private Spinner<Integer> guestSpinner;
    @FXML private ComboBox<RoomType> typeCombo;
    @FXML private TableView<Room> table;
    @FXML private Label summaryLabel;

    @FXML
    private void initialize() {
        guestSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 1));

        typeCombo.setItems(FXCollections.observableArrayList(RoomType.values()));
        typeCombo.setConverter(new StringConverter<>() {
            @Override public String toString(RoomType t) { return t == null ? "" : t.getDisplayName(); }
            @Override public RoomType fromString(String s) { return null; }
        });

        // Geçmiş günler seçilemez; çıkış, girişten en az 1 gün sonra olmalı
        checkInPicker.setDayCellFactory(p -> new DateCell() {
            @Override public void updateItem(LocalDate d, boolean empty) {
                super.updateItem(d, empty);
                setDisable(empty || d.isBefore(LocalDate.now()));
            }
        });
        checkOutPicker.setDayCellFactory(p -> new DateCell() {
            @Override public void updateItem(LocalDate d, boolean empty) {
                super.updateItem(d, empty);
                LocalDate in = checkInPicker.getValue();
                LocalDate min = in == null ? LocalDate.now().plusDays(1) : in.plusDays(1);
                setDisable(empty || d.isBefore(min));
            }
        });

        table.getColumns().add(Columns.of("Oda No", Room::getRoomNumber, 80));
        table.getColumns().add(Columns.of("Tip", (Room r) -> r.getType().getDisplayName(), 90));
        table.getColumns().add(Columns.of("Özellikler", Room::getFeatures, 240));
        table.getColumns().add(Columns.of("Kapasite", Room::getCapacity, 80));
        table.getColumns().add(Columns.of("Gecelik Fiyat", (Room r) -> Columns.money(r.getNightlyPrice()), 120));
        table.getColumns().add(Columns.of("Tahmini Toplam", this::estimatedTotal, 130));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    @FXML
    private void onSearch() {
        LocalDate in = checkInPicker.getValue();
        LocalDate out = checkOutPicker.getValue();
        if (in == null || out == null) {
            SceneNavigator.error("Giriş ve çıkış tarihlerini seçin.");
            return;
        }
        try {
            int guests = Integer.parseInt(guestSpinner.getEditor().getText().trim());
            List<Room> rooms = Services.reservations().searchAvailableRooms(in, out, guests, typeCombo.getValue());
            table.setItems(FXCollections.observableArrayList(rooms));
            long nights = ChronoUnit.DAYS.between(in, out);
            summaryLabel.setText(rooms.size() + " müsait oda bulundu · " + nights + " gece · " + guests + " kişi · "
                    + Services.reservations().reservations().getPricingStrategy().getName());
        } catch (NumberFormatException e) {
            SceneNavigator.error("Kişi sayısı için bir sayı girin.");
        } catch (IllegalArgumentException e) {
            SceneNavigator.error(e.getMessage());          // ör. geçersiz tarih aralığı
        } catch (DataAccessException e) {
            SceneNavigator.error("Arama sırasında veritabanı hatası oluştu.\n\n" + e.getMessage());
        }
    }

    /** Tutar, aktif fiyat stratejisiyle (Strategy) hesaplanır; gece sayısı x fiyat ile aynı olmak zorunda değil. */
    private String estimatedTotal(Room room) {
        PricingStrategy strategy = Services.reservations().reservations().getPricingStrategy();
        return Columns.money(strategy.calculate(room, checkInPicker.getValue(), checkOutPicker.getValue()));
    }

    // ---- Kişi C için erişimciler ----
    public Room getSelectedRoom() { return table.getSelectionModel().getSelectedItem(); }
    public LocalDate getCheckIn() { return checkInPicker.getValue(); }
    public LocalDate getCheckOut() { return checkOutPicker.getValue(); }
    public int getGuests() { return Integer.parseInt(guestSpinner.getEditor().getText().trim()); }
}
