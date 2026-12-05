package com.example;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.stage.Stage;

public class SceneController {

    public void switchToBlackjack(ActionEvent event) throws IOException {
        App.loadScene("blackjack.fxml");
    }

    public void switchToPoker(ActionEvent event) throws IOException {
        App.loadScene("poker.fxml");
    }

    public void switchToMenu(ActionEvent event) throws IOException {
        App.loadScene("menu.fxml");
    }

    public void exit(ActionEvent event) throws IOException {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        System.out.println("Game quit");
        stage.close();
    }
}
