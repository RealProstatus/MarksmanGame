package org.example.marksmangame.net.protocol;

public class ArrowState {
    private String id;
    private String ownerId;
    private double x;
    private double y;
    private double width;
    private boolean active;

    public ArrowState() {
    }

    public ArrowState(String id, String ownerId, double x, double y, double width, boolean active) {
        this.id = id;
        this.ownerId = ownerId;
        this.x = x;
        this.y = y;
        this.width = width;
        this.active = active;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getWidth() {
        return width;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
