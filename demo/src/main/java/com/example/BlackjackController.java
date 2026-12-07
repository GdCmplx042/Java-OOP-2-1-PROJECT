package com.example;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class BlackjackController {

    private boolean gameFinished = false;

    private final int interval = 1000; // interval amount

    private final String[] suits = { // List of suits, range 0-3
            "diamonds", "hearts", "clubs", "spades"
    };

    private final String[] ranks = { // List of ranks, range 2-14, initial two are empty strings to adjust for
            // numerical consistency
            "", "", "2", "3", "4", "5", "6",
            "7", "8", "9", "10", "J", "Q", "K", "A"
    };

    private final HBox[] players = new HBox[7]; // max 7 for limiting
    private final Label[] status = new Label[7]; // status of 7 hands

    @FXML
    private HBox playerCards;

    // Below are HBox elements (children) belonging to playerCards
    @FXML
    private HBox playerOne;

    @FXML
    private HBox playerTwo;

    @FXML
    private HBox playerThree;

    @FXML
    private HBox playerFour;

    @FXML
    private HBox playerFive;

    @FXML
    private HBox playerSix;

    @FXML
    private HBox playerSeven;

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
    private Label cashLabel;

    @FXML
    private TextField raiseField;

    @FXML
    private Button playAgainButton;

    private Blackjack game = new Blackjack();

    @FXML
    private void hit() {
        if (game.finished || game.players.get(0).card == 0) { // nothing to do before the deal
            return;
        }
        game.hit();
        updateUI();
    }

    @FXML
    private void split() {
        if (game.finished || game.players.get(0).card == 0) { // nothing to do before the deal
            return;
        }
        game.split();
        updateUI();
    }

    @FXML
    private void doubleDown() {
        if (game.finished || game.players.get(0).card == 0) { // nothing to do before the deal
            return;
        }
        int hand = game.currentHand;
        game.doubleDraw();
        if (game.currentHand == hand && game.players.get(hand).stand && !game.finished) {
            game.nextHand(); // doubleDraw stands hand after 1 draw
        }
        updateUI();
    }

    @FXML
    private void stand() {
        if (game.finished || game.players.get(0).card == 0) { // nothing to do before the deal
            return;
        }
        game.stand();
        updateUI();
    }

    @FXML
    private void raise() { // RAISE button places the bet and deals, only works before the deal
        if (game.finished || game.players.get(0).card != 0) {
            return;
        }
        bet();
        deal();
    }

    @FXML
    private void minRaise() {
        raiseField.setText(String.valueOf(fieldAmount() + interval));
    }

    @FXML
    private void minDeduct() {
        raiseField.setText(String.valueOf(Math.max(0, fieldAmount() - interval)));
    }

    private int fieldAmount() {
        try {
            return Integer.parseInt(raiseField.getText().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void bet() { // will happen only once, and then double split etc.
        int amount;
        try {
            amount = Integer.parseInt(raiseField.getText().trim());
        } catch (NumberFormatException e) {
            return;
        }
        if (amount <= 0) {
            return;
        }
        game.bet(amount);
    }

    private void startGame() {
        gameFinished = false;
        hitButton.setDisable(false);
        standButton.setDisable(false);
        game.resetGame();
        updateUI(); // clears table, waits for raise (bet) and then deal cards

    }

    private void deal() {
        if (game.players.get(0).bet != 0) {
            game.draw(game.players.get(0));
            updateUI();
            game.draw(game.players.get(0));
            updateUI();
            game.dealerDraw();
            updateUI();
            game.dealerDraw();
            if (game.getPlayerScore(0) == 21) { // blackjack, nothing left to do
                game.stand();
            }
            updateUI();
        }
    }

private void updateUI() {
    for (int i = 0; i < players.length; i++) {
        players[i].getChildren().clear();
    }
    dealerCards.getChildren().clear();
    int[][] d = game.getDealerCards();

    // Player cards

    for (int i = 0; i < game.players.size(); i++) { // access each player obj available or listed
        for (int j = 0; j < game.players.get(i).card; j++) { // get amount of ranks so get amount of cards
            players[i].getChildren().add(loadCard(game.players.get(i).p[j][0], game.players.get(i).p[j][1]));
        }
    }

    // Dealer cards

    for (int i = 0; i < game.d.card; i++) {
        if (i == 1 && !game.finished) { // second card stays face down until dealer plays
            dealerCards.getChildren().add(loadCardBack());
        } else {
            dealerCards.getChildren().add(loadCard(d[i][0], d[i][1]));
        }
    }

    // Scoreline update, shows every hand so a bust or split still displays correctly
    StringBuilder scores = new StringBuilder();
    for (int i = 0; i < game.players.size(); i++) {
        if (game.players.get(i).card == 0) {
            continue;
        }
        if (scores.length() > 0) {
            scores.append(" | ");
        }
        scores.append(game.getPlayerScore(i));
        if (game.players.get(i).bust) {
            scores.append(" BUST");
        }
    }
    playerScore.setText(scores.toString());

    if (game.finished) { // since dealer only starts drawing after game finished
        dealerScore.setText("" + game.getDealerScore());
    } else {
        dealerScore.setText("?");
    }

    if (game.finished && !gameFinished) {
        gameFinished = true;
        for (int i = 0; i < game.players.size(); i++) {
            game.result(i);
        }
        showResult();
    }

    cashLabel.setText("Cash: " + game.getCash()); // after results so payouts are included
}

    // ----- Don't have to alternate ----- //

    private ImageView loadCard(int rank, int suit) {

        String fileName = suits[suit] + "_" + ranks[rank] + ".png";

        String path = "/com/example/assets/image/" + fileName;

        Image image = new Image(getClass().getResource(path).toExternalForm());

        ImageView card = new ImageView(image);
        card.setFitWidth(100);
        card.setPreserveRatio(true);

        return card;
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
        players[0] = playerOne; // fill the array with the FXML hands
        players[1] = playerTwo;
        players[2] = playerThree;
        players[3] = playerFour;
        players[4] = playerFive;
        players[5] = playerSix;
        players[6] = playerSeven;
        startGame();
    }

    // Final result, need to update
    private void showResult() {
        resultLabel.setText("PAYOUT: " + game.payout);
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