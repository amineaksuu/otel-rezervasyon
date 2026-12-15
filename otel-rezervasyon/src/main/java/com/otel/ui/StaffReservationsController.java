package com.otel.ui;

import com.otel.dao.DataAccessException;
import com.otel.model.Payment;
import com.otel.model.Reservation;
import com.otel.model.Room;
import com.otel.model.RoomType;
import com.otel.model.User;
import com.otel.service.Services;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

/**
 * Personelin rezervasyon yönetimi sekmesi (Kişi C): filtreleme, müşteri adına rezervasyon,
 * check-in, check-out (kalan tutarın tahsilatıyla) ve iptal.
 */
public class StaffReservationsController {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");

    @FXML private DatePicker fromPicker;
    @FXML private DatePicker toPicker;
    @FXML private TextField customerField;
    @FXML private TextField roomField;
    @FXML private ComboBox<RoomType> typeBox;
    @FXML private TableView<Reservation> table;
    @FXML private Label countLabel;
    @FXML private Label errorLabel;
    @FXML private Button checkInButton;
    @FXML private Button checkOutButton;
    @FXML private Button cancelButton;

    /** Rezervasyon yalnızca id taşır; müşteri adı, oda no ve tip buradan okunur. */
    private final Map<Integer, User> customersById = new HashMap<>();
    private final Map<Integer, Room> roomsById = new HashMap<>();

    @FXML
    private void initialize() {
        typeBox.getItems().add(null);     // "Tümü" seçeneği: filtre yok (metin FXML'deki promptText'ten gelir)
        typeBox.getItems().addAll(RoomType.values());
        typeBox.setConverter(display(RoomType::getDisplayName));

        table.getColumns().add(Columns.of("No", Reservation::getId, 50));
        table.getColumns().add(Columns.of("Müşteri", this::customerName, 170));
        table.getColumns().add(Columns.of("Oda", r -> room(r).getRoomNumber(), 60));
        table.getColumns().add(Columns.of("Tip", r -> room(r).getType().getDisplayName(), 90));
        table.getColumns().add(Columns.of("Giriş", r -> Columns.date(r.getCheckInDate()), 100));
        table.getColumns().add(Columns.of("Çıkış", r -> Columns.date(r.getCheckOutDate()), 100));
        table.getColumns().add(Columns.of("Gece", Reservation::getNights, 60));
        table.getColumns().add(Columns.of("Kişi", Reservation::getGuestCount, 60));
        table.getColumns().add(Columns.of("Tutar", r -> Columns.money(r.getTotalPrice()), 110));
        table.getColumns().add(Columns.of("Durum", r -> r.getState().getDisplayName(), 110));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> updateButtons(selected));
        updateButtons(null);

        load();
    }

    /** Butonlar yalnızca yol gösterir; geçişin geçerli olup olmadığına yine State sınıfları karar verir. */
    private void updateButtons(Reservation r) {
        checkInButton.setDisable(r == null || !"CONFIRMED".equals(r.getState().getCode()));
        checkOutButton.setDisable(r == null || !"CHECKED_IN".equals(r.getState().getCode()));
        cancelButton.setDisable(r == null || !r.isCancellable());
    }

    @FXML
    private void onFilter() {
        load();
    }

    @FXML
    private void onClear() {
        fromPicker.setValue(null);
        toPicker.setValue(null);
        customerField.clear();
        roomField.clear();
        typeBox.setValue(null);
        load();
    }

    @FXML
    private void onNew() {
        NewReservationDialog.show().ifPresent(r -> {
            load();
            SceneNavigator.info("Rezervasyon oluşturuldu.\nRezervasyon no: " + r.getId()
                    + "\nToplam tutar: " + Columns.money(r.getTotalPrice()));
        });
    }

    @FXML
    private void onCheckIn() {
        Reservation r = table.getSelectionModel().getSelectedItem();
        String warning = r.getCheckInDate().equals(LocalDate.now()) ? ""
                : "\n\nDikkat: Giriş tarihi bugün değil (" + Columns.date(r.getCheckInDate()) + ").";
        if (confirm("Check-in", describe(r) + " için check-in yapılsın mı?" + warning, "Check-in yap")) {
            run(() -> Services.reservations().checkIn(r.getId()), "Check-in yapıldı.");
        }
    }

    @FXML
    private void onCheckOut() {
        Reservation r = table.getSelectionModel().getSelectedItem();
        BigDecimal remaining;
        try {
            BigDecimal paid = Services.reservations().paymentsOf(r.getId()).stream()
                    .map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            remaining = r.getTotalPrice().subtract(paid).max(BigDecimal.ZERO);
        } catch (DataAccessException e) {
            SceneNavigator.error("Ödeme bilgileri yüklenemedi.\n\n" + e.getMessage());
            return;
        }

        ComboBox<Payment.Method> methodBox = new ComboBox<>(FXCollections.observableArrayList(Payment.Method.values()));
        methodBox.setConverter(display(StaffReservationsController::methodName));
        methodBox.setPromptText("Ödeme yöntemi seçin");
        methodBox.setMaxWidth(Double.MAX_VALUE);

        VBox content = new VBox(10, new Label(describe(r)));
        if (remaining.signum() > 0) {
            content.getChildren().addAll(new Label("Tahsil edilecek tutar: " + Columns.money(remaining)), methodBox);
        } else {
            content.getChildren().add(new Label("Ödemenin tamamı alınmış, tahsil edilecek tutar yok."));
        }

        ButtonType ok = new ButtonType("Check-out yap", ButtonBar.ButtonData.OK_DONE);
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Check-out");
        dialog.setHeaderText("Check-out ve ödeme");
        dialog.getDialogPane().getButtonTypes().addAll(ok, new ButtonType("Vazgeç", ButtonBar.ButtonData.CANCEL_CLOSE));
        dialog.getDialogPane().setContent(content);
        SceneNavigator.applyTheme(dialog.getDialogPane());
        if (remaining.signum() > 0) {     // tahsilat varsa yöntem seçilmeden onaylanamaz
            dialog.getDialogPane().lookupButton(ok).disableProperty().bind(methodBox.valueProperty().isNull());
        }

        if (dialog.showAndWait().filter(b -> b == ok).isPresent()) {
            run(() -> Services.reservations().checkOutAndPay(r.getId(), methodBox.getValue()), "Check-out yapıldı.");
        }
    }

    @FXML
    private void onCancel() {
        Reservation r = table.getSelectionModel().getSelectedItem();
        if (confirm("Rezervasyon İptali", describe(r) + " rezervasyonu iptal edilsin mi?", "Evet, iptal et")) {
            run(() -> Services.reservations().cancel(r.getId()), "Rezervasyon iptal edildi.");
        }
    }

    /** İşlemi çalıştırır, sonucu bildirir; hata olsa bile tabloyu veritabanındaki son haliyle yeniler. */
    private void run(Runnable action, String successMessage) {
        try {
            action.run();
            SceneNavigator.info(successMessage);
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            SceneNavigator.error(e.getMessage());
        } catch (DataAccessException e) {
            SceneNavigator.error("İşlem sırasında veritabanı hatası oluştu.\n\n" + e.getMessage());
        }
        load();
    }

    private boolean confirm(String title, String message, String yesText) {
        ButtonType yes = new ButtonType(yesText, ButtonBar.ButtonData.YES);
        ButtonType no = new ButtonType("Vazgeç", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, yes, no);
        alert.setTitle(title);
        alert.setHeaderText(null);
        SceneNavigator.applyTheme(alert.getDialogPane());
        return alert.showAndWait().orElse(no) == yes;
    }

    private void load() {
        LocalDate from = fromPicker.getValue();
        LocalDate to = toPicker.getValue();
        if (from != null && to != null && to.isBefore(from)) {
            errorLabel.setText("Bitiş tarihi başlangıç tarihinden önce olamaz.");
            return;
        }
        errorLabel.setText("");
        try {
            Services.auth().searchCustomers("").forEach(u -> customersById.put(u.getId(), u));
            Services.reservations().rooms().listAll().forEach(room -> roomsById.put(room.getId(), room));
            List<Reservation> rows = Services.reservations().reservationsBetween(null, null).stream()
                    // seçilen günlere değen rezervasyonlar; giriş ve çıkış günleri dahil, boş tarih sınırsız
                    .filter(r -> from == null || !r.getCheckOutDate().isBefore(from))
                    .filter(r -> to == null || !r.getCheckInDate().isAfter(to))
                    .filter(r -> contains(customerName(r), customerField.getText()))
                    .filter(r -> contains(room(r).getRoomNumber(), roomField.getText()))
                    .filter(r -> typeBox.getValue() == null || room(r).getType() == typeBox.getValue())
                    .toList();
            table.setItems(FXCollections.observableArrayList(rows));
            countLabel.setText(rows.size() + " rezervasyon listeleniyor");
        } catch (DataAccessException e) {
            SceneNavigator.error("Rezervasyonlar yüklenemedi.\n\n" + e.getMessage());
        }
    }

    private String customerName(Reservation r) {
        return customersById.get(r.getCustomerId()).getFullName();
    }

    private Room room(Reservation r) {
        return roomsById.get(r.getRoomId());
    }

    private String describe(Reservation r) {
        return customerName(r) + " - Oda " + room(r).getRoomNumber()
                + " (" + Columns.date(r.getCheckInDate()) + " - " + Columns.date(r.getCheckOutDate()) + ")";
    }

    static String methodName(Payment.Method method) {
        return switch (method) {
            case CASH -> "Nakit";
            case CREDIT_CARD -> "Kredi Kartı";
            case TRANSFER -> "Havale / EFT";
        };
    }

    /** Türkçe büyük/küçük harf kurallarıyla (İ/i, I/ı) içerme kontrolü. */
    static boolean contains(String text, String keyword) {
        return text.toLowerCase(TR).contains(keyword.trim().toLowerCase(TR));
    }

    /** ComboBox'larda nesnenin okunabilir adını gösterir. */
    static <T> StringConverter<T> display(Function<T, String> text) {
        return new StringConverter<>() {
            @Override public String toString(T value) { return value == null ? "" : text.apply(value); }
            @Override public T fromString(String s) { return null; }   // düzenlenebilir ComboBox yok
        };
    }
}
