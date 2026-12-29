package org.tesina.gestionale.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import org.tesina.gestionale.model.User;

public class HomeController {
    @FXML private Label txtUsername;
    @FXML private Label txtLevel;
    @FXML private Button tileUsers;
    @FXML private Button tileSales;   // accanto agli altri @FXML

    private User currentUser;

    public void setUser(User user) {
        this.currentUser = user;
        txtUsername.setText(user.getName() + " " + user.getSurname());
        txtLevel.setText(user.getRole().getLabel());

        // Only roles that can place orders (Sales operator, Admin) see "Vendite"
        boolean sales = user.getRole().canPlaceOrders();
        tileSales.setVisible(sales);
        tileSales.setManaged(sales);
        boolean admin = user.getRole().canAdminister();
        tileUsers.setVisible(admin);
        tileUsers.setManaged(admin);
    }

    @FXML
    private void goToProfile() {
        Navigator.go(txtUsername, "profile-view.fxml", (ProfileController c) -> c.setUser(currentUser));
    }

    @FXML
    private void goToClients() {
        Navigator.go(txtUsername, "client-list-view.fxml", (ClientController c) -> c.setUser(currentUser));
    }

    @FXML
    private void goToSales() {
        Navigator.go(txtUsername, "sales-view.fxml", (SalesController c) -> c.setUser(currentUser));
    }

    @FXML
    private void goToWarehouse() {
        Navigator.go(txtUsername, "warehouse-view.fxml", (WarehouseController c) -> c.setUser(currentUser));
    }

    @FXML
    private void goToUsers() {
        Navigator.go(txtUsername, "users-view.fxml", (UsersController c) -> c.setUser(currentUser));
    }

    @FXML
    private void goToLogout() {
        Navigator.go(txtUsername, "login-view.fxml");
    }
}