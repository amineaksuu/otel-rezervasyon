package com.otel;

import com.otel.ui.SceneNavigator;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        SceneNavigator.init(stage);
        stage.setTitle("Otel Rezervasyon ve Müşteri Takip Sistemi");
        SceneNavigator.goTo("login.fxml");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
