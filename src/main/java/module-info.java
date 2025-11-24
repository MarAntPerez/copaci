module org.openjfx.proyectofinal_copaci_cap_pp {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires java.sql;

    // Librerías externas
    requires jbcrypt;
    requires kernel;
    requires layout;
    requires io;

    // Paquete donde está tu MainApp
    exports view.javafx;
    opens view.javafx to javafx.fxml;

    // Controllers JavaFX
    exports view.javafx.controllers;
    opens view.javafx.controllers to javafx.fxml;

    // Modelos
    exports model;
}