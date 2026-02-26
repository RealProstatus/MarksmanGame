package org.example.marksmangame.view;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

public class ShootingZone extends Pane {
    public static final double WIDTH = 60;

    public ShootingZone(double height) {
        setPrefWidth(WIDTH);
        setMinWidth(WIDTH);
        setPrefHeight(height);
        setStyle("-fx-background-color: #fafafa; -fx-border-color: #ccc; -fx-border-width: 0 1 0 0;");

        Line guide = new Line(WIDTH, 0, WIDTH, height);
        guide.setStroke(Color.valueOf("#cccccc"));
        guide.getStrokeDashArray().addAll(5.0, 5.0);
        getChildren().add(guide);
    }
}
