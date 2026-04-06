package org.example.marksmangame.net.protocol;

public class Req {
    private TypeMsg type;
    private String playerName;
    private Double shotY;

    public Req() {
    }

    // No data commands: ready, pause, disconnect
    public Req(TypeMsg type) {
        this.type = type;
    }

    // Connect message
    public Req(TypeMsg type, String playerName) {
        this.type = type;
        this.playerName = playerName;
    }

    // Shot message
    public Req(TypeMsg type, Double shotY) {
        this.type = type;
        this.shotY = shotY;
    }

    public static Req connect(String playerName) {
        return new Req(TypeMsg.CONNECT, playerName);
    }

    public static Req shot(double shotY) {
        return new Req(TypeMsg.SHOT, shotY);
    }

    public TypeMsg getType() {
        return type;
    }

    public String getPlayerName() {
        return playerName;
    }

    public Double getShotY() {
        return shotY;
    }

    public void setType(TypeMsg type) {
        this.type = type;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public void setShotY(Double shotY) {
        this.shotY = shotY;
    }
}
