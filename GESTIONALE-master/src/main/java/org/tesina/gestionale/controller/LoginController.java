package org.tesina.gestionale.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.tesina.gestionale.model.User;
import org.tesina.gestionale.service.UserService;

import java.util.Optional;

public class LoginController {
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label messageLabel;

    @FXML
    public void onLogin() {
        Optional<User> user = UserService.getInstance()
                .authenticate(txtUsername.getText(), txtPassword.getText());

        if (user.isEmpty()) {
            messageLabel.setText("Username o password errati");
            txtPassword.clear();
            return;
        }
        Navigator.go(txtUsername, "home-view.fxml", (HomeController c) -> c.setUser(user.get()));
    }
}