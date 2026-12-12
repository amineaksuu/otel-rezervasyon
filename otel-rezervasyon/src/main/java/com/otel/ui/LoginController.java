package com.otel.ui;

import com.otel.dao.DataAccessException;
import com.otel.model.User;
import com.otel.service.Services;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    private void onLogin() {
        errorLabel.setText("");
        try {
            User user = Services.auth().login(loginField.getText(), passwordField.getText());
            // Rol bazlı yönlendirme: if-else yok, her User alt sınıfı kendi ekranını bilir.
            SceneNavigator.goTo(user.getDashboardFxml());
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
        } catch (DataAccessException e) {
            SceneNavigator.error("Veritabanına bağlanılamadı. db.properties ayarlarını kontrol edin.\n\n"
                    + e.getMessage());
        }
    }

    @FXML
    private void onRegister() {
        // TODO(Kişi A): register.fxml + RegisterController -> Services.auth().registerCustomer(...)
        SceneNavigator.info("Kayıt ekranı henüz hazırlanmadı (Kişi A).");
    }
}
