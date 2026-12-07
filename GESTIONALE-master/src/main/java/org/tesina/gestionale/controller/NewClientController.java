package org.tesina.gestionale.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.tesina.gestionale.model.User;
import org.tesina.gestionale.service.ClientManager;

public class NewClientController {
    @FXML private Label txtUsername;
    @FXML private TextField txtClientName;
    @FXML private TextField txtIndirizzo;
    @FXML private TextField txtCitta;
    @FXML private TextField txtCap;
    @FXML private TextField txtRegione;
    @FXML private ComboBox<String> boxStati;
    @FXML private TextField txtCustomState; // field for "ALTRO"
    @FXML private TextField txtCodice;
    @FXML private TextField txtIban;
    @FXML private Button saveButton;
    @FXML private Label errorMessage;
    @FXML private Label errorPIVA;
    @FXML private Label errorIBAN;

    private User currentUser;

    public void setUser(User user) {
        this.currentUser = user;
        if (user != null && txtUsername != null) {
            txtUsername.setText(user.getName() + " " + user.getSurname());
        }
    }

    @FXML
    public void initialize() {
        boxStati.getItems().addAll("IT", "FR", "DE", "ES", "UK", "US", "CA", "JP", "CN", "BR", "IN", "ALTRO");

        // Hidden fields must not take space in the layout
        txtCustomState.managedProperty().bind(txtCustomState.visibleProperty());
        txtCap.managedProperty().bind(txtCap.visibleProperty());

        boxStati.setOnAction(e -> {
            String selected = boxStati.getValue();
            txtCustomState.setVisible("ALTRO".equals(selected));
            txtCap.setVisible("IT".equals(selected));
        });
    }

    // ---- Validation helpers (package-private so they can be unit tested) ----
    static boolean isValidCap(String cap) { return cap != null && cap.matches("\\d{5}"); }
    static boolean isValidPIva(String pIva) { return pIva != null && pIva.matches("\\d{11}"); }
    static boolean isValidIban(String iban) { return iban != null && iban.matches("[A-Z]{2}\\d{25}"); }

    private void showError(Label label, String message) {
        label.setText(message);
    }

    @FXML
    private void handleSaveClient() {
        clearErrors();

        String c_name = txtClientName.getText().trim();
        String address = txtIndirizzo.getText().trim();
        String city = txtCitta.getText().trim();
        String region = txtRegione.getText().trim();
        String cap = txtCap.getText().trim();
        String pIva = txtCodice.getText().trim();
        String iban = txtIban.getText().trim().toUpperCase();
        String state = boxStati.getValue();

        if (c_name.isEmpty() || address.isEmpty() || city.isEmpty() || state == null) {
            showError(errorMessage, "Nome, indirizzo, città e stato sono obbligatori");
            return;
        }
        if ("ALTRO".equals(state)) {
            state = txtCustomState.getText().trim().toUpperCase();
            if (state.isEmpty()) {
                showError(errorMessage, "Inserisci la sigla dello stato");
                return;
            }
        }
        if ("IT".equals(state) && !isValidCap(cap)) {
            showError(errorMessage, "CAP non valido (5 cifre)");
            txtCap.clear();
            return;
        }
        if (!isValidPIva(pIva)) {
            showError(errorPIVA, "P.IVA non valida: servono esattamente 11 cifre");
            txtCodice.clear();
            return;
        }
        if (!isValidIban(iban)) {
            showError(errorIBAN, "IBAN non valido: 2 lettere seguite da 25 cifre (27 caratteri)");
            txtIban.clear();
            return;
        }
        if (currentUser == null) {
            showError(errorMessage, "Nessun utente connesso");
            return;
        }

        ClientManager manager = ClientManager.getInstance();
        manager.addClient(c_name, address, city, region, state, cap, pIva, iban);
        manager.save();
        goBack();
    }

    @FXML
    private void handleCancel() {
        goBack();
    }

    private void goBack() {
        Navigator.go(txtClientName, "sales-view.fxml", (SalesController c) -> c.setUser(currentUser));
    }

    private void clearErrors() {
        errorMessage.setText("");
        errorPIVA.setText("");
        errorIBAN.setText("");
    }
}