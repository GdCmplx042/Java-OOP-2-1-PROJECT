package com.example;

import java.util.Random;
 
public class Blackjack { // Casinos don't keep one deck for blackjack to keep players from counting

    Random rand = new Random();

    private int[][] plyr = new int[10][2]; // max lim 10 for now
    private int[][] dealer = new int[10][2];
    public int pscore = 0;
    public int dscore = 0;
    public int pcard = 0;
    public int dcard = 0;
    public int bust = 0;
    public int result = 0;

    public void stand() {
        while (dscore < 17) {
            drawCard(1); // dealer draws card
        }
        if (pscore > dscore) {
            result = 1;
        } else if (pscore < dscore) {
            result = -1;
        } else
            result = 0;
    }

    public void hit(){
        drawCard(0);
        if (pscore > 21)
        {   
            bust = 1;
        }
    }

    public void drawCard(int x) { // 0 - player, 1 - dealer

        final int rank = rand.nextInt(13) + 1;
        final int suit = rand.nextInt(4);

        if (x == 0) {
            plyr[pcard][0] = rank;
            plyr[pcard][0] = suit;
            pcard++;
            if (rank > 10) {
                pscore += 10;
            } else if (pscore > 10 && rank == 14) {
                pscore -= 9;
            } else
                pscore += rank;
        }
        if (x == 1) {
            dealer[dcard][0] = rank;
            dealer[dcard][1] = suit;
            dcard++;
            if (rank > 10) {
                dscore += 10;
            } else if (pscore > 10 && rank == 14) {
                dscore -= 9;
            } else
                dscore += rank;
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
    }
}
