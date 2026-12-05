package com.example;
 
import java.util.Random;

public class Blackjack { // Casinos don't keep one deck for blackjack to keep players from counting

    Random rand = new Random();

    private int[][] plyr = new int[10][2]; // max lim 10 for now
    private int[][] dealer = new int[10][2];
    private int pscore = 0;
    private int dscore = 0;
    public int pcard = 0;
    public int dcard = 0;
    public int bust = 0;
    public int aceCount = 0;
    public int result = 0;

    public int getScore(int x) {
        if (x == 0) {
            return pscore;
        } else
            return dscore;
    }

    public int[][] getCards(int x) {
        if (x == 0) // Player
        {
            return plyr;
        } else
            return dealer;
    }

    public void stand() {
        while (dscore < 17) {
            drawCard(1); // dealer draws card
        }
        if (pscore > dscore || dscore > 21) {
            result = 1; // player win
        } else if (pscore < dscore) {
            result = -1; // dealer win
        } else
            result = 0; // draw
    }

    public void hit() {
        drawCard(0);
        if (pscore > 21 && aceCount <= 0) {
            bust = 1;
            result = -1;
        }
        else if (pscore > 21 && aceCount > 0)
            {
                pscore -=10;
                aceCount--;
            } 
    }

    public void drawCard(int x) { // 0 - player, 1 - dealer

        final int rank = rand.nextInt(13) + 2;
        final int suit = rand.nextInt(4);

        if (x == 0) {
            plyr[pcard][0] = rank;
            plyr[pcard][1] = suit;
            pcard++;
            if (rank <= 10) {
                pscore += rank;
            }
            if (rank == 14) {
                aceCount++;
                pscore += 11;
                if (pscore > 21) {
                    pscore -= 10;
                }
            } else if (rank > 10 && rank < 14)
                pscore += 10;

        }
        if (x == 1) {
            dealer[dcard][0] = rank;
            dealer[dcard][1] = suit;
            dcard++;
            if (rank <= 10) {
                dscore += rank;
            }
            if (rank == 14) {
                dscore += 11;
                if (dscore > 21) {
                    dscore -= 10;
                }
            } else if (rank > 10 && rank < 14)
                dscore += 10;
        }
    }

    public void resetGame() {
        plyr = new int[10][2];
        dealer = new int[10][2];
        pscore = 0;
        dscore = 0;
        pcard = 0;
        dcard = 0;
        bust = 0;
        result = 0;
        aceCount = 0;
    }
}