package com.otel.ui;

import com.otel.config.SessionManager;
import com.otel.service.Services;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/** Müşteri ve personel ana ekranlarının ortak controller'ı (üst bar: hoş geldin + çıkış). */
public class DashboardController {

    @FXML private Label welcomeLabel;

    @FXML
    private void initialize() {
        var user = SessionManager.getInstance().getCurrentUser();
        // Bu ekrana yalnızca LoginController başarılı girişten sonra yönlendirir.
        welcomeLabel.setText(user != null ? "Hoş geldiniz, " + user.getFullName() : "");
    }

    @FXML
    private void onLogout() {
        Services.auth().logout();
        SceneNavigator.goTo("login.fxml");
    }
}
