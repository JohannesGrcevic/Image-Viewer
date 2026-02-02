module org.example {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires javafx.swing;

    opens main to javafx.fxml;
    exports main;
    exports utils;
    opens utils to javafx.fxml;
}
