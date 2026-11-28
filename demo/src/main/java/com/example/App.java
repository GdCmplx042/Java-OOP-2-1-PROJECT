package com.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;

        loadScene("menu.fxml");

        stage.setTitle("Card Games");
        stage.show();
    }

    public static void loadScene(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(
            App.class.getResource(fxml)
        );

        Scene scene = new Scene(loader.load());

        primaryStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}