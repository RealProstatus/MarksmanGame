package org.example.marksmangame.threads;

import org.example.marksmangame.model.GameModel;

public class GameLogicThread extends Thread {
    private final GameModel model;

    // This thread is the whole server-side heartbeat of the match
    public GameLogicThread(GameModel model) {
        this.model = model;
        setDaemon(true);
        setName("marksman-server-game-loop");
    }

    @Override
    // Tick world state, broadcast a snapshot, sleep a bit, repeat until the round stops
    public void run() {
        while (!isInterrupted()) {
            boolean keepRunning = model.advanceFrame();
            model.event();

            if (!keepRunning) {
                break;
            }

            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                interrupt();
                break;
            }
        }
    }
}
