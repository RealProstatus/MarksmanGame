package org.example.marksmangame.client;

public final class BClientModel {
    private static final ClientGameModel MODEL = new ClientGameModel();

    private BClientModel() {
    }

    public static ClientGameModel getModel() {
        return MODEL;
    }
}
