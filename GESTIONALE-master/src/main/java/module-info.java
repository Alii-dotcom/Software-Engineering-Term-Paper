module org.tesina.gestionale {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;
    requires com.google.gson;

    // JavaFX (FXML), Gson e JUnit usano la reflection
    opens org.tesina.gestionale to javafx.fxml, javafx.graphics, org.junit.platform.commons;
    opens org.tesina.gestionale.controller to javafx.fxml, javafx.base, org.junit.platform.commons;
    opens org.tesina.gestionale.model to javafx.base, com.google.gson, org.junit.platform.commons;
    opens org.tesina.gestionale.service to org.junit.platform.commons;
    opens org.tesina.gestionale.strategy to org.junit.platform.commons;

    exports org.tesina.gestionale;
    exports org.tesina.gestionale.controller;
    exports org.tesina.gestionale.model;
}