package org.example.marksmangame.view;

import javafx.scene.canvas.Canvas;

public class GameFieldCanvas extends Canvas {
    private static final double DEFAULT_WIDTH = 800.0;
    private static final double DEFAULT_HEIGHT = 600.0;

    public GameFieldCanvas() {
        super(DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    @Override
    public boolean isResizable() {
        return true;
    }

    @Override
    public double prefWidth(double height) {
        return getWidth() > 0 ? getWidth() : DEFAULT_WIDTH;
    }

    @Override
    public double prefHeight(double width) {
        return getHeight() > 0 ? getHeight() : DEFAULT_HEIGHT;
    }

    @Override
    public double maxWidth(double height) {
        return Double.MAX_VALUE;
    }

    @Override
    public double maxHeight(double width) {
        return Double.MAX_VALUE;
    }

    @Override
    public void resize(double width, double height) {
        setWidth(width);
        setHeight(height);
    }
}
