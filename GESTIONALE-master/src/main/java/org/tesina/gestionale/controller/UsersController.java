package org.tesina.gestionale.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import org.tesina.gestionale.model.Role;
import org.tesina.gestionale.model.User;
import org.tesina.gestionale.service.UserService;

public class UsersController {
    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, String> colName;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colRole;
    @FXML private TableColumn<User, String> colEmail;

    private User currentUser;
    private final UserService service = UserService.getInstance();

    @FXML
    public void initialize() {
        colName.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getName() + " " + c.getValue().getSurname()));
        colUsername.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));
        colRole.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole().getLabel()));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        renderUsers();
    }

    public void setUser(User user) {
        this.currentUser = user;
    }

    private void renderUsers() {
        usersTable.setItems(FXCollections.observableArrayList(service.getAllUsers()));
    }

    @FXML
    private void handleNewUser() {
        if (currentUser == null || !currentUser.getRole().canAdminister()) {
            new Alert(Alert.AlertType.ERROR, "Accesso negato: solo l'Amministratore può creare utenti.").showAndWait();
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Nuovo utente");
        dialog.setHeaderText("Username e password vengono generati automaticamente");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        applyStyle(dialog.getDialogPane());

        TextField name = new TextField();
        TextField surname = new TextField();
        TextField email = new TextField();
        ComboBox<Role> role = new ComboBox<>(FXCollections.observableArrayList(Role.values()));
        role.getSelectionModel().selectFirst();
        TextField usernamePreview = new TextField();
        usernamePreview.setEditable(false);
        usernamePreview.setFocusTraversable(false);
        Label error = new Label();
        error.getStyleClass().add("error");

        Runnable updatePreview = () -> {
            try {
                usernamePreview.setText(service.suggestUsername(name.getText(), surname.getText()));
            } catch (IllegalArgumentException e) {
                usernamePreview.setText("");
            }
        };
        name.textProperty().addListener((o, a, b) -> updatePreview.run());
        surname.textProperty().addListener((o, a, b) -> updatePreview.run());

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.addRow(0, new Label("Nome"), name);
        form.addRow(1, new Label("Cognome"), surname);
        form.addRow(2, new Label("Email"), email);
        form.addRow(3, new Label("Ruolo"), role);
        form.addRow(4, new Label("Username"), usernamePreview);
        form.add(error, 0, 5, 2, 1);
        dialog.getDialogPane().setContent(form);

        String[] created = new String[2]; // username, temporary password
        dialog.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(ActionEvent.ACTION, ev -> {
            try {
                String password = UserService.randomPassword();
                User user = service.createUser(name.getText(), surname.getText(), email.getText(),
                        role.getValue(), null, password);
                created[0] = user.getUsername();
                created[1] = password;
            } catch (IllegalArgumentException ex) {
                error.setText(ex.getMessage());
                ev.consume(); // keep the dialog open
            }
        });

        if (dialog.showAndWait().filter(b -> b == ButtonType.OK).isPresent() && created[0] != null) {
            renderUsers();
            showCredentials(created[0], created[1]);
        }
    }

    private void showCredentials(String username, String password) {
        TextField u = new TextField(username);
        u.setEditable(false);
        TextField p = new TextField(password);
        p.setEditable(false);
        VBox box = new VBox(8,
                new Label("Consegna queste credenziali all'utente."),
                new Label("La password è mostrata una sola volta e non è recuperabile."),
                new Label("Username"), u,
                new Label("Password temporanea"), p);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Utente creato");
        alert.setHeaderText("Utente creato con successo");
        alert.getDialogPane().setContent(box);
        applyStyle(alert.getDialogPane());
        alert.showAndWait();
    }

    private void applyStyle(DialogPane pane) {
        pane.getStylesheets().add(getClass().getResource("/org/tesina/gestionale/app.css").toExternalForm());
    }

    @FXML
    private void goToHome() {
        Navigator.go(usersTable, "home-view.fxml", (HomeController c) -> c.setUser(currentUser));
    }
}