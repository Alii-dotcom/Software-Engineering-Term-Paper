package org.tesina.gestionale.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import org.tesina.gestionale.model.Product;
import org.tesina.gestionale.model.User;
import org.tesina.gestionale.model.Warehouse;
import org.tesina.gestionale.service.ProductValidator;
import org.tesina.gestionale.model.Order;
import org.tesina.gestionale.service.OrderService;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class WarehouseController {
    @FXML private TableView<Product> productTable;
    @FXML private TableColumn<Product, String> colCode;
    @FXML private TableColumn<Product, String> colName;
    @FXML private TableColumn<Product, String> colPrice;
    @FXML private TableColumn<Product, String> colWeight;
    @FXML private TableColumn<Product, String> colND;
    @FXML private TableColumn<Product, String> colD;
    @FXML private TableColumn<Product, String> colStatus;
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    private User currentUser;
    private Warehouse warehouse;

    @FXML
    public void initialize() {
        warehouse = Warehouse.getInstance();

        colCode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCod_p()));
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        colPrice.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.ROOT, "%.2f", c.getValue().getPrice())));
        colWeight.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.ROOT, "%.2f", c.getValue().getWeight())));
        colND.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getQuantityND())));
        colD.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getQuantityD())));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().status().name()));
        productTable.setPlaceholder(new Label("Nessun prodotto in magazzino"));

        refresh(null);
    }

    public void setUser(User user) {
        this.currentUser = user;
        boolean canEdit = canEdit();
        for (Button b : new Button[]{addButton, editButton, deleteButton}) {
            b.setVisible(canEdit);
            b.setManaged(canEdit);
        }
    }

    private boolean canEdit() {
        return currentUser != null && currentUser.getRole().canEditWarehouse();
    }

    // Sequence diagram: checkPermissions()
    private boolean checkPermissions() {
        if (!canEdit()) {
            Ui.alert(Alert.AlertType.ERROR, "Accesso negato",
                    "Solo l'addetto di magazzino può modificare i prodotti.").showAndWait();
            return false;
        }
        return true;
    }

    /** Reload the table, then select the given product (if any). */
    private void refresh(Product toSelect) {
        List<Product> sorted = warehouse.getAllProducts().stream()
                .sorted(Comparator.comparing((Product p) -> p.getCod_p().length())
                        .thenComparing(Product::getCod_p))
                .toList();
        productTable.setItems(FXCollections.observableArrayList(sorted));
        if (toSelect != null) {
            productTable.getSelectionModel().select(toSelect);
        }
    }

    private Product selectedOrWarn() {
        Product p = productTable.getSelectionModel().getSelectedItem();
        if (p == null) {
            Ui.alert(Alert.AlertType.INFORMATION, "Nessun prodotto selezionato",
                    "Seleziona prima una riga della tabella.").showAndWait();
        }
        return p;
    }

    @FXML
    private void handleAddProduct() {
        if (!checkPermissions()) return;

        Product p = new Product(warehouse.nextProductCode(), "", "", 0, 0, 0, 0);
        if (showProductDialog(p, "Nuovo prodotto")) {
            warehouse.addProduct(p);
            notifyFulfilled(OrderService.getInstance().processQueue());
            refresh(p);
        }
    }

    @FXML
    private void handleEditProduct() {
        if (!checkPermissions()) return;
        Product p = selectedOrWarn();
        if (p == null) return;

        if (showProductDialog(p, "Modifica prodotto")) {
            warehouse.save();
            notifyFulfilled(OrderService.getInstance().processQueue());
            refresh(p);
        }
    }

    @FXML
    private void handleDeleteProduct() {
        if (!checkPermissions()) return;
        Product p = selectedOrWarn();
        if (p == null) return;

        if (OrderService.getInstance().hasWaitingOrdersFor(p.getCod_p())) {
            Ui.alert(Alert.AlertType.WARNING, "Impossibile eliminare",
                    "Ci sono ordini in coda per questo prodotto.").showAndWait();
            return;
        }

        Alert confirm = Ui.alert(Alert.AlertType.CONFIRMATION, "Conferma eliminazione",
                "Eliminare \"" + p.getName() + "\" (codice " + p.getCod_p() + ")?",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().filter(b -> b == ButtonType.YES).ifPresent(b -> {
            warehouse.removeProduct(p.getCod_p());
            refresh(null);
        });
    }

    private void notifyFulfilled(List<Order> fulfilled) {
        if (fulfilled.isEmpty()) return;
        String text = fulfilled.size() == 1
                ? "1 ordine in coda è stato evaso con il nuovo stock."
                : fulfilled.size() + " ordini in coda sono stati evasi con il nuovo stock.";
        Ui.alert(Alert.AlertType.INFORMATION, "Ordini in coda evasi", text).showAndWait();
    }

    /**
     * Add/edit form. The product is modified only if every field is valid and OK was pressed.
     * Returns true if the product was changed.
     */
    private boolean showProductDialog(Product p, String title) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText("Codice prodotto: " + p.getCod_p());
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Ui.style(dialog.getDialogPane());

        TextField name = new TextField(p.getName());
        TextField description = new TextField(p.getDescription());
        TextField price = new TextField(String.valueOf(p.getPrice()));
        TextField weight = new TextField(String.valueOf(p.getWeight()));
        TextField qtyND = new TextField(String.valueOf(p.getQuantityND()));
        TextField qtyD = new TextField(String.valueOf(p.getQuantityD()));
        CheckBox discontinued = new CheckBox("Fuori produzione (Discontinued)");
        discontinued.setSelected(p.isDiscontinued());
        Label error = new Label();
        error.getStyleClass().add("error");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.addRow(0, new Label("Nome"), name);
        form.addRow(1, new Label("Descrizione"), description);
        form.addRow(2, new Label("Prezzo"), price);
        form.addRow(3, new Label("Peso (kg)"), weight);
        form.addRow(4, new Label("Q.tà ND"), qtyND);
        form.addRow(5, new Label("Q.tà D"), qtyD);
        form.add(discontinued, 1, 6);
        form.add(error, 0, 7, 2, 1);
        dialog.getDialogPane().setContent(form);

        // Validate before the dialog closes; if invalid keep it open and show the error
        dialog.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(ActionEvent.ACTION, ev -> {
            try {
                String n = ProductValidator.requireText(name.getText(), "Il nome");
                double pr = ProductValidator.parseNonNegativeDouble(price.getText(), "Il prezzo");
                double w = ProductValidator.parseNonNegativeDouble(weight.getText(), "Il peso");
                int nd = ProductValidator.parseNonNegativeInt(qtyND.getText(), "La quantità ND");
                int d = ProductValidator.parseNonNegativeInt(qtyD.getText(), "La quantità D");

                p.setName(n);
                p.setDescription(description.getText().trim());
                p.setPrice(pr);
                p.setWeight(w);
                p.setQuantityND(nd);
                p.setQuantityD(d);
                p.setDiscontinued(discontinued.isSelected());
            } catch (IllegalArgumentException ex) {
                error.setText(ex.getMessage());
                ev.consume();
            }
        });

        return dialog.showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }

    @FXML
    private void goToHome(ActionEvent event) {
        Navigator.go(productTable, "home-view.fxml", (HomeController c) -> c.setUser(currentUser));
    }
}