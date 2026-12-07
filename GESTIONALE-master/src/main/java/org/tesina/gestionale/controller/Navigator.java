package org.tesina.gestionale.controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;

import java.io.IOException;
import java.util.function.Consumer;

public final class Navigator {
    private Navigator() {}

    /** Loads fxml, lets the caller initialise the new controller, then shows it in the current window. */
    public static <T> void go(Node from, String fxml, Consumer<T> init) {
        try {
            FXMLLoader loader = new FXMLLoader(Navigator.class.getResource("/org/tesina/gestionale/" + fxml));
            Parent root = loader.load();
            if (init != null) {
                T controller = loader.getController();
                init.accept(controller);
            }
            from.getScene().setRoot(root);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void go(Node from, String fxml) {
        Navigator.<Object>go(from, fxml, null);
    }
}