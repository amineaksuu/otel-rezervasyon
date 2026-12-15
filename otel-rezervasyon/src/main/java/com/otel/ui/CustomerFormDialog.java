package com.otel.ui;

import com.otel.dao.DataAccessException;
import com.otel.model.Customer;
import com.otel.model.User;
import com.otel.service.Services;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.util.Optional;

/**
 * Personelin yeni müşteri oluşturduğu veya mevcut müşteriyi düzenlediği pencere (Kişi A).
 * Hata olursa pencere kapanmaz, hata mesajı pencerenin altında gösterilir.
 */
public final class CustomerFormDialog {

    private CustomerFormDialog() { }

    public static Optional<Customer> showNew() {
        return open(null).map(u -> (Customer) u);
    }

    public static Optional<User> showEdit(User customer) {
        return open(customer);
    }

    private static Optional<User> open(User existing) {
        boolean isNew = existing == null;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(isNew ? "Yeni Müşteri" : "Müşteri Düzenle");
        dialog.setHeaderText(isNew ? "Yeni müşteri bilgilerini girin"
                                   : existing.getFullName() + " bilgilerini düzenleyin");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        SceneNavigator.applyTheme(dialog.getDialogPane());

        TextField firstName = new TextField(isNew ? "" : existing.getFirstName());
        TextField lastName  = new TextField(isNew ? "" : existing.getLastName());
        TextField email     = new TextField(isNew ? "" : existing.getEmail());
        TextField phone     = new TextField(isNew ? "" : existing.getPhone());
        phone.setPromptText("05XXXXXXXXX");
        firstName.setPrefWidth(280);
        PasswordField password = new PasswordField();
        password.setPromptText("En az 6 karakter (müşteriye iletin)");
        Label error = new Label();
        error.getStyleClass().add("error-text");
        error.setWrapText(true);
        error.setMaxWidth(320);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(4));
        int row = 0;
        grid.addRow(row++, new Label("Ad:"), firstName);
        grid.addRow(row++, new Label("Soyad:"), lastName);
        grid.addRow(row++, new Label("E-posta:"), email);
        grid.addRow(row++, new Label("Telefon:"), phone);
        if (isNew) {
            grid.addRow(row++, new Label("İlk şifre:"), password);
        }
        grid.add(error, 0, row, 2, 1);
        dialog.getDialogPane().setContent(grid);

        User[] result = new User[1];

        // OK'a basıldığında kaydet; hata varsa olayı tüketip pencereyi açık tut.
        Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        ok.setText("Kaydet");
        ((Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL)).setText("Vazgeç");
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                if (isNew) {
                    result[0] = Services.auth().createCustomerByStaff(firstName.getText(), lastName.getText(),
                            email.getText(), phone.getText(), password.getText());
                } else {
                    existing.setFirstName(firstName.getText().trim());
                    existing.setLastName(lastName.getText().trim());
                    existing.setEmail(email.getText().trim());
                    existing.setPhone(phone.getText().trim());
                    Services.auth().updateCustomerByStaff(existing);
                    result[0] = existing;
                }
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
}
