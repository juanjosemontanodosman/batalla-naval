module com.fpoe.batallanaval {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.fpoe.batallanaval to javafx.fxml;
    exports com.fpoe.batallanaval;
}