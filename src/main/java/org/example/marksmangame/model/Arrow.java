package org.example.marksmangame.model;

public class Arrow extends GameObject {
    private final String id;
    private final String ownerId;
    private final double speed;
    private volatile boolean active = true;
    private final double width = 25.0;

    public Arrow(String id, String ownerId, double startX, double startY, double speed) {
        super(startX, startY);
        this.id = id;
        this.ownerId = ownerId;
        this.speed = speed;
    }

    @Override
    // Arrows are simple: fly right until they hit something or leave the field
    public void update(GameBounds bounds) {
        if (!active) {
            return;
        }

        x += speed;
        if (x > bounds.width()) {
            active = false;
        }
    }

    public String getId() {
        return id;
    }

    public String getOwnerId() {
        return ownerId;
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
