module org.example.marksmangame {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires com.fasterxml.jackson.annotation;
    requires com.almasb.fxgl.all;
    requires com.google.gson;

    opens org.example.marksmangame.controller to javafx.fxml;
    opens org.example.marksmangame.view to javafx.fxml;
    opens org.example.marksmangame.net.protocol to com.google.gson;

    exports org.example.marksmangame;
}
