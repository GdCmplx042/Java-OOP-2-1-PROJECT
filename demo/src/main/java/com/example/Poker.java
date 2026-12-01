package com.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class Poker {

    Random rand = new Random();

    public int playerID = 0; // get from server later when joining a table

    private ArrayList<int[]> player = new ArrayList<>();
    private ArrayList<int[]> deck = new ArrayList<>();

    public int playercount = 0;
    public int power = 1;

    public void initDeck() {
        deck.clear();

        for (int i = 0; i < 4; i++) {
            for (int j = 2; j <= 14; j++) {
                deck.add(new int[] { i, j }); // i and j depicts suit and rank
            }
        }
        Collections.shuffle(deck);
    }

    public int[] drawCard() {
        if (deck.isEmpty()) {
            return null;
        }

        return deck.remove(deck.size() - 1);
    }

    public void handEval() {

        power = 1;

        ArrayList<int[]> temp = new ArrayList<>(player);
        int clubs = 0;
        int diamonds = 0;
        int spades = 0;
        int hearts = 0;
        int highcard = 0;
        int same = 1;
        int pair = 0;
        int threeKind = 0;
        int fourKind = 0;
        int straightflush = 0;
        int royalflush = 0;
        int streak = 1; // streak indicates array[i] = array[i + 1] - 1 | Ex: 1, 2, 3, 4, 5
        int maxStreak = 1;
        int rankTemp[] = new int[7];

        int straightFlushStart = 0;
        int straightFlushEnd = 0;
        int straightFlushStreak = 1;
        int royalFlushStreak = 1;

        // Set the highcard value beforehand

        if (player.get(0)[1] > player.get(1)[1]) {
            highcard = player.get(0)[1];
        } else
            highcard = player.get(1)[1];

        // sort player hand to ease calculation

        player.sort((a, b) -> {
            int result = Integer.compare(a[0], b[0]);

            if (result == 0) {
                return Integer.compare(a[1], b[1]);
            }
            return result;
        });

        // count matching suit

        for (int i = 0; i < 7; i++) {
            int suitTemp = player.get(i)[0];
            rankTemp[i] = (player.get(i)[1]);
            switch (suitTemp) {
                case 0:
                    diamonds++;
                    break;
                case 1:
                    hearts++;
                    break;
                case 2:
                    clubs++;
                    break;
                case 3:
                    spades++;
                    break;
            }
            // Calculating for straights, pairs, two pairs, three of a kind, four of a kind
        }

        // straight flush (list is still sorted by suit, then rank)
        for (int i = 0; i < 6; i++) {
            if (rankTemp[i] == rankTemp[i + 1] - 1) {
                if (player.get(i)[0] == player.get(i + 1)[0]) { // sees if next suit is same as current suit while also
                                                                // being apart a rank difference of 1
                    straightFlushStreak++;
                    if (straightFlushStreak == 2) { // Commits start of a potential straight flush and registers first
                                                    // value to calculate for royal flush
                        straightFlushStart = rankTemp[i];
                    }
                    if (straightFlushStreak >= 5) { // Commits the end of it
                        straightFlushEnd = rankTemp[i + 1];
                        straightflush = 1;
                    }
                } else
                    straightFlushStreak = 1;
            } else
                straightFlushStreak = 1;
        }

        // ace low straight flush (A, 2, 3, 4, 5 of the same suit)
        for (int s = 0; s < 4; s++) {
            boolean ace = false;
            int low = 0;
            for (int[] c : player) {
                if (c[0] == s) {
                    if (c[1] == 14)
                        ace = true;
                    else if (c[1] <= 5)
                        low++;
                }
            }
            if (ace && low == 4 && straightflush == 0) {
                straightflush = 1;
                straightFlushEnd = 5;
            }
        }
        straightFlushStart = straightFlushEnd - 4;

        // sort by rank only so straights and matching ranks are next to each other
        player.sort((a, b) -> Integer.compare(a[1], b[1]));

        for (int i = 0; i < 7; i++) {
            rankTemp[i] = player.get(i)[1];
        }

        for (int i = 0; i < 6; i++) {
            if (rankTemp[i] == rankTemp[i + 1] - 1) {// sees if next rank is same as current rank
                streak++;
                if (streak > maxStreak)
                    maxStreak = streak;
            } else if (rankTemp[i] != rankTemp[i + 1]) // if cards are same then continue since possibility remains
                streak = 1;

            if (rankTemp[i] == rankTemp[i + 1]) {

                same++;
                if (i == 5) {
                    if (same == 2) {

                        pair++;

                    } else if (same == 3) {

                        threeKind++;

                    } else if (same == 4) {

                        fourKind++;
                    }
                }

            } else {

                if (same == 2) {

                    pair++;

                } else if (same == 3) {

                    threeKind++;

                } else if (same == 4) {

                    fourKind++;
                }
                same = 1;
            }
        }

        // ace low straight (A, 2, 3, 4, 5)
        int lowRanks = 0;
        for (int i = 0; i < 6; i++) {
            if (rankTemp[i] >= 2 && rankTemp[i] <= 5 && (i == 0 || rankTemp[i] != rankTemp[i - 1]))
                lowRanks++;
        }
        if (rankTemp[6] == 14 && lowRanks == 4)
            maxStreak = Math.max(maxStreak, 5);

        // highcard = rankTemp[6];
        if (pair > 0)

            power = 2;

        if (pair > 1)

            power = 3;

        if (threeKind > 0)

            power = 4;

        if (maxStreak >= 5)

            power = 5;

        if (Math.max(hearts, Math.max(diamonds, Math.max(clubs, spades))) >= 5)

            power = 6;

        if ((pair > 0 && threeKind > 0) || threeKind > 1)

            power = 7;

        if (fourKind > 0)

            power = 8;

        if (straightflush == 1) {

            power = 9;

            if (straightFlushStart == 10 && straightFlushEnd == 14)

                power = 10;

        }
        player.clear();
        player.addAll(temp);

    }

    // All the values below can be manipulated by server

    public int pCash = 200000; // 200k starting
    public int ante = 1000; // per round ante
    public int smallB = 2000;
    public int bigB = 4000;
    public int minR = 4000;
    public int bet = 0;
    public int pot = 0;
    public int highestCall = 0;
    public int minCall = 0;

    public int myBet = 0;

    boolean turn = false;

    public void raise(int x) {
        if (turn) {
            int t = x + highestCall - bet;
            if (t <= pCash && x >= minR) {
                bet += t;
                pCash -= t;
                turn = false;
            } else
                System.out.println("Error");
        }
        if (bet > highestCall) {
            highestCall = bet;
        }

    }

    public void minRaise() {
        int t = highestCall - bet;
        if (turn) {
            if (pCash >= t + minR) {
                bet += minR + t;
                pCash -= minR + t;
                turn = false;
            } else
                allIn();
        } else
            System.out.println("Calm down son! Not your turn!");

        if (bet > highestCall) {
            highestCall = bet;
        }
    }

    public void allIn() {
        if (turn) {
            bet += pCash;
            pCash = 0;
            turn = false;
            if (bet > highestCall) {
                highestCall = bet;
            }
        }
    }

    public void call() {
        if (turn) {
            if (highestCall - bet >= pCash) {
                allIn();
            } else {
                int temp = highestCall - bet;
                bet += temp;
                pCash -= temp;
            }
        }
        turn = false;
    }

    public void check() {
        if (turn) {
            if (highestCall == bet) {
                turn = false;
                System.out.println("Check");
            } else
                System.out.println("Error!");
        }
    }

    public boolean folded = false;

    public void fold() {
        if (turn) {
            // playercount--;
            goNext = 1;
            myBet += bet;
            folded = true;
            turn = false;
            bet = 0;
        }
    }

    public volatile int goNext = -1;

    public void betLoop() {
        while (goNext <= 0) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    public void flop() {
        for (int i = 0; i < 3; i++) {
            player.add(drawCard());
        }
        betLoop();
        reset();
    }

    public void turn() {
        player.add(drawCard());
        betLoop();
        reset();
    }

    public void river() {
        player.add(drawCard());
        betLoop();
        reset();
    }

    public void reset() {
        // pot += bet;
        myBet += bet;
        bet = 0;
        highestCall = 0;
        minCall = 0;
        turn = false;
        goNext = -1;
    }

    public void startGame() {
        initDeck();

        player.clear(); // Wipe cards each round
        // pot = 0;
        myBet = 0;
        bet = 0;
        goNext = -1;
        folded = false;
        turn = false;   

        // pre flop
        player.add(drawCard());
        player.add(drawCard());
        if (playerID == 0) {
            bet += smallB;
            pCash -= smallB;
        } else if (playerID == 1) {
            bet += bigB;
            pCash -= bigB;
        } else {
            bet += 1000;
            pCash -= 1000;
        }
        highestCall = bigB;
        betLoop();
        reset();
        if (folded) return;
        flop();
        if (folded) return;
        turn();
        if (folded) return;
        river();
        if (folded) return;
        handEval();
    }

}
