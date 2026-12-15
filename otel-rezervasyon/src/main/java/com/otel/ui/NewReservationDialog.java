package com.otel.ui;

import com.otel.dao.DataAccessException;
import com.otel.model.Customer;
import com.otel.model.Reservation;
import com.otel.model.Room;
import com.otel.model.User;
import com.otel.service.Services;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Personelin müşteri adına rezervasyon yaptığı pencere (Kişi C).
 * Tarih veya kişi sayısı değiştikçe müsait odalar yeniden aranır.
 * Hata olursa pencere kapanmaz, hata mesajı pencerenin altında gösterilir.
 */
public final class NewReservationDialog {

    private static final int MAX_GUESTS = 20;

    private final TextField customerSearch = new TextField();
    private final ComboBox<User> customerBox = new ComboBox<>();
    private final DatePicker checkIn = new DatePicker(LocalDate.now());
    private final DatePicker checkOut = new DatePicker(LocalDate.now().plusDays(1));
    private final Spinner<Integer> guests = new Spinner<>(1, MAX_GUESTS, 1);
    private final ComboBox<Room> roomBox = new ComboBox<>();
    private final Label total = new Label();
    private final Label error = new Label();

    private NewReservationDialog() { }

    public static Optional<Reservation> show() {
        List<User> customers;
        try {
            customers = Services.auth().searchCustomers("");
        } catch (DataAccessException e) {
            SceneNavigator.error("Müşteriler yüklenemedi.\n\n" + e.getMessage());
            return Optional.empty();
        }
        return new NewReservationDialog().open(customers);
    }

    private Optional<Reservation> open(List<User> customers) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Yeni Rezervasyon");
        dialog.setHeaderText("Müşteri adına rezervasyon oluşturun");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        SceneNavigator.applyTheme(dialog.getDialogPane());

        customerSearch.setPromptText("Ad, soyad veya müşteri no ile daraltın");
        customerBox.setItems(FXCollections.observableArrayList(customers));
        customerBox.setConverter(StaffReservationsController.display(NewReservationDialog::customerText));
        customerBox.setPromptText("Müşteri seçin");
        customerSearch.textProperty().addListener((obs, old, keyword) -> {
            customerBox.setValue(null);
            customerBox.setItems(FXCollections.observableArrayList(customers.stream()
                    .filter(u -> StaffReservationsController.contains(customerText(u), keyword)).toList()));
            if (customerBox.getItems().size() == 1) {
                customerBox.setValue(customerBox.getItems().get(0));
            }
        });

        roomBox.setConverter(StaffReservationsController.display(NewReservationDialog::roomText));
        checkIn.valueProperty().addListener((obs, old, v) -> searchRooms());
        checkOut.valueProperty().addListener((obs, old, v) -> searchRooms());
        guests.valueProperty().addListener((obs, old, v) -> searchRooms());
        roomBox.valueProperty().addListener((obs, old, room) -> updateTotal(room));

        customerSearch.setPrefWidth(340);
        customerBox.setPrefWidth(340);
        checkIn.setPrefWidth(340);
        checkOut.setPrefWidth(340);
        guests.setPrefWidth(340);
        roomBox.setPrefWidth(340);
        error.getStyleClass().add("error-text");
        error.setWrapText(true);
        error.setMaxWidth(420);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(4));
        int row = 0;
        grid.addRow(row++, fieldLabel("Müşteri ara"), customerSearch);
        grid.addRow(row++, fieldLabel("Müşteri"), customerBox);
        grid.addRow(row++, fieldLabel("Giriş tarihi"), checkIn);
        grid.addRow(row++, fieldLabel("Çıkış tarihi"), checkOut);
        grid.addRow(row++, fieldLabel("Kişi sayısı"), guests);
        grid.addRow(row++, fieldLabel("Müsait oda"), roomBox);
        grid.addRow(row++, fieldLabel("Toplam tutar"), total);
        grid.add(error, 0, row, 2, 1);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setPrefHeight(480);   // hata mesajı çıkınca içerik sıkışmasın

        searchRooms();

        Reservation[] result = new Reservation[1];

        // OK'a basıldığında kaydet; hata varsa olayı tüketip pencereyi açık tut.
        Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        ok.setText("Rezervasyon Yap");
        ((Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL)).setText("Vazgeç");
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                result[0] = book();
            } catch (IllegalArgumentException e) {
                error.setText(e.getMessage());
                event.consume();
            } catch (DataAccessException e) {
                error.setText("Veritabanı hatası: " + e.getMessage());
                event.consume();
            }
        });

        Optional<ButtonType> pressed = dialog.showAndWait();
        return pressed.isPresent() && pressed.get() == ButtonType.OK ? Optional.ofNullable(result[0]) : Optional.empty();
    }

    private Reservation book() {
        if (customerBox.getValue() == null) {
            throw new IllegalArgumentException("Müşteri seçilmelidir.");
        }
        if (roomBox.getValue() == null) {
            throw new IllegalArgumentException("Oda seçilmelidir.");
        }
        return Services.reservations().bookForCustomer(customerBox.getValue().getId(), roomBox.getValue().getId(),
                checkIn.getValue(), checkOut.getValue(), guests.getValue());
    }

    /** Seçilen tarih ve kişi sayısına uygun odaları listeler; önceki oda seçimi geçersiz sayılır. */
    private void searchRooms() {
        error.setText("");
        roomBox.setValue(null);
        roomBox.getItems().clear();
        roomBox.setPromptText("Müsait oda yok");
        try {
            roomBox.getItems().setAll(Services.reservations().searchAvailableRooms(
                    checkIn.getValue(), checkOut.getValue(), guests.getValue(), null));
            if (!roomBox.getItems().isEmpty()) {
                roomBox.setPromptText(roomBox.getItems().size() + " müsait oda, seçin");
            }
        } catch (IllegalArgumentException e) {
            error.setText(e.getMessage());
        } catch (DataAccessException e) {
            error.setText("Veritabanı hatası: " + e.getMessage());
        }
    }

    /** Kayıtta kullanılacak fiyat stratejisiyle toplamı önceden gösterir. */
    private void updateTotal(Room room) {
        total.setText(room == null ? "" : Columns.money(Services.reservations().reservations().getPricingStrategy()
                .calculate(room, checkIn.getValue(), checkOut.getValue())));
    }

    private static String customerText(User u) {
        return u.getFullName() + (u instanceof Customer c ? " (" + c.getCustomerNo() + ")" : "");
    }

    private static String roomText(Room r) {
        return r.getRoomNumber() + " - " + r.getType().getDisplayName() + ", " + r.getCapacity() + " kişilik, "
                + Columns.money(r.getNightlyPrice()) + "/gece";
    }

    private static Label fieldLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        return label;
    }
}
