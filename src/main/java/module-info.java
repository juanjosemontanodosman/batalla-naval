module com.fpoe.batallanaval {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.fpoe.batallanaval to javafx.fxml;
    exports com.fpoe.batallanaval;

    opens com.fpoe.batallanaval.view to javafx.fxml;
    exports com.fpoe.batallanaval.view;
    opens com.fpoe.batallanaval.controller to javafx.fxml;
}