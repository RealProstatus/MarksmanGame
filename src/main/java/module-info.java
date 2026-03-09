module org.example.marksmangame {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires com.fasterxml.jackson.annotation;
    requires com.almasb.fxgl.all;

    opens org.example.marksmangame.controller to javafx.fxml;
    opens org.example.marksmangame.view to javafx.fxml;

    exports org.example.marksmangame;
}