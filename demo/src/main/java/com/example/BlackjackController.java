package com.example;

// import java.io.IOException;
// import javafx.event.ActionEvent;
// import javafx.fxml.FXMLLoader;
// import javafx.stage.Stage;
// import javafx.scene.Node;
// import javafx.scene.Parent;
// import javafx.scene.Scene;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class BlackjackController {

    private boolean gameFinished = false;

    private final String[] suits = { // List of suits, range 0-3
            "diamonds", "hearts", "clubs", "spades"
    };

    private final String[] ranks = { // List of ranks, range 2-14, initial two are empty strings to adjust for
                                     // numerical consistency
            "", "", "2", "3", "4", "5", "6",
            "7", "8", "9", "10", "J", "Q", "K", "A"
    };

    @FXML
    private HBox playerCards;

    @FXML
    private HBox dealerCards;

    @FXML
    private Button hitButton;

    @FXML
    private Button standButton;

    @FXML
    private Label playerScore;

    @FXML
    private Label dealerScore;

    @FXML
    private VBox resultOverlay;

    @FXML
    private Label resultLabel;

    @FXML
    private Button playAgainButton;

    private Blackjack game = new Blackjack();

    @FXML
    private void hit() {

        game.hit();
        if (game.bust == 1) {
            gameFinished = true; // reveal the dealer's hidden card
            updateUI();
            showResult();
        } else {
            updateUI();
        }

        // UI update

        int[][] cards = game.getCards(0); // get the array
        int lastCard = game.pcard - 1;

        int rank = cards[lastCard][0];
        int suit = cards[lastCard][1];

        ImageView cardImage = loadCard(rank, suit); // load the card

        playerCards.getChildren().add(cardImage);
        updateUI();
    }

    @FXML
    private void stand() {

        game.stand();
        gameFinished = true;

        updateUI();
        showResult();
    }

    private void startGame() {

        gameFinished = false;
        hitButton.setDisable(false);
        standButton.setDisable(false);

        game.resetGame();

        game.drawCard(0);
        updateUI();
        game.drawCard(0);
        updateUI();

        game.drawCard(1);
        updateUI();
        game.drawCard(1);
        updateUI();
    }

    private ImageView loadCard(int rank, int suit) {

        String fileName = suits[suit] + "_" + ranks[rank] + ".png";

        String path = "/com/example/assets/image/" + fileName;

        Image image = new Image(getClass().getResource(path).toExternalForm());

        ImageView card = new ImageView(image);
        card.setFitWidth(100);
        card.setPreserveRatio(true);

        return card;
    }

    private void updateUI() {

        playerCards.getChildren().clear();
        dealerCards.getChildren().clear();

        int[][] p = game.getCards(0);
        int[][] d = game.getCards(1);

        // Draw the cards on the table

        for (int i = 0; i < game.pcard; i++) {
            playerCards.getChildren().add(loadCard(p[i][0], p[i][1]));
        }

        for (int i = 0; i < game.dcard; i++) {

            if (i == 1 && !gameFinished) {
                dealerCards.getChildren().add(loadCardBack());
            } else {
                dealerCards.getChildren().add(loadCard(d[i][0], d[i][1]));
            }
        }

        // Scoreline update

        playerScore.setText("Player: " + game.getScore(0));
        if (game.dcard != 2) {
            dealerScore.setText("Dealer: " + game.getScore(1));
        }

    }

    // Draw the face down card for dealer
    private ImageView loadCardBack() {
        String path = "/com/example/assets/image/back_dark.png";

        Image image = new Image(getClass().getResource(path).toExternalForm());

        ImageView card = new ImageView(image);
        card.setFitWidth(100);
        card.setPreserveRatio(true);

        return card;
    }

    public void initialize() {
        startGame();
    }

    // Final result

    private void showResult() {

        if (game.result == 1)
            resultLabel.setText("YOU WIN!");

        else if (game.result == -1)
            resultLabel.setText("DEALER WINS!");

        else
            resultLabel.setText("DRAW!");

        resultOverlay.setVisible(true);
        resultOverlay.setManaged(true);

        hitButton.setDisable(true);
        standButton.setDisable(true);
    }

    @FXML
    private void playAgain() {

        resultOverlay.setVisible(false);
        resultOverlay.setManaged(false);

        gameFinished = false;

        startGame();

        hitButton.setDisable(false);
        standButton.setDisable(false);
    }

    @FXML
    private void backToMenu(ActionEvent e) throws IOException {
        App.loadScene("menu.fxml");
    }
}
