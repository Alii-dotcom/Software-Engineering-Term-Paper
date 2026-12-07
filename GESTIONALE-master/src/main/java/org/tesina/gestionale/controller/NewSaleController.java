package org.tesina.gestionale.controller;

import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import org.tesina.gestionale.model.Client;
import org.tesina.gestionale.model.Order;
import org.tesina.gestionale.model.OrderLine;
import org.tesina.gestionale.model.PMethod;
import org.tesina.gestionale.model.Product;
import org.tesina.gestionale.model.ShippingZone;
import org.tesina.gestionale.model.User;
import org.tesina.gestionale.model.Warehouse;
import org.tesina.gestionale.service.OrderService;
import org.tesina.gestionale.service.ProductValidator;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;

public class NewSaleController {
    @FXML private Label txtClient;
    @FXML private Label warningLabel;
    @FXML private ComboBox<PMethod> boxPayment;
    @FXML private DatePicker shippingDate;
    @FXML private TextField txtNotes;
    @FXML private CheckBox chkUrgent;
    @FXML private Label lblNotice;
    @FXML private Label lblTotal;
    @FXML private Label lblWeight;
    @FXML private Label lblZone;
    @FXML private Label errorMessage;
    @FXML private Button confirmButton;

    @FXML private ComboBox<Product> boxProducts;
    @FXML private TextField txtQty;
    @FXML private Label lblStock;
    @FXML private TableView<OrderLine> linesTable;
    @FXML private TableColumn<OrderLine, String> colProduct;
    @FXML private TableColumn<OrderLine, String> colQty;
    @FXML private TableColumn<OrderLine, String> colPrice;
    @FXML private TableColumn<OrderLine, String> colSubtotal;

    private final ObservableList<OrderLine> lines = FXCollections.observableArrayList();
    private User currentUser;
    private Client client;

    @FXML
    public void initialize() {
        Warehouse warehouse = Warehouse.getInstance();

        // Payment and shipping date (standard shipping time: 3 days, editable)
        boxPayment.setItems(FXCollections.observableArrayList(PMethod.values()));
        boxPayment.getSelectionModel().select(PMethod.OTHER);
        shippingDate.setEditable(false);
        shippingDate.setValue(LocalDate.now().plusDays(3));
        shippingDate.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });

        // Products (discontinued products cannot be ordered)
        boxProducts.setItems(FXCollections.observableArrayList(
                warehouse.getAllProducts().stream()
                        .filter(p -> !p.isDiscontinued())
                        .sorted(Comparator.comparing((Product p) -> p.getCod_p().length())
                                .thenComparing(Product::getCod_p))
                        .toList()));
        boxProducts.setConverter(new StringConverter<>() {
            @Override
            public String toString(Product p) {
                return p == null ? "" : p.getName() + "  ·  " + p.getCod_p() + "  ·  disp. " + p.getQuantityD();
            }

            @Override
            public Product fromString(String s) {
                return null;
            }
        });
        boxProducts.valueProperty().addListener((obs, old, p) -> lblStock.setText(stockInfo(p)));

        // Lines table
        colProduct.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProductName()));
        colQty.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getQuantity())));
        colPrice.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.ROOT, "%.2f", c.getValue().getUnitPrice())));
        colSubtotal.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.ROOT, "%.2f", c.getValue().getSubtotal())));
        linesTable.setItems(lines);
        linesTable.setPlaceholder(new Label("Aggiungi almeno un prodotto"));
        lines.addListener((javafx.collections.ListChangeListener<OrderLine>) c -> updateTotals());

        confirmButton.disableProperty().bind(Bindings.isEmpty(lines));
        warningLabel.managedProperty().bind(warningLabel.visibleProperty());
        updateTotals();
    }

    public void setUser(User user) {
        this.currentUser = user;
    }

    public void setClient(Client client) {
        this.client = client;
        txtClient.setText(client.getC_name() + "  ·  " + client.getClientCode());
        lblZone.setText("Zona di spedizione: " + ShippingZone.fromCountry(client.getState()));
        boxPayment.getSelectionModel().select(
                client.getPaymentPreference() == null ? PMethod.OTHER : client.getPaymentPreference());

        // Non-functional requirement: immediate red alert for blacklisted clients during order entry
        boolean insolvent = !client.checkSolvency();
        warningLabel.setVisible(insolvent);
        if (insolvent) {
            warningLabel.setText("Cliente non solvibile (blacklist o FIDO superato). "
                    + "L'ordine verrà sospeso con priorità S = 0.");
        }
    }

    private String stockInfo(Product p) {
        if (p == null) return "";
        return p.getQuantityD() > 0
                ? "Disponibili: " + p.getQuantityD() + " pezzi"
                : "Non disponibile: l'ordine andrà in coda";
    }

    @FXML
    private void handleAddLine() {
        errorMessage.setText("");
        Product p = boxProducts.getValue();
        if (p == null) {
            errorMessage.setText("Seleziona un prodotto");
            return;
        }
        int qty;
        try {
            qty = ProductValidator.parsePositiveInt(txtQty.getText(), "La quantità");
        } catch (IllegalArgumentException ex) {
            errorMessage.setText(ex.getMessage());
            return;
        }

        // Same product twice: merge the quantities
        for (int i = 0; i < lines.size(); i++) {
            OrderLine existing = lines.get(i);
            if (existing.getProductCode().equals(p.getCod_p())) {
                lines.set(i, new OrderLine(p.getCod_p(), p.getName(), p.getPrice(), p.getWeight(),
                        existing.getQuantity() + qty));
                txtQty.clear();
                return;
            }
        }
        lines.add(new OrderLine(p.getCod_p(), p.getName(), p.getPrice(), p.getWeight(), qty));
        txtQty.clear();
    }

    @FXML
    private void handleRemoveLine() {
        OrderLine selected = linesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            lines.remove(selected);
        }
    }

    private void updateTotals() {
        double total = 0;
        double weight = 0;
        boolean shortage = false;
        Warehouse warehouse = Warehouse.getInstance();

        for (OrderLine line : lines) {
            total += line.getSubtotal();
            weight += line.getTotalWeight();
            Product p = warehouse.getProduct(line.getProductCode());
            if (p == null || p.getQuantityD() < line.getQuantity()) {
                shortage = true;
            }
        }
        lblTotal.setText(String.format(Locale.ROOT, "Totale: € %.2f", total));
        lblWeight.setText(String.format(Locale.ROOT, "Peso totale: %.2f kg", weight));
        lblNotice.setText(shortage
                ? "Giacenza insufficiente: l'ordine andrà in coda secondo la priorità S."
                : "");
    }

    @FXML
    private void handleConfirm() {
        errorMessage.setText("");
        try {
            Order order = OrderService.getInstance().placeOrder(client, currentUser, new ArrayList<>(lines),
                    chkUrgent.isSelected(), boxPayment.getValue(), shippingDate.getValue(), txtNotes.getText());
            Ui.alert(Alert.AlertType.INFORMATION, "Ordine " + order.getOrderId(), describe(order)).showAndWait();
            goBack();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            errorMessage.setText(ex.getMessage());
        }
    }

    private String describe(Order order) {
        String s = String.format(Locale.ROOT, "%.1f", order.getPriorityS());
        return switch (order.getStatus()) {
            case CONFIRMED -> "Ordine confermato. Spedizione prevista il "
                    + order.getShippingDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    + String.format(Locale.ROOT, ". Totale € %.2f.", order.getTotalPrice());
            case SUSPENDED -> "Ordine sospeso: il cliente non è solvibile (priorità S = " + s
                    + "). La merce è stata riservata.";
            case WAITING_STOCK -> "Merce non disponibile: l'ordine è in coda con priorità S = " + s
                    + ". Verrà evaso quando il magazzino sarà rifornito.";
        };
    }

    @FXML
    private void handleCancel() {
        goBack();
    }

    private void goBack() {
        Navigator.go(linesTable, "sales-view.fxml", (SalesController c) -> {
            c.setUser(currentUser);
            if (client != null) {
                c.selectClient(client.getClientCode());
            }
        });
    }
}