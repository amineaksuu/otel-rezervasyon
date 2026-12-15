package com.otel;

import com.otel.ui.SceneNavigator;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        SceneNavigator.init(stage);
        stage.setTitle("28 Hotel - Rezervasyon ve Müşteri Takip Sistemi");
        stage.getIcons().add(new Image(App.class.getResourceAsStream("ui/images/logo-emblem.png")));  // pencere simgesi
        SceneNavigator.goTo("login.fxml");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
