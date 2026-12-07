package org.tesina.gestionale.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.tesina.gestionale.model.Client;
import org.tesina.gestionale.model.User;
import org.tesina.gestionale.service.ClientManager;

public class ClientController {
    @FXML private TextField searchField;
    @FXML private TableView<Client> clientTable;
    @FXML private TableColumn<Client, String> colName;
    @FXML private TableColumn<Client, String> colCode;
    @FXML private TableColumn<Client, String> colCity;
    @FXML private TableColumn<Client, String> colState;
    @FXML private TableColumn<Client, String> colPIva;
    @FXML private TableColumn<Client, String> colStatus;

    private User currentUser;

    @FXML
    public void initialize() {
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getC_name()));
        colCode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getClientCode()));
        colCity.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCity()));
        colState.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getState()));
        colPIva.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPIva()));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().checkSolvency() ? "Solvente" : "In blacklist"));

        // Paper: blacklisted client -> red row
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

        FilteredList<Client> filtered =
                new FilteredList<>(FXCollections.observableArrayList(ClientManager.getInstance().getAllClients()), c -> true);
        searchField.textProperty().addListener((obs, old, text) -> filtered.setPredicate(c -> matches(c, text)));

        SortedList<Client> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(clientTable.comparatorProperty());
        clientTable.setItems(sorted);
        clientTable.setPlaceholder(new Label("Nessun cliente trovato"));
    }

    private boolean matches(Client c, String text) {
        if (text == null || text.isBlank()) return true;
        String f = text.trim().toLowerCase();
        return safe(c.getC_name()).contains(f) || safe(c.getClientCode()).contains(f)
                || safe(c.getCity()).contains(f) || safe(c.getState()).contains(f);
    }

    private String safe(String s) {
        return s == null ? "" : s.toLowerCase();
    }

    public void setUser(User user) {
        this.currentUser = user;
    }

    @FXML
    private void goToHome() {
        Navigator.go(clientTable, "home-view.fxml", (HomeController c) -> c.setUser(currentUser));
    }
}