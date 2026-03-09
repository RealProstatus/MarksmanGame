package org.example.marksmangame.view;

import javafx.scene.canvas.Canvas;

public class GameFieldCanvas extends Canvas {
    public GameFieldCanvas() {
        super(800, 600);
    }

    @Override
    public boolean isResizable() { return true; }

    @Override
    public void resize(double width, double height) {
        setWidth(width);
        setHeight(height);
    }
}
