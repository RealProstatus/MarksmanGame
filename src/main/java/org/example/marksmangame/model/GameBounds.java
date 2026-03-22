package org.example.marksmangame.model;

public record GameBounds(double width, double height) {
    public static final double DEFAULT_WIDTH = 800.0;
    public static final double DEFAULT_HEIGHT = 600.0;

    public static GameBounds of(double width, double height) {
        double safeWidth = width > 0 ? width : DEFAULT_WIDTH;
        double safeHeight = height > 0 ? height : DEFAULT_HEIGHT;
        return new GameBounds(safeWidth, safeHeight);
    }
}
