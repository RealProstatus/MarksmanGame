package org.example.marksmangame.model;

public abstract class GameObject {
    protected volatile double x;
    protected volatile double y;

    public GameObject(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public abstract void update(GameBounds bounds);

    public void onFieldResized(GameBounds bounds) { }
}
