package org.example.marksmangame.threads;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import org.example.marksmangame.client.ClientGameModel;
import org.example.marksmangame.net.protocol.ArrowState;
import org.example.marksmangame.net.protocol.GamePhase;
import org.example.marksmangame.net.protocol.GameSnapshot;
import org.example.marksmangame.net.protocol.PlayerState;
import org.example.marksmangame.net.protocol.TargetState;
import org.example.marksmangame.view.GameFieldCanvas;

import java.util.HashMap;
import java.util.Map;

public class GameAnimator extends AnimationTimer {
    private static final Color[] PLAYER_COLORS = new Color[]{
            Color.DODGERBLUE,
            Color.ORANGERED,
            Color.SEAGREEN,
            Color.GOLDENROD
    };

    private final ClientGameModel model;
    private final GameFieldCanvas canvas;
    private final GraphicsContext graphicsContext;

    public GameAnimator(ClientGameModel model, GameFieldCanvas canvas) {
        this.model = model;
        this.canvas = canvas;
        this.graphicsContext = canvas.getGraphicsContext2D();
    }

    @Override
    // Renderer never simulates anything; it just paints the latest server snapshot
    public void handle(long now) {
        GameSnapshot snapshot = model.getSnapshot();
        double canvasWidth = canvas.getWidth();
        double canvasHeight = canvas.getHeight();
        double logicalWidth = snapshot.getFieldWidth() > 0 ? snapshot.getFieldWidth() : canvasWidth;
        double logicalHeight = snapshot.getFieldHeight() > 0 ? snapshot.getFieldHeight() : canvasHeight;
        double scaleX = canvasWidth / logicalWidth;
        double scaleY = canvasHeight / logicalHeight;

        graphicsContext.setFill(Color.WHITE);
        graphicsContext.fillRect(0, 0, canvasWidth, canvasHeight);

        drawTargets(snapshot, scaleX, scaleY, canvasHeight);
        drawArrows(snapshot, scaleX, scaleY);
        drawOverlay(snapshot, canvasWidth, canvasHeight);
    }

    // Targets are drawn from logical coordinates, scaled to the current canvas size
    private void drawTargets(GameSnapshot snapshot, double scaleX, double scaleY, double canvasHeight) {
        graphicsContext.setStroke(Color.LIGHTGRAY.deriveColor(0, 1, 1, 0.6));
        graphicsContext.setLineWidth(1);

        for (TargetState target : snapshot.getTargets()) {
            double x = target.getX() * scaleX;
            double y = target.getY() * scaleY;
            double radiusX = target.getRadius() * scaleX;
            double radiusY = target.getRadius() * scaleY;

            graphicsContext.strokeLine(x, 0, x, canvasHeight);
            graphicsContext.setFill(Color.rgb(215, 43, 43));
            graphicsContext.fillOval(x - radiusX, y - radiusY, radiusX * 2, radiusY * 2);
            graphicsContext.setStroke(Color.DARKRED);
            graphicsContext.strokeOval(x - radiusX, y - radiusY, radiusX * 2, radiusY * 2);
        }
    }

    // Arrow colors are deterministic so every client sees the same player coloring
    private void drawArrows(GameSnapshot snapshot, double scaleX, double scaleY) {
        Map<String, Color> arrowColors = new HashMap<>();
        for (PlayerState player : snapshot.getPlayers()) {
            arrowColors.put(player.getId(), PLAYER_COLORS[player.getColorIndex() % PLAYER_COLORS.length]);
        }

        graphicsContext.setLineWidth(3);
        for (ArrowState arrow : snapshot.getArrows()) {
            Color color = arrowColors.getOrDefault(arrow.getOwnerId(), Color.DIMGRAY);
            graphicsContext.setStroke(color);
            graphicsContext.strokeLine(
                    arrow.getX() * scaleX,
                    arrow.getY() * scaleY,
                    (arrow.getX() + arrow.getWidth()) * scaleX,
                    arrow.getY() * scaleY
            );
        }
    }

    // Overlay text makes non-running phases obvious without mutating the scene graph
    private void drawOverlay(GameSnapshot snapshot, double canvasWidth, double canvasHeight) {
        if (snapshot.getPhase() == GamePhase.RUNNING) {
            return;
        }

        graphicsContext.setFill(Color.rgb(255, 255, 255, 0.78));
        graphicsContext.fillRect(0, 0, canvasWidth, canvasHeight);

        graphicsContext.setFill(Color.DARKSLATEGRAY);
        graphicsContext.setTextAlign(TextAlignment.CENTER);
        graphicsContext.setFont(Font.font("Arial", 26));

        String headline = switch (snapshot.getPhase()) {
            case PAUSED -> "Paused";
            case FINISHED -> snapshot.getWinnerName() == null
                    ? "Match finished"
                    : "Winner: " + snapshot.getWinnerName();
            case LOBBY -> "Lobby";
            default -> "";
        };

        graphicsContext.fillText(headline, canvasWidth / 2, canvasHeight / 2 - 20);
        graphicsContext.setFont(Font.font("Arial", 16));
        String statusMessage = snapshot.getStatusMessage() == null ? "" : snapshot.getStatusMessage();
        graphicsContext.fillText(statusMessage, canvasWidth / 2, canvasHeight / 2 + 18, canvasWidth - 80);
    }
}
