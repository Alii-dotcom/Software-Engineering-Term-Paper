package org.tesina.gestionale.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import org.tesina.gestionale.model.Client;
import org.tesina.gestionale.model.Order;
import org.tesina.gestionale.model.OrderStatus;
import org.tesina.gestionale.model.User;
import org.tesina.gestionale.service.ClientManager;
import org.tesina.gestionale.service.OrderService;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class SalesController {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private TableView<Client> clientTable;
    @FXML private TableColumn<Client, String> colName;
    @FXML private TableColumn<Client, String> colCode;
    @FXML private TableColumn<Client, String> colCity;
    @FXML private TableColumn<Client, String> colState;

    @FXML private Label lblOrdersTitle;
    @FXML private TableView<Order> orderTable;
    @FXML private TableColumn<Order, String> colOrderId;
    @FXML private TableColumn<Order, String> colOrderDate;
    @FXML private TableColumn<Order, String> colOrderItems;
    @FXML private TableColumn<Order, String> colOrderTotal;
    @FXML private TableColumn<Order, String> colOrderStatus;
    @FXML private TableColumn<Order, String> colOrderS;
    @FXML private TableColumn<Order, String> colOrderShip;

    @FXML private Button newClientButton;
    @FXML private Button newSaleButton;

    private User currentUser;

    @FXML
    public void initialize() {
        // ---- Clients ----
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getC_name()));
        colCode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getClientCode()));
        colCity.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCity()));
        colState.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getState()));

        // Immediate visual feedback: blacklisted clients in red
        clientTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Client client, boolean empty) {
                super.updateItem(client, empty);
                getStyleClass().remove("row-danger");
                if (!empty && client != null && !client.checkSolvency()) {
                    getStyleClass().add("row-danger");
                }
            }
        });
        clientTable.setPlaceholder(new Label("Nessun cliente. Aggiungine uno con \"Nuovo cliente\"."));
        clientTable.setItems(FXCollections.observableArrayList(ClientManager.getInstance().getAllClients()));

        // ---- Orders of the selected client ----
        colOrderId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOrderId()));
        colOrderDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCreatedAt().format(DATE_TIME)));
        colOrderItems.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getLines().stream()
                        .map(l -> l.getProductName() + " ×" + l.getQuantity())
                        .collect(Collectors.joining(", "))));
        colOrderTotal.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.ROOT, "%.2f", c.getValue().getTotalPrice())));
        colOrderStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().getLabel()));
        colOrderS.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.ROOT, "%.1f", c.getValue().getPriorityS())));
        colOrderShip.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getStatus() == OrderStatus.WAITING_STOCK || c.getValue().getShippingDate() == null
                        ? "—" : c.getValue().getShippingDate().format(DATE)));

        orderTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Order order, boolean empty) {
                super.updateItem(order, empty);
                getStyleClass().removeAll("row-danger", "row-warning");
                if (!empty && order != null) {
                    if (order.getStatus() == OrderStatus.SUSPENDED) {
                        getStyleClass().add("row-danger");
                    } else if (order.getStatus() == OrderStatus.WAITING_STOCK) {
                        getStyleClass().add("row-warning");
                    }
                }
            }
        });

        clientTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, client) -> showOrders(client));
        showOrders(null);
    }

    private void showOrders(Client client) {
        if (client == null) {
            lblOrdersTitle.setText("Ordini del cliente");
            orderTable.setItems(FXCollections.observableArrayList());
            orderTable.setPlaceholder(new Label("Seleziona un cliente per vedere i suoi ordini"));
            return;
        }
        List<Order> orders = OrderService.getInstance().getOrdersForClient(client.getClientCode());
        lblOrdersTitle.setText("Ordini di " + client.getC_name() + " (" + client.getClientCode() + ")");
        orderTable.setItems(FXCollections.observableArrayList(orders));
        orderTable.setPlaceholder(new Label("Nessun ordine per questo cliente"));
    }

    public void setUser(User user) {
        this.currentUser = user;
        boolean canSell = user != null && user.getRole().canPlaceOrders();
        for (Button b : new Button[]{newClientButton, newSaleButton}) {
            b.setVisible(canSell);
            b.setManaged(canSell);
        }
    }

    /** Selects a client row (used when coming back from the order form). */
    public void selectClient(String clientCode) {
        for (Client c : clientTable.getItems()) {
            if (c.getClientCode().equals(clientCode)) {
                clientTable.getSelectionModel().select(c);
                clientTable.scrollTo(c);
                return;
            }
        }
    }

    @FXML
    private void handleNewClient() {
        Navigator.go(clientTable, "newClient-view.fxml", (NewClientController c) -> c.setUser(currentUser));
    }

    @FXML
    private void handleNewSale() {
        Client selected = clientTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Ui.alert(Alert.AlertType.INFORMATION, "Nessun cliente selezionato",
                    "Seleziona un cliente dalla tabella per iniziare una vendita.").showAndWait();
            return;
        }
        Navigator.go(clientTable, "newSale-view.fxml", (NewSaleController c) -> {
            c.setUser(currentUser);
            c.setClient(selected);
        });
    }

    @FXML
    private void goToHome() {
        Navigator.go(clientTable, "home-view.fxml", (HomeController c) -> c.setUser(currentUser));
    }
}