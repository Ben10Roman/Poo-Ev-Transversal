module cl.duoc.rentadeequipos {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;

    requires java.sql;
    requires mysql.connector.j;

    opens cl.duoc.rentadeequipos to javafx.fxml;
    opens cl.duoc.rentadeequipos.controller to javafx.fxml;
    opens cl.duoc.rentadeequipos.model to javafx.base;
    exports cl.duoc.rentadeequipos;
}