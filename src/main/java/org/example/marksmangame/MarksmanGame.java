package org.example.marksmangame;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MarksmanGame extends Application {
    @Override
    // Just boot the client UI and let the controller take over from here
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(MarksmanGame.class.getResource("view/game_view.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        primaryStage.setTitle("Marksman Game");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
