package org.example.marksmangame.view;

import javafx.fxml.FXML;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;

import java.util.function.Consumer;

public class ShootingZoneController {
    @FXML
    private Pane rootPane;

    private Consumer<Double> onShotCallback;

    public void setOnShotCallback(Consumer<Double> callback) {
        this.onShotCallback = callback;
    }

    @FXML
    // This view stays dumb on purpose: it only reports the click Y back to the controller
    void onMouseClicked(MouseEvent event) {
        if (onShotCallback != null) {
            onShotCallback.accept(event.getY());
        }
    }

    public Pane getRootPane() {
        return rootPane;
    }
}
