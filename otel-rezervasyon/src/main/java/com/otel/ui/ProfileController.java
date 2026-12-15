package com.otel.ui;

import com.otel.config.SessionManager;
import com.otel.dao.DataAccessException;
import com.otel.model.Customer;
import com.otel.model.User;
import com.otel.service.Services;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Müşterinin kendi profilini görüntülediği, iletişim bilgilerini ve şifresini değiştirdiği sekme (Kişi A).
 * Kullanıcı yalnızca oturumdaki kendi kaydını görür (SessionManager); başka bir müşterinin id'si hiç kullanılmaz.
 */
public class ProfileController {

    private static final String OK_STYLE = "success-text";      // app.css sınıfları
    private static final String ERROR_STYLE = "error-text";

    @FXML private Label nameLabel;
    @FXML private Label customerNoLabel;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private Label contactMessage;

    @FXML private PasswordField oldPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField newPasswordAgainField;
    @FXML private Label passwordMessage;

    @FXML
    private void initialize() {
        User me = SessionManager.getInstance().getCurrentUser();
        if (me == null) {
            return;
        }
        nameLabel.setText(me.getFullName());
        customerNoLabel.setText(me instanceof Customer c ? c.getCustomerNo() : "-");
        emailField.setText(me.getEmail());
        phoneField.setText(me.getPhone());
    }

    @FXML
    private void onSaveContact() {
        try {
            Services.auth().updateMyContact(emailField.getText(), phoneField.getText());
            show(contactMessage, "Bilgileriniz güncellendi.", OK_STYLE);
        } catch (IllegalArgumentException e) {
            show(contactMessage, e.getMessage(), ERROR_STYLE);
        } catch (DataAccessException e) {
            SceneNavigator.error("Kayıt sırasında veritabanı hatası oluştu.\n\n" + e.getMessage());
        }
    }

    @FXML
    private void onChangePassword() {
        if (!newPasswordField.getText().equals(newPasswordAgainField.getText())) {
            show(passwordMessage, "Yeni şifreler birbiriyle aynı değil.", ERROR_STYLE);
            return;
        }
        try {
            Services.auth().changeMyPassword(oldPasswordField.getText(), newPasswordField.getText());
            oldPasswordField.clear();
            newPasswordField.clear();
            newPasswordAgainField.clear();
            show(passwordMessage, "Şifreniz değiştirildi.", OK_STYLE);
        } catch (IllegalArgumentException e) {
            show(passwordMessage, e.getMessage(), ERROR_STYLE);
        } catch (DataAccessException e) {
            SceneNavigator.error("Kayıt sırasında veritabanı hatası oluştu.\n\n" + e.getMessage());
        }
    }

    private void show(Label label, String text, String styleClass) {
        label.setText(text);
        label.getStyleClass().removeAll(OK_STYLE, ERROR_STYLE);
        label.getStyleClass().add(styleClass);
    }
}
