package com.otel.ui;

import com.otel.dao.DataAccessException;
import com.otel.model.Customer;
import com.otel.model.ReservationView;
import com.otel.model.User;
import com.otel.service.Services;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.util.List;

/**
 * Personelin müşteri detayını gördüğü pencere (Kişi A):
 * iletişim bilgileri, tüm rezervasyonlar, geçmiş konaklamalar ve ödeme durumu.
 */
public final class CustomerDetailDialog {

    private CustomerDetailDialog() { }

    public static void show(User customer) {
        List<ReservationView> reservations;
        List<ReservationView> pastStays;
        try {
            reservations = Services.auth().customerReservations(customer.getId());
            pastStays = Services.auth().customerPastStays(customer.getId());
        } catch (DataAccessException e) {
            SceneNavigator.error("Müşteri bilgileri yüklenemedi.\n\n" + e.getMessage());
            return;
        }

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Müşteri Detayı");
        dialog.setHeaderText(customer.getFullName()
                + (customer instanceof Customer c ? "  (" + c.getCustomerNo() + ")" : ""));
        dialog.getDialogPane().getButtonTypes().add(new ButtonType("Kapat", javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE));
        SceneNavigator.applyTheme(dialog.getDialogPane());

        Label contact = new Label(customer.getEmail() + "   ·   " + customer.getPhone());
        contact.getStyleClass().add("muted");

        BigDecimal totalPaid = reservations.stream().map(ReservationView::paid).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalDebt = reservations.stream()
                .filter(r -> !"CANCELLED".equals(r.state().getCode()))   // iptal edilenler borç sayılmaz
                .map(ReservationView::remaining).reduce(BigDecimal.ZERO, BigDecimal::add);
        HBox summary = new HBox(12,
                stat(String.valueOf(reservations.size()), "Rezervasyon"),
                stat(String.valueOf(pastStays.size()), "Tamamlanan konaklama"),
                stat(Columns.money(totalPaid), "Toplam ödenen"),
                stat(Columns.money(totalDebt), "Kalan borç"));

        TabPane tabs = new TabPane(
                new Tab("Rezervasyonlar (" + reservations.size() + ")", reservationTable(reservations)),
                new Tab("Geçmiş Konaklamalar (" + pastStays.size() + ")", pastStayTable(pastStays)));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        VBox content = new VBox(10, contact, summary, tabs);
        content.setPadding(new Insets(10));
        content.setPrefSize(900, 460);
        dialog.getDialogPane().setContent(content);
        dialog.setResizable(true);
        dialog.showAndWait();
    }

    /** Özet kutusu: büyük değer + küçük açıklama (app.css .stat sınıfları). */
    private static VBox stat(String value, String label) {
        Label v = new Label(value);
        v.getStyleClass().add("stat-value");
        Label l = new Label(label);
        l.getStyleClass().add("stat-label");
        VBox box = new VBox(2, v, l);
        box.getStyleClass().add("stat");
        HBox.setHgrow(box, javafx.scene.layout.Priority.ALWAYS);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    private static TableView<ReservationView> reservationTable(List<ReservationView> rows) {
        TableView<ReservationView> t = new TableView<>(FXCollections.observableArrayList(rows));
        t.getColumns().add(Columns.of("No", ReservationView::id, 50));
        t.getColumns().add(Columns.of("Oda", ReservationView::roomNumber, 60));
        t.getColumns().add(Columns.of("Tip", r -> r.roomType().getDisplayName(), 80));
        t.getColumns().add(Columns.of("Giriş", r -> Columns.date(r.checkIn()), 90));
        t.getColumns().add(Columns.of("Çıkış", r -> Columns.date(r.checkOut()), 90));
        t.getColumns().add(Columns.of("Kişi", ReservationView::guestCount, 50));
        t.getColumns().add(Columns.of("Tutar", r -> Columns.money(r.totalPrice()), 100));
        t.getColumns().add(Columns.of("Durum", r -> r.state().getDisplayName(), 100));
        t.getColumns().add(Columns.of("Ödeme", ReservationView::paymentStatus, 100));
        t.getColumns().add(Columns.of("Ödenen", r -> Columns.money(r.paid()), 100));
        t.setPlaceholder(new Label("Bu müşterinin rezervasyonu yok."));
        return t;
    }

    private static TableView<ReservationView> pastStayTable(List<ReservationView> rows) {
        TableView<ReservationView> t = new TableView<>(FXCollections.observableArrayList(rows));
        t.getColumns().add(Columns.of("Giriş", r -> Columns.date(r.checkIn()), 100));
        t.getColumns().add(Columns.of("Çıkış", r -> Columns.date(r.checkOut()), 100));
        t.getColumns().add(Columns.of("Gece", ReservationView::nights, 60));
        t.getColumns().add(Columns.of("Oda", r -> r.roomNumber() + " (" + r.roomType().getDisplayName() + ")", 130));
        t.getColumns().add(Columns.of("Ücret", r -> Columns.money(r.totalPrice()), 110));
        t.getColumns().add(Columns.of("Ödeme", ReservationView::paymentStatus, 110));
        t.setPlaceholder(new Label("Tamamlanmış konaklama yok."));
        return t;
    }
}
