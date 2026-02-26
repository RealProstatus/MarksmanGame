package org.example.marksmangame.model;

public class Target extends GameObject {
    private final double radius;
    private final double speed;
    private final double fieldHeight;
    private final int points; // Новое поле

    private int direction = 1;

    public Target(double x, double y, double radius, double speed, double fieldHeight, int points) {
        super(x, y);
        this.radius = radius;
        this.speed = speed;
        this.fieldHeight = fieldHeight;
        this.points = points;
    }

    @Override
    public void update() {
        y += speed * direction;

        if (y + radius >= fieldHeight) {
            y = fieldHeight - radius;
            direction = -1;
        } else if (y - radius <= 0) {
            y = radius;
            direction = 1;
        }
    }

    public double getRadius() {
        return radius;
    }
    public int getPoints() {
        return points;
    }
}
