module orthopedic {
    requires javafx.controls;
    requires javafx.fxml;

    opens orthopedic to javafx.fxml;
    exports orthopedic;
}
