package org.tesina.gestionale.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;

/** Small helpers so dialogs share the app style. */
public final class Ui {
    private Ui() {}

    public static void style(DialogPane pane) {
        pane.getStylesheets().add(Ui.class.getResource("/org/tesina/gestionale/app.css").toExternalForm());
    }

    public static Alert alert(Alert.AlertType type, String header, String message, ButtonType... buttons) {
        Alert alert = new Alert(type, message, buttons);
        alert.setHeaderText(header);
        style(alert.getDialogPane());
        return alert;
    }
}