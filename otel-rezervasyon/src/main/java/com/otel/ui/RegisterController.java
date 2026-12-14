package com.otel.ui;

import com.otel.dao.DataAccessException;
import com.otel.model.Customer;
import com.otel.service.Services;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Müşterinin kendi kendine kayıt olduğu ekran (Kişi A).
 * Controller yalnızca formdaki değerleri toplar ve servise iletir;
 * doğrulama kuralları (e-posta biçimi, telefon, şifre uzunluğu, aynı e-posta) AuthService'te.
 */
public class RegisterController {

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField passwordAgainField;
    @FXML private Label errorLabel;

    @FXML
    private void onRegister() {
        errorLabel.setText("");

        // Şifre tekrarı yalnızca bu ekranı ilgilendirdiği için burada kontrol ediliyor.
        if (!passwordField.getText().equals(passwordAgainField.getText())) {
            errorLabel.setText("Şifreler birbiriyle aynı değil.");
            return;
        }

        try {
            Customer c = Services.auth().registerCustomer(
                    firstNameField.getText(),
                    lastNameField.getText(),
                    emailField.getText(),
                    phoneField.getText(),
                    passwordField.getText());

            SceneNavigator.info("Kaydınız oluşturuldu.\nMüşteri numaranız: " + c.getCustomerNo()
                    + "\n\nE-posta adresiniz veya müşteri numaranızla giriş yapabilirsiniz.");
            SceneNavigator.goTo("login.fxml");
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());          // doğrulama hatası: formun altında gösterilir
        } catch (DataAccessException e) {
            SceneNavigator.error("Kayıt sırasında veritabanı hatası oluştu.\n\n" + e.getMessage());
        }
    }

    @FXML
    private void onBack() {
        SceneNavigator.goTo("login.fxml");
    }
}
