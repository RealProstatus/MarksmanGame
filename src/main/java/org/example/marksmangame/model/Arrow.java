package org.example.marksmangame.model;

public class Arrow extends GameObject {
    private final double speed;
    private final double fieldWidth;
    private boolean active = true;
    private final double width = 25; // Длина стрелы

    public Arrow(double startX, double startY, double speed, double fieldWidth) {
        super(startX, startY);
        this.speed = speed;
        this.fieldWidth = fieldWidth;
    }

    @Override
    public void update() {
        if (!active) return;
        x += speed;
        if (x > fieldWidth) {
            active = false;
        }
    }

    public boolean isActive() {
        return active;
    }
    public void setActive(boolean active) {
        this.active = active;
    }
    public double getWidth() {
        return width;
    }
}