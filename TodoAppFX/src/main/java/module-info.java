module bony.todoappfx {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;

    // Modules for JSON processing
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;

    // Open your package to the necessary modules for FXML and Jackson
    opens bony.todoappfx to javafx.fxml, com.fasterxml.jackson.databind;
    exports bony.todoappfx;
}