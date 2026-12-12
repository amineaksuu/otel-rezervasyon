package com.otel.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

/** Ekranlar arası geçiş ve ortak mesaj kutuları. */
public final class SceneNavigator {

    private static Stage stage;

    private SceneNavigator() { }

    public static void init(Stage primaryStage) {
        stage = primaryStage;
    }

    public static void goTo(String fxml) {
        try {
            Parent root = FXMLLoader.load(SceneNavigator.class.getResource(fxml));
            if (stage.getScene() == null) {
                stage.setScene(new Scene(root, 1000, 650));
            } else {
                stage.getScene().setRoot(root);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Ekran yüklenemedi: " + fxml, e);
        }
    }

    public static void error(String message) {
        show(Alert.AlertType.ERROR, "Hata", message);
    }

    public static void info(String message) {
        show(Alert.AlertType.INFORMATION, "Bilgi", message);
    }

    private static void show(Alert.AlertType type, String title, String message) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }
}
