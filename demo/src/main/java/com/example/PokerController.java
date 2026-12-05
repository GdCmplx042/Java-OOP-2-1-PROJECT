package com.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class PokerController {

    private static final String HOST = "localhost";
    private static final int PORT = 5001; // something is listening to 5000 for some reason

    private final String[] suits = { // List of suits, range 0-3
            "diamonds", "hearts", "clubs", "spades"
    };

    private final String[] ranks = { // List of ranks, range 2-14, initial two are empty strings to adjust for
            // numerical consistency
            "", "", "2", "3", "4", "5", "6",
            "7", "8", "9", "10", "J", "Q", "K", "A"
    };
    private HBox[] seatCards = new HBox[5];
    private Label[] seatStatus = new Label[5];
    private VBox[] seatBox = new VBox[5];
    private Label[] seatBet = new Label[5];

    @FXML
    private Label opponentBet, opponent2Bet, opponent3Bet, opponent4Bet, myBetLabel;

    @FXML
    private HBox playerCards;

    @FXML
    private HBox opponentCards;

    @FXML
    private HBox boardCards;

    @FXML
    private Label potLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Label cashLabel;

    @FXML
    private Label opponentStatus;

    @FXML
    private VBox opponentSeat;

    @FXML
    private VBox opponent2Seat;
    @FXML
    private Label opponent2Status;
    @FXML
    private HBox opponent2Cards;

    @FXML
    private VBox opponent3Seat;
    @FXML
    private Label opponent3Status;
    @FXML
    private HBox opponent3Cards;

    @FXML
    private VBox opponent4Seat;
    @FXML
    private Label opponent4Status;
    @FXML
    private HBox opponent4Cards;

    @FXML
    private Button foldButton;

    @FXML
    private Button checkButton;

    @FXML
    private Button callButton;

    @FXML
    private Button raiseButton;

    @FXML
    private Button allInButton;

    @FXML
    private TextField raiseField;

    @FXML
    private VBox resultOverlay;

    @FXML
    private Label resultLabel;

    private Socket socket;
    private PrintWriter out;

    private int myId = -1;
    private int toCall = 0;
    private int myCash = 0;
    private boolean handOver = false;

    private int oppNumber(int id) {
        if (id < myId) {
            return id + 1;
        } else {
            return id;
        }
    }

    public void initialize() {
        setButtons(false, 0);
        myBetLabel.managedProperty().bind(myBetLabel.visibleProperty());
        statusLabel.setText("Waiting for opponent...");

        try {
            socket = new Socket(HOST, PORT); // here host is localhost since dont have real IP, port is 5001
            out = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            statusLabel.setText("Could not connect to the server");
            return;
        }

        Thread reader = new Thread(() -> {
            try {
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                String line;
                while ((line = in.readLine()) != null) { // stuck here until srv sents cmdline
                    String msg = line;
                    Platform.runLater(() -> handleMessage(msg)); // JFX thread handles the func
                }
            } catch (IOException e) {
            }
            Platform.runLater(() -> { // JFX thread handles the func
                if (!handOver) {
                    statusLabel.setText("Disconnected from server");
                    setButtons(false, 0);
                }
            });
        });
        reader.setDaemon(true); // bg daemon thread,
        reader.start();
    }

    // Server messages
    private void handleMessage(String msg) {
        String[] parts = msg.trim().split("\\s+");
        switch (parts[0]) {
            case "YOU": { // YOU + id -- can be treated as start of a round since first command each round, can act as a reset func
                myId = Integer.parseInt(parts[1]);
                HBox[] oppCards = { opponentCards, opponent2Cards, opponent3Cards, opponent4Cards };
                Label[] oppStatus = { opponentStatus, opponent2Status, opponent3Status, opponent4Status };
                VBox[] oppSeats = { opponentSeat, opponent2Seat, opponent3Seat, opponent4Seat };
                Label[] oppBets = { opponentBet, opponent2Bet, opponent3Bet, opponent4Bet };
                int k = 0;
                for (int id = 0; id < 5; id++) {
                    if (id == myId) {
                        seatCards[id] = playerCards;
                        seatStatus[id] = null;
                        seatBox[id] = null;
                        seatBet[id] = myBetLabel;
                    } else {
                        seatCards[id] = oppCards[k];
                        seatStatus[id] = oppStatus[k];
                        seatBox[id] = oppSeats[k];
                        seatBet[id] = oppBets[k];
                        k++;
                    }
                }
                break;
            }
            case "FOLDED": { // FOLDED + id
                int id = Integer.parseInt(parts[1]);
                if (id != myId) { // own cards stay on screen anyways
                    seatStatus[id].setText("FOLDED");
                    seatCards[id].getChildren().clear();
                }
                break;
            }
            case "YOUR_CARDS": // YOUR_CARDS s,r s,r
            {
                handOver = false;
                resultLabel.setText("");
                resultOverlay.setVisible(false);
                resultOverlay.setManaged(false);
                boardCards.getChildren().clear();
                for (int id = 0; id < 5; id++) {
                    if (id == myId) {
                        playerCards.getChildren().clear();
                        for (int i = 1; i < parts.length; i++) {
                            playerCards.getChildren().add(loadCard(parts[i]));
                        }
                    } else {
                        seatCards[id].getChildren().setAll(loadCardBack(), loadCardBack());
                        seatStatus[id].setText("");
                    }
                }
                statusLabel.setText("");
                break;
            } // since yourcards are sent first thing, can be represented as a sign that a new
              // round will begin, clear old values

            case "BOARD": // BOARD s,r s,r... (full board every time)
            {
                boardCards.getChildren().clear();
                for (int i = 1; i < parts.length; i++) {
                    boardCards.getChildren().add(loadCard(parts[i]));
                }
                break;
            }

            case "POT": {
                potLabel.setText("Pot: " + parts[1]);
                break;
            }

            case "YOUR_TURN": // YOUR_TURN + amount to call + cash in hand, received from takeTurn func
            {
                toCall = Integer.parseInt(parts[1]);
                myCash = Integer.parseInt(parts[2]);
                cashLabel.setText("Cash: " + myCash);
                statusLabel.setText("Your turn");
                setButtons(true, toCall);
                break;
            }
            case "BET": { // BET + id + amount
                int id = Integer.parseInt(parts[1]);
                int amount = Integer.parseInt(parts[2]);
                Label l = seatBet[id];
                l.setText("Bet: " + amount);
                l.setVisible(amount > 0);
                break;
            }

            case "SHOW": { // SHOW + id + s,r s,r (server only sends non folded players)
                int id = Integer.parseInt(parts[1]);
                if (id != myId) { // own cards are already on screen, folded or not
                    seatCards[id].getChildren().setAll(loadCard(parts[2]), loadCard(parts[3]));
                }
                break;
            }

            case "WINNER": { // WINNER + id + amount(pCash), sent once per winner (split pot = several)
                boolean first = !handOver; //
                handOver = true;
                setButtons(false, 0);
                int id = Integer.parseInt(parts[1]);
                String line;
                if (id == myId) {
                    line = "You win " + parts[2] + "!";
                } else
                    line = "Opponent " + oppNumber(id) + " wins " + parts[2] + "!";

                if (!first) {
                    resultLabel.setText(resultLabel.getText() + "\n" + line);
                } else
                    resultLabel.setText(line);

                if (id != myId) {
                    seatStatus[id].setText("WINNER");
                }
                resultOverlay.setVisible(true);
                resultOverlay.setManaged(true);
                break;
            }
        }
    }

    // Buttons
    private void setButtons(boolean myTurn, int callAmount) {
        foldButton.setDisable(!myTurn);
        checkButton.setDisable(!myTurn || callAmount > 0);
        callButton.setDisable(!myTurn || callAmount == 0);
        raiseButton.setDisable(!myTurn);
        raiseField.setDisable(!myTurn);
        allInButton.setDisable(!myTurn);

        if (myTurn && callAmount > 0) {
            callButton.setText("CALL " + callAmount);
        } else {
            callButton.setText("CALL");
        }
    }

    private void sendAction(String action) {
        setButtons(false, 0); // the server tells us when it is our turn again
        statusLabel.setText("");
        out.println(action);
    }

    @FXML
    private void fold() {
        sendAction("FOLD");
    }

    @FXML
    private void check() {
        sendAction("CHECK");
    }

    @FXML
    private void call() {
        sendAction("CALL");
    }

    @FXML
    private void allIn() {
        sendAction("ALLIN");
    }

    @FXML
    private void raise() {
        int amount;
        try {
            amount = Integer.parseInt(raiseField.getText().trim());
        } catch (NumberFormatException e) {
            statusLabel.setText("Enter a number to raise by");
            return;
        }

        // checked here because server ignores false raise without replying
        if (amount < 4000) {
            statusLabel.setText("Minimum raise is 4000");
            return;
        }
        if (amount + toCall > myCash) {
            statusLabel.setText("Not enough cash, try All In");
            return;
        }

        raiseField.clear();
        sendAction("RAISE " + amount);
    }

    // Cards
    private ImageView loadCard(String card) { // card arrives as "suit,rank"
        String[] sr = card.split(","); // remove ,
        int suit = Integer.parseInt(sr[0]);
        int rank = Integer.parseInt(sr[1]);

        String fileName = suits[suit] + "_" + ranks[rank] + ".png";

        String path = "/com/example/assets/image/" + fileName;

        Image image = new Image(getClass().getResource(path).toExternalForm());

        ImageView cardImage = new ImageView(image);
        cardImage.setFitWidth(100);
        cardImage.setPreserveRatio(true);

        return cardImage;
    }

    // Draw the face down card for the opponent
    private ImageView loadCardBack() {
        String path = "/com/example/assets/image/back_dark.png";

        Image image = new Image(getClass().getResource(path).toExternalForm());

        ImageView card = new ImageView(image);
        card.setFitWidth(100);
        card.setPreserveRatio(true);

        return card; 
    }

    @FXML
    private void backToMenu(ActionEvent e) throws IOException {
        try {
            if (socket != null) {
                socket.close(); // server sees dc and folds cli
            }
        } catch (IOException ex) {
        }
        App.loadScene("menu.fxml");
    }
}