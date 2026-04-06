package org.example.marksmangame.model;

public class Target extends GameObject {
    private final String id;
    private final double radius;
    private final double speed;
    private final double horizontalRatio;
    private final int points;

    private int direction = 1;

    public Target(String id, double horizontalRatio, double fieldWidth, double y, double radius, double speed, int points) {
        super(fieldWidth * horizontalRatio, y);
        this.id = id;
        this.radius = radius;
        this.speed = speed;
        this.horizontalRatio = horizontalRatio;
        this.points = points;
    }

    @Override
    // Targets stay on their lane and just bounce top to bottom forever
    public void update(GameBounds bounds) {
        x = bounds.width() * horizontalRatio;
        y += speed * direction;

        double minY = radius;
        double maxY = Math.max(radius, bounds.height() - radius);

        if (y >= maxY) {
            y = maxY;
            direction = -1;
        } else if (y <= minY) {
            y = minY;
            direction = 1;
        }
    }

    @Override
    // Resize only changes the lane position and clamps Y back into the field
    public void onFieldResized(GameBounds bounds) {
        x = bounds.width() * horizontalRatio;
        double minY = radius;
        double maxY = Math.max(radius, bounds.height() - radius);
        y = Math.max(minY, Math.min(y, maxY));
    }

    public String getId() {
        return id;
    }

    public double getRadius() {
        return radius;
    }

    public int getPoints() {
        return points;
    }
}
