package com.otel.ui;

import com.otel.dao.DataAccessException;
import com.otel.model.Customer;
import com.otel.model.User;
import com.otel.service.Services;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;

/**
 * Personelin müşteri yönetimi sekmesi (Kişi A). Müşteriler için CRUD:
 * Create: Yeni Müşteri · Read: liste, arama, detay · Update: Düzenle · Delete: Sil
 */
public class StaffCustomersController {

    @FXML private TextField searchField;
    @FXML private TableView<User> table;
    @FXML private Label countLabel;
    @FXML private Button detailButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    @FXML
    private void initialize() {
        table.getColumns().add(Columns.of("Müşteri No", u -> u instanceof Customer c ? c.getCustomerNo() : "", 100));
        table.getColumns().add(Columns.of("Ad", User::getFirstName, 140));
        table.getColumns().add(Columns.of("Soyad", User::getLastName, 140));
        table.getColumns().add(Columns.of("E-posta", User::getEmail, 220));
        table.getColumns().add(Columns.of("Telefon", User::getPhone, 130));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // Seçim yokken Detay / Düzenle / Sil pasif
        var noSelection = table.getSelectionModel().selectedItemProperty().isNull();
        detailButton.disableProperty().bind(noSelection);
        editButton.disableProperty().bind(noSelection);
        deleteButton.disableProperty().bind(noSelection);

        // Satıra çift tıklayınca detay açılır
        table.setRowFactory(tv -> {
            TableRow<User> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    CustomerDetailDialog.show(row.getItem());
                }
            });
            return row;
        });

        load("");
    }

    @FXML
    private void onSearch() {
        load(searchField.getText());
    }

    @FXML
    private void onShowAll() {
        searchField.clear();
        load("");
    }

    @FXML
    private void onNew() {
        CustomerFormDialog.showNew().ifPresent(c -> {
            reload();
            SceneNavigator.info("Müşteri kaydı oluşturuldu.\nMüşteri numarası: " + c.getCustomerNo());
        });
    }

    @FXML
    private void onEdit() {
        User selected = table.getSelectionModel().getSelectedItem();
        CustomerFormDialog.showEdit(selected);
        reload();   // iptal edilse bile tabloyu veritabanındaki son haliyle yenile
    }

    @FXML
    private void onDetail() {
        CustomerDetailDialog.show(table.getSelectionModel().getSelectedItem());
    }

    @FXML
    private void onDelete() {
        User selected = table.getSelectionModel().getSelectedItem();
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                selected.getFullName() + " adlı müşteri silinsin mi?", ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Müşteri Sil");
        confirm.setHeaderText(null);
        if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }
        try {
            Services.auth().deleteCustomer(selected.getId());
            reload();
        } catch (IllegalArgumentException e) {
            SceneNavigator.error(e.getMessage());     // ör. rezervasyonu olan müşteri silinemez
        } catch (DataAccessException e) {
            SceneNavigator.error("Silme sırasında veritabanı hatası oluştu.\n\n" + e.getMessage());
        }
    }

    private void reload() {
        load(searchField.getText());
    }

    private void load(String keyword) {
        try {
            List<User> customers = Services.auth().searchCustomers(keyword);
            table.setItems(FXCollections.observableArrayList(customers));
            countLabel.setText(customers.size() + " müşteri listeleniyor");
        } catch (DataAccessException e) {
            SceneNavigator.error("Müşteriler yüklenemedi.\n\n" + e.getMessage());
        }
    }
}
