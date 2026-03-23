package org.example.marksmangame.server;

import org.example.marksmangame.model.GameModel;

public final class BServerModel {
    private static final GameModel MODEL = new GameModel();

    private BServerModel() {
    }

    public static GameModel getModel() {
        return MODEL;
    }
}
