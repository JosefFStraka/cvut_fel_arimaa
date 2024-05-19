module dev.m4gicpi3.arimma {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.logging;


    opens dev.m4gicpi3.arimma to javafx.fxml;
    exports dev.m4gicpi3.arimma;
    exports dev.m4gicpi3.arimma.Controllers;
    opens dev.m4gicpi3.arimma.Controllers to javafx.fxml;
}