package com.otel.ui;

import com.otel.model.Room;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Müşterinin rezervasyon özetini görüp onayladığı pencere (Kişi C). Kayıt yapmaz, yalnızca onay alır. */
public final class ReservationConfirmDialog {

    private ReservationConfirmDialog() { }

    /** @return müşteri onayladıysa true */
    public static boolean show(Room room, LocalDate checkIn, LocalDate checkOut, int guests, BigDecimal total) {
        ButtonType confirm = new ButtonType("Onayla", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType("Vazgeç", ButtonBar.ButtonData.CANCEL_CLOSE);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Rezervasyon Onayı");
        dialog.setHeaderText("Rezervasyon bilgilerinizi kontrol edin");
        dialog.getDialogPane().getButtonTypes().addAll(confirm, cancel);
        SceneNavigator.applyTheme(dialog.getDialogPane());

        GridPane grid = new GridPane();
        grid.setHgap(24);
        grid.setVgap(10);
        grid.setPadding(new Insets(4));
        int row = 0;
        grid.addRow(row++, label("Oda", "field-label"),
                label(room.getRoomNumber() + " - " + room.getType().getDisplayName(), "value-strong"));
        grid.addRow(row++, label("Giriş tarihi", "field-label"), label(Columns.date(checkIn), "value-strong"));
        grid.addRow(row++, label("Çıkış tarihi", "field-label"), label(Columns.date(checkOut), "value-strong"));
        grid.addRow(row++, label("Gece sayısı", "field-label"),
                label(String.valueOf(ChronoUnit.DAYS.between(checkIn, checkOut)), "value-strong"));
        grid.addRow(row++, label("Kişi sayısı", "field-label"), label(String.valueOf(guests), "value-strong"));
        grid.addRow(row, label("Toplam tutar", "field-label"), label(Columns.money(total), "stat-value"));
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setPrefWidth(400);

        return dialog.showAndWait().orElse(cancel) == confirm;
    }

    private static Label label(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        return label;
    }
}
