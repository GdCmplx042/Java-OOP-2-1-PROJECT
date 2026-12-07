package com.example;

import java.util.ArrayList;
import java.util.Random;

public class Blackjack { // Casinos don't keep one deck for blackjack to keep players from counting

    Random rand = new Random();

    int currentHand = 0; // to navigate which hand player is manipulating

    private int cash = 200000;
    public int payout = 0;
    public boolean finished = false;

    class Player {
        public int[][] p = new int[10][2];
        public int score = 0;
        public int card = 0;
        public boolean bust = false;
        public int aceCount = 0;
        public int result = 0;
        public boolean stand = false;
        public int bet = 0;
        public boolean doubled = false;
    }

    public ArrayList<Player> players = new ArrayList<>();

    class Dealer {
        private int[][] d = new int[10][2];
        private int score = 0;
        public int card = 0;
        public int aceCount = 0;
        public boolean bust = false;
    }

    Dealer d = new Dealer();

    public void bet(int x) {
        Player p = players.get(currentHand);
        if (x <= cash) {
            p.bet += x;
            cash -= x;
        }
    }

    public void split() {
        Player player = players.get(currentHand);
        // only 2 cards of the same rank can be split, max 7 hands
        if (players.size() < 7 && player.card == 2 && player.p[0][0] == player.p[1][0] && cash >= player.bet) {
            Player p = new Player();
            int temp = player.p[1][0];
            int tempScore = 0;
            if (temp < 11) {
                tempScore = temp;
            } else if (temp > 10 && temp < 14) {
                tempScore = 10;
            } else if (temp == 14) {
                tempScore = 11;
                p.aceCount = 1;
                player.aceCount = 1; // each split ace is counted as 11 again
            }
            p.p[0][0] = player.p[1][0];
            p.p[0][1] = player.p[1][1];
            p.card = 1; // moved card is already in slot 0
            p.score = tempScore;
            p.bet = player.bet; // new hand gets its own bet
            cash -= player.bet;
            player.p[1][0] = 0;
            player.p[1][1] = 0;
            player.score = tempScore;
            player.card = 1;
            players.add(currentHand + 1, p);
            draw(p);
            draw(player);
            if (temp == 14) { // std blackjack rules state split aces force single draw stand
                p.stand = true;
                player.stand = true;
                nextHand();
            }
        }

    }

    public void nextHand() {

        currentHand++;

        while (currentHand < players.size()) {

            Player p = players.get(currentHand);

            if (!p.stand && !p.bust) {
                return;
            }

            currentHand++;
        }

        dealerTurn();
        finished = true;
    }

    public void dealerTurn() {
        while (d.score < 17) {
            dealerDraw();
        }
        if (d.score > 21)
            d.bust = true;
    }

    public int result(int x) {
        Player p = players.get(x);
        boolean pBlackjack = p.card == 2 && p.score == 21 && players.size() == 1;
        boolean dBlackjack = d.card == 2 && d.score == 21;
        if (p.bust) {
            p.result = -1;
            return -1;
        }
        if (pBlackjack && !dBlackjack) {
            cash += p.bet * 5 / 2;
            payout += p.bet * 5 / 2;
            p.result = 1;
            return 1;
        }
        if (d.bust) {
            cash += p.bet * 2;
            payout += p.bet * 2;
            p.result = 1;
            return 1;
        } else {
            if (dBlackjack && !pBlackjack) {
                p.result = -1;
                return -1;
            } else if (d.score > p.score) {
                p.result = -1;
                return -1;
            } else if (d.score < p.score) {
                cash += p.bet * 2;
                payout += p.bet * 2;
                p.result = 1;
                return 1;
            } else {
                cash += p.bet;
                payout += p.bet;
                p.result = 0;
                return 0;
            }
        }
    }

    public void doubleDraw() {
        Player p = players.get(currentHand);
        if (cash >= p.bet) {
            if (p.card != 2 || p.doubled) {
                return;
            }
            p.bet *= 2;
            cash -= p.bet;
            p.doubled = true;
            hit();
            p.stand = true;
        }
    }

    public void draw(Player p) {
        if (!p.stand) {
            final int rank = rand.nextInt(13) + 2;
            final int suit = rand.nextInt(4);
            p.p[p.card][0] = rank;
            p.p[p.card][1] = suit;
            p.card++;
            if (rank <= 10) {
                p.score += rank;
            }
            if (rank == 14) {
                p.aceCount++;
                p.score += 11;
            } else if (rank > 10 && rank < 14)
                p.score += 10;
            while (p.score > 21 && p.aceCount > 0) // loop for many aces in case
            {
                p.score -= 10;
                p.aceCount--;
            }
        }
    }

    public void dealerDraw() {
        final int rank = rand.nextInt(13) + 2;
        final int suit = rand.nextInt(4);
        d.d[d.card][0] = rank;
        d.d[d.card][1] = suit;
        d.card++;
        if (rank <= 10) {
            d.score += rank;
        }
        if (rank == 14) {
            d.aceCount++;
            d.score += 11;
        } else if (rank > 10 && rank < 14)
            d.score += 10;
        while (d.score > 21 && d.aceCount > 0) { // same loop as player
            d.score -= 10;
            d.aceCount--;
        }
    }

    public int getCash() {
        return cash;
    }

    public void stand() {

        players.get(currentHand).stand = true;
        nextHand();
    }

    public int getPlayerScore(int x) {
        return players.get(x).score;
    }

    public int getDealerScore() {

        return d.score;
    }

    public int[][] getPlayerCards(int x) {
        return players.get(x).p;
    }

    public int[][] getDealerCards() {

        return d.d;
    }

    public void hit() {
        Player p = players.get(currentHand);
        draw(p);
        if (p.score > 21) { // ace calc done in draw func
            p.bust = true;
            nextHand();
            p.result = -1;
        }
    }

    public void start() {
        Player playerOne = new Player();
        Player playerTwo = new Player();
        Player playerThree = new Player();
        Player playerFour = new Player();
        Player playerFive = new Player();
        Player playerSix = new Player();
        Player playerSeven = new Player();

        players.add(playerOne);
        players.add(playerTwo);
        players.add(playerThree);
        players.add(playerFour);
        players.add(playerFive);
        players.add(playerSix);
        players.add(playerSeven); // fill the list to ease calc

        Dealer dealer = new Dealer();

    }

    public void resetGame() {
        players.clear();
        Player p = new Player();
        players.add(p);
        d = new Dealer();
        currentHand = 0;
        payout = 0;
        finished = false;
    }
}