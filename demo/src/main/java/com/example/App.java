package com.example;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;

        loadScene("menu.fxml");
        stage.setTitle("Cards R Us");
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