package org.example.marksmangame;

import org.example.marksmangame.controller.GameController;
import org.example.marksmangame.model.GameModel;
import org.example.marksmangame.view.GameView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MarksmanGame extends Application {
    @Override
    public void start(Stage primaryStage) {
        GameModel model = new GameModel();
        GameView view = new GameView(900, 600);
        GameController controller = new GameController(model, view);

        Scene scene = new Scene(view);
        primaryStage.setTitle("Меткий стрелок (MVC + Threads)");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
