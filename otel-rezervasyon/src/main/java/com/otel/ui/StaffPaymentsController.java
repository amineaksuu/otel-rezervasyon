package com.otel.ui;

import com.otel.dao.DataAccessException;
import com.otel.model.Customer;
import com.otel.model.Payment;
import com.otel.model.Reservation;
import com.otel.model.ReservationView;
import com.otel.model.Room;
import com.otel.model.User;
import com.otel.service.Services;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Personelin ödeme sekmesi (Kişi C): rezervasyonların ödeme durumu,
 * seçilen rezervasyonun ödeme geçmişi ve yeni ödeme kaydı.
 */
public class StaffPaymentsController {

    @FXML private TableView<ReservationView> table;
    @FXML private TableView<Payment> historyTable;
    @FXML private Label countLabel;
    @FXML private Label historyPlaceholder;
    @FXML private Label selectedLabel;
    @FXML private HBox formBox;
    @FXML private TextField amountField;
    @FXML private ComboBox<Payment.Method> methodBox;
    @FXML private Label errorLabel;
    @FXML private Button saveButton;

    @FXML
    private void initialize() {
        table.getColumns().add(Columns.of("No", ReservationView::id, 50));
        table.getColumns().add(Columns.of("Müşteri", ReservationView::customerName, 190));
        table.getColumns().add(Columns.of("Oda", ReservationView::roomNumber, 70));
        table.getColumns().add(Columns.of("Toplam Tutar", r -> Columns.money(r.totalPrice()), 120));
        table.getColumns().add(Columns.of("Ödenen", r -> Columns.money(r.paid()), 120));
        table.getColumns().add(Columns.of("Kalan Tutar", r -> Columns.money(due(r)), 120));
        table.getColumns().add(Columns.of("Ödeme Durumu",
                r -> isCancelled(r) ? r.state().getDisplayName() : r.paymentStatus(), 120));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        historyTable.getColumns().add(Columns.of("Tarih", p -> Columns.date(p.getPaidAt().toLocalDate()), 110));
        historyTable.getColumns().add(Columns.of("Tutar", p -> Columns.money(p.getAmount()), 120));
        historyTable.getColumns().add(Columns.of("Yöntem",
                p -> StaffReservationsController.methodName(p.getMethod()), 130));
        historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        methodBox.setItems(FXCollections.observableArrayList(Payment.Method.values()));
        methodBox.setConverter(StaffReservationsController.display(StaffReservationsController::methodName));

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> showDetail(selected));
        showDetail(null);

        load();
    }

    @FXML
    private void onRefresh() {
        load();
    }

    @FXML
    private void onSave() {
        errorLabel.setText("");
        int id = table.getSelectionModel().getSelectedItem().id();
        try {
            BigDecimal amount = parseAmount(amountField.getText());
            if (methodBox.getValue() == null) {
                throw new IllegalArgumentException("Ödeme yöntemi seçilmelidir.");
            }
            // Tablo eskimiş olabilir (ör. diğer sekmede check-out yapıldı): kalan tutar veritabanından yeniden hesaplanır.
            Reservation current = Services.reservations().reservations().load(id);
            BigDecimal due = due(toView(current, customersById(), roomsById()));
            if (amount.compareTo(due) > 0) {
                throw new IllegalArgumentException("Tutar kalan tutarı (" + Columns.money(due) + ") aşamaz.");
            }
            Services.reservations().recordPayment(id, amount, methodBox.getValue());
            load();
            SceneNavigator.info(Columns.money(amount) + " tutarındaki ödeme kaydedildi.");
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
        } catch (DataAccessException e) {
            SceneNavigator.error("Ödeme kaydedilirken veritabanı hatası oluştu.\n\n" + e.getMessage());
        }
    }

    /** "1500", "1500,50", "1500.50" ve "1.500,50" yazımlarını kabul eder ("1.500" = bin beş yüz). */
    static BigDecimal parseAmount(String text) {
        String s = text.trim();
        if (s.matches("\\d{1,3}(\\.\\d{3})+(,\\d{1,2})?")) {
            s = s.replace(".", "");
        } else if (!s.matches("-?\\d+([.,]\\d{1,2})?")) {
            throw new IllegalArgumentException("Geçerli bir tutar girin (ör. 1500,50).");
        }
        BigDecimal amount = new BigDecimal(s.replace(',', '.'));
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Tutar 0'dan büyük olmalıdır.");
        }
        return amount;
    }

    /** Tabloyu yeniler; seçili rezervasyon varsa seçimi korur, böylece geçmiş ve form da yenilenir. */
    private void load() {
        ReservationView selected = table.getSelectionModel().getSelectedItem();
        try {
            Map<Integer, User> customers = customersById();
            Map<Integer, Room> rooms = roomsById();
            List<ReservationView> rows = Services.reservations().reservationsBetween(null, null).stream()
                    .map(r -> toView(r, customers, rooms))
                    .toList();
            table.getSelectionModel().clearSelection();
            table.setItems(FXCollections.observableArrayList(rows));
            countLabel.setText(rows.size() + " rezervasyon listeleniyor");
            if (selected != null) {
                rows.stream().filter(r -> r.id() == selected.id()).findFirst()
                        .ifPresent(r -> table.getSelectionModel().select(r));
            }
        } catch (DataAccessException e) {
            SceneNavigator.error("Ödemeler yüklenemedi.\n\n" + e.getMessage());
        }
    }

    /** Alt bölüm: seçili rezervasyonun ödeme geçmişi ve ödeme formu. */
    private void showDetail(ReservationView r) {
        errorLabel.setText("");
        amountField.clear();
        methodBox.setValue(null);
        historyTable.getItems().clear();
        historyPlaceholder.setText(r == null ? "Geçmişi görmek için bir rezervasyon seçin."
                                             : "Bu rezervasyon için ödeme kaydı yok.");

        boolean payable = r != null && due(r).signum() > 0;
        formBox.setDisable(!payable);
        saveButton.setDisable(!payable);
        if (r == null) {
            selectedLabel.setText("Önce bir rezervasyon seçin.");
            return;
        }
        String title = "No " + r.id() + " - " + r.customerName() + ": ";
        if (payable) {
            selectedLabel.setText(title + Columns.money(due(r)) + " kaldı");
            amountField.setText(due(r).toPlainString().replace('.', ','));   // öneri: kalanın tamamı
        } else {
            selectedLabel.setText(title + (isCancelled(r) ? "iptal edilmiş" : "ödemesi tamamlanmış"));
        }

        try {
            historyTable.getItems().setAll(Services.reservations().paymentsOf(r.id()));
        } catch (DataAccessException e) {
            SceneNavigator.error("Ödeme geçmişi yüklenemedi.\n\n" + e.getMessage());
        }
    }

    /** Tahsil edilecek tutar; müşteri detayında olduğu gibi iptal edilen rezervasyon borç sayılmaz. */
    private static BigDecimal due(ReservationView r) {
        return isCancelled(r) ? BigDecimal.ZERO : r.remaining();
    }

    private static boolean isCancelled(ReservationView r) {
        return "CANCELLED".equals(r.state().getCode());
    }

    private static ReservationView toView(Reservation r, Map<Integer, User> customers, Map<Integer, Room> rooms) {
        User customer = customers.get(r.getCustomerId());
        Room room = rooms.get(r.getRoomId());
        BigDecimal paid = Services.reservations().paymentsOf(r.getId()).stream()
                .map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ReservationView(r.getId(), r.getCustomerId(), customer.getFullName(),
                customer instanceof Customer c ? c.getCustomerNo() : "",
                r.getRoomId(), room.getRoomNumber(), room.getType(),
                r.getCheckInDate(), r.getCheckOutDate(), r.getGuestCount(), r.getTotalPrice(), r.getState(), paid);
    }

    private static Map<Integer, User> customersById() {
        Map<Integer, User> map = new HashMap<>();
        Services.auth().searchCustomers("").forEach(u -> map.put(u.getId(), u));
        return map;
    }

    private static Map<Integer, Room> roomsById() {
        Map<Integer, Room> map = new HashMap<>();
        Services.reservations().rooms().listAll().forEach(room -> map.put(room.getId(), room));
        return map;
    }
}
