package com.otel.ui;

import com.otel.dao.DataAccessException;
import com.otel.model.Reservation;
import com.otel.model.Room;
import com.otel.model.RoomType;
import com.otel.pricing.PricingStrategy;
import com.otel.service.ReservationService;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Müşterinin oda arama sekmesi (Kişi B). Tarih + kişi sayısı + tip ile müsait odaları listeler;
 * tahmini toplam, personelin seçtiği fiyat stratejisiyle hesaplanır.
 * "Rezerve Et" (Kişi C): seçili oda için onay alınır ve Services.reservations().bookForMe(...) çağrılır.
 */
public class CustomerRoomSearchController {

    @FXML private DatePicker checkInPicker;
    @FXML private DatePicker checkOutPicker;
    @FXML private Spinner<Integer> guestSpinner;
    @FXML private ComboBox<RoomType> typeCombo;
    @FXML private TableView<Room> table;
    @FXML private Label summaryLabel;
    @FXML private Label errorLabel;

    /** Tablodaki sonuçların ait olduğu son başarılı arama; rezervasyon yalnızca bu kriterlerle yapılır. */
    private record Search(LocalDate in, LocalDate out, int guests, RoomType type) { }

    private Search lastSearch;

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

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> errorLabel.setText(""));
    }

    @FXML
    private void onSearch() {
        errorLabel.setText("");
        LocalDate in = checkInPicker.getValue();
        LocalDate out = checkOutPicker.getValue();
        if (in == null || out == null) {
            SceneNavigator.error("Giriş ve çıkış tarihlerini seçin.");
            return;
        }
        try {
            int guests = Integer.parseInt(guestSpinner.getEditor().getText().trim());
            showRooms(new Search(in, out, guests, typeCombo.getValue()));
        } catch (NumberFormatException e) {
            SceneNavigator.error("Kişi sayısı için bir sayı girin.");
        } catch (IllegalArgumentException e) {
            SceneNavigator.error(e.getMessage());          // ör. geçersiz tarih aralığı
        } catch (DataAccessException e) {
            SceneNavigator.error("Arama sırasında veritabanı hatası oluştu.\n\n" + e.getMessage());
        }
    }

    private void showRooms(Search s) {
        List<Room> rooms = Services.reservations().searchAvailableRooms(s.in(), s.out(), s.guests(), s.type());
        table.setItems(FXCollections.observableArrayList(rooms));
        lastSearch = s;
        long nights = ChronoUnit.DAYS.between(s.in(), s.out());
        summaryLabel.setText(rooms.size() + " müsait oda bulundu · " + nights + " gece · " + s.guests() + " kişi · "
                + Services.reservations().reservations().getPricingStrategy().getName());
    }

    // ---- Rezervasyon (Kişi C) ----
    @FXML
    private void onReserve() {
        errorLabel.setText("");
        Room room = getSelectedRoom();
        LocalDate in = getCheckIn();
        LocalDate out = getCheckOut();
        int guests;
        try {
            ReservationService.validateDates(in, out);
            guests = getGuests();
        } catch (NumberFormatException e) {            // IllegalArgumentException'ın alt sınıfı, önce yakalanmalı
            errorLabel.setText("Kişi sayısı için bir sayı girin.");
            return;
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
            return;
        }
        if (lastSearch == null) {
            errorLabel.setText("Önce \"Ara\" ile müsait odaları listeleyin.");
            return;
        }
        // Aramadan sonra tarih/kişi değiştiyse tablodaki müsaitlik ve tutarlar artık geçerli değildir
        if (!in.equals(lastSearch.in()) || !out.equals(lastSearch.out()) || guests != lastSearch.guests()) {
            errorLabel.setText("Tarih veya kişi sayısı değişti. Lütfen yeniden \"Ara\" butonuna basın.");
            return;
        }
        if (room == null) {
            errorLabel.setText("Lütfen listeden bir oda seçin.");
            return;
        }

        BigDecimal total = Services.reservations().reservations().getPricingStrategy().calculate(room, in, out);
        if (!ReservationConfirmDialog.show(room, in, out, guests, total)) {
            return;
        }

        try {
            Reservation r = Services.reservations().bookForMe(room.getId(), in, out, guests);
            refreshRooms("Rezervasyonunuz oluşturuldu ancak oda listesi yenilenemedi.");
            SceneNavigator.info("Rezervasyonunuz oluşturuldu.\n\nRezervasyon no: " + r.getId()
                    + "\nOda: " + room.getRoomNumber()
                    + "\nToplam tutar: " + Columns.money(r.getTotalPrice())
                    + "\n\n\"Rezervasyonlarım\" sekmesinde \"Yenile\" ile görebilirsiniz.");
        } catch (IllegalArgumentException e) {         // ör. oda bu sırada başkası tarafından rezerve edildi
            refreshRooms("");
            errorLabel.setText(e.getMessage());
        } catch (DataAccessException e) {
            // Kayıt eklendikten sonra (oda durumu/günlük yazılırken) da oluşabilir; kesin "yapılmadı" denmez
            errorLabel.setText("Veritabanı hatası: " + e.getMessage()
                    + " Tekrar denemeden önce \"Rezervasyonlarım\" sekmesini kontrol edin.");
        }
    }

    /** Son aramayı tekrarlar; yenileme hatası, tamamlanmış rezervasyonu başarısız göstermemelidir. */
    private void refreshRooms(String failureMessage) {
        try {
            showRooms(lastSearch);
        } catch (DataAccessException e) {
            errorLabel.setText(failureMessage);
        }
    }

    /** Tutar, aktif fiyat stratejisiyle (Strategy) hesaplanır; gece sayısı x fiyat ile aynı olmak zorunda değil. */
    private String estimatedTotal(Room room) {
        PricingStrategy strategy = Services.reservations().reservations().getPricingStrategy();
        return Columns.money(strategy.calculate(room, checkInPicker.getValue(), checkOutPicker.getValue()));
    }

    // ---- Form erişimcileri ----
    public Room getSelectedRoom() { return table.getSelectionModel().getSelectedItem(); }
    public LocalDate getCheckIn() { return checkInPicker.getValue(); }
    public LocalDate getCheckOut() { return checkOutPicker.getValue(); }
    public int getGuests() { return Integer.parseInt(guestSpinner.getEditor().getText().trim()); }
}
