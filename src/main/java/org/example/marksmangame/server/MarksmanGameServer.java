package org.example.marksmangame.server;

public final class MarksmanGameServer {
    private MarksmanGameServer() {
    }

    public static void main(String[] args) {
        new GameServer().start();
    }
}
