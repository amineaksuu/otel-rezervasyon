package com.otel.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.DialogPane;
import javafx.stage.Stage;

import java.io.IOException;

/** Ekranlar arası geçiş, ortak tema (app.css) ve ortak mesaj kutuları. */
public final class SceneNavigator {

    private static final String THEME = SceneNavigator.class.getResource("app.css").toExternalForm();
    private static Stage stage;

    private SceneNavigator() { }

    public static void init(Stage primaryStage) {
        stage = primaryStage;
        stage.setMinWidth(900);
        stage.setMinHeight(600);
    }

    public static void goTo(String fxml) {
        try {
            Parent root = FXMLLoader.load(SceneNavigator.class.getResource(fxml));
            if (stage.getScene() == null) {
                Scene scene = new Scene(root, 1100, 700);
                scene.getStylesheets().add(THEME);
                stage.setScene(scene);
            } else {
                stage.getScene().setRoot(root);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Ekran yüklenemedi: " + fxml, e);
        }
    }

    /** Kodla oluşturulan Dialog'lara da aynı temayı uygular. */
    public static void applyTheme(DialogPane pane) {
        pane.getStylesheets().add(THEME);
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
        applyTheme(a.getDialogPane());
        a.showAndWait();
    }
}
