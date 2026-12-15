package com.otel.ui;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.TableColumn;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Function;

/** TableView sütunlarını tek satırda oluşturmak ve tarih/para biçimlendirmek için yardımcı sınıf. */
public final class Columns {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final NumberFormat MONEY = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("tr-TR"));

    private Columns() { }

    public static <T> TableColumn<T, String> of(String title, Function<T, Object> value, double width) {
        TableColumn<T, String> col = new TableColumn<>(title);
        col.setCellValueFactory(cell -> {
            Object v = value.apply(cell.getValue());
            return new ReadOnlyStringWrapper(v == null ? "" : String.valueOf(v));
        });
        col.setPrefWidth(width);
        return col;
    }

    public static String date(LocalDate d) {
        return d == null ? "" : DATE.format(d);
    }

    public static String money(BigDecimal amount) {
        return amount == null ? "" : MONEY.format(amount);
    }
}
