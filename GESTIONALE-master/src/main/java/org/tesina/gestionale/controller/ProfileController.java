package org.tesina.gestionale.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import org.tesina.gestionale.model.User;

public class ProfileController {
    @FXML private Label txtInitials;
    @FXML private Label txtUsername;
    @FXML private Label txtEmail;
    @FXML private Label txtLevel;
    @FXML private Label txtName;
    @FXML private Label txtSurname;
    @FXML private Button HomeButton;

    private User currentUser;

    public void setUser(User user) {
        this.currentUser = user;
        txtName.setText(user.getName());
        txtSurname.setText(user.getSurname());
        txtUsername.setText(user.getUsername());
        txtEmail.setText(user.getEmail());
        txtLevel.setText(user.getRole().getLabel());
        txtInitials.setText(initial(user.getName()) + initial(user.getSurname()));
    }

    private String initial(String s) {
        return (s == null || s.isBlank()) ? "" : s.substring(0, 1).toUpperCase();
    }

    @FXML
    private void goToHome() {
        Navigator.go(HomeButton, "home-view.fxml", (HomeController c) -> c.setUser(currentUser));
    }
}