package org.example.marksmangame.model;

public class Arrow extends GameObject {
    private final double speed;
    private volatile boolean active = true;
    private final double width = 25;

    public Arrow(double startX, double startY, double speed) {
        super(startX, startY);
        this.speed = speed;
    }

    @Override
    public void update(GameBounds bounds) {
        if (!active) {
            return;
        }

        x += speed;
        if (x > bounds.width()) {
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
