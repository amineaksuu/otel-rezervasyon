package com.otel.ui;

import com.otel.dao.DataAccessException;
import com.otel.factory.RoomFactory;
import com.otel.model.Room;
import com.otel.model.RoomType;
import com.otel.service.Services;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Personelin yeni oda eklediği veya mevcut odayı düzenlediği pencere (Kişi B).
 * Yeni odada tip seçilince RoomFactory.createWithDefaults ile kapasite ve özellikler otomatik dolar.
 * Hata olursa pencere kapanmaz, hata mesajı pencerenin altında gösterilir.
 */
public final class RoomFormDialog {

    private RoomFormDialog() { }

    public static Optional<Room> showNew() {
        return open(null);
    }

    public static Optional<Room> showEdit(Room room) {
        return open(room);
    }

    private static Optional<Room> open(Room existing) {
        boolean isNew = existing == null;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(isNew ? "Yeni Oda" : "Oda Düzenle");
        dialog.setHeaderText(isNew ? "Yeni oda bilgilerini girin"
                : existing.getRoomNumber() + " numaralı odayı düzenleyin");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        SceneNavigator.applyTheme(dialog.getDialogPane());

        TextField number = new TextField(isNew ? "" : existing.getRoomNumber());
        number.setPrefWidth(280);
        ComboBox<RoomType> type = new ComboBox<>(FXCollections.observableArrayList(RoomType.values()));
        type.setConverter(new StringConverter<>() {
            @Override public String toString(RoomType t) { return t == null ? "" : t.getDisplayName(); }
            @Override public RoomType fromString(String s) { return null; }
        });
        TextField capacity = new TextField();
        TextField price = new TextField();
        price.setPromptText("Gecelik fiyat (TL), ör. 1500");
        TextField features = new TextField();

        if (isNew) {
            // FACTORY: tip değişince o tipin varsayılan kapasite ve özellikleri forma gelir
            type.valueProperty().addListener((obs, old, selected) -> {
                if (selected != null) {
                    Room defaults = RoomFactory.createWithDefaults(selected);
                    capacity.setText(String.valueOf(defaults.getCapacity()));
                    features.setText(defaults.getFeatures());
                }
            });
            type.setValue(RoomType.STANDARD);
        } else {
            type.setValue(existing.getType());
            type.setDisable(true);   // tip değişirse nesnenin sınıfı da değişmesi gerekir; bu yüzden kilitli
            capacity.setText(String.valueOf(existing.getCapacity()));
            price.setText(existing.getNightlyPrice().toPlainString());
            features.setText(existing.getFeatures());
        }

        Label error = new Label();
        error.getStyleClass().add("error-text");
        error.setWrapText(true);
        error.setMaxWidth(320);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(4));
        int row = 0;
        grid.addRow(row++, new Label("Oda no:"), number);
        grid.addRow(row++, new Label("Tip:"), type);
        grid.addRow(row++, new Label("Kapasite:"), capacity);
        grid.addRow(row++, new Label("Gecelik fiyat:"), price);
        grid.addRow(row++, new Label("Özellikler:"), features);
        grid.add(error, 0, row, 2, 1);
        dialog.getDialogPane().setContent(grid);

        Room[] result = new Room[1];

        Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        ok.setText("Kaydet");
        ((Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL)).setText("Vazgeç");
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                int cap = Integer.parseInt(capacity.getText().trim());
                BigDecimal nightly = new BigDecimal(price.getText().trim().replace(',', '.'));
                if (isNew) {
                    result[0] = Services.reservations().rooms().createRoom(
                            type.getValue(), number.getText(), cap, nightly, features.getText().trim());
                } else {
                    existing.setRoomNumber(number.getText().trim());
                    existing.setCapacity(cap);
                    existing.setNightlyPrice(nightly);
                    existing.setFeatures(features.getText().trim());
                    Services.reservations().rooms().updateRoom(existing);
                    result[0] = existing;
                }
            } catch (NumberFormatException e) {
                error.setText("Kapasite tam sayı, fiyat sayı olmalı (ör. 1500 veya 1500.50).");
                event.consume();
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
