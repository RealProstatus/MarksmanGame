package org.example.marksmangame.net.protocol;

public class TargetState {
    private String id;
    private double x;
    private double y;
    private double radius;
    private int points;

    public TargetState() {
    }

    public TargetState(String id, double x, double y, double radius, int points) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.points = points;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getRadius() {
        return radius;
    }

    public void setRadius(double radius) {
        this.radius = radius;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public void setY(double y) {
        this.y = y;
    }

    public void setX(double x) {
        this.x = x;
    }
}
