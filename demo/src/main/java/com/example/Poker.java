package com.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Random;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class Poker {

    Random rand = new Random();
    // public int playerID = 0; // get from server later when joining a table
    static ArrayList<Player> players = new ArrayList<>();
    // private ArrayList<int[]> player = new ArrayList<>();
    private final ArrayList<int[]> deck = new ArrayList<>();
    ArrayList<int[]> board = new ArrayList<>();
    BlockingQueue<Action> actions = new LinkedBlockingQueue<>();

    // We use blockingqueue as its better than normal queue for multithreading ops
    // (two thread access same elements/manipulate +
    // has a bonus of being able to WAIT until queue has an element to eject OR WAIT
    // until queue has space to insert/inject)

    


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

    public int handEval(Player p) {
        power = 1;
        ArrayList<int[]> player = new ArrayList<>(p.hand);
        player.addAll(board);

        p.highPairOne = 0;
        p.highPairTwo = 0;
        p.highTrioOne = 0;
        p.highTrioTwo = 0;
        p.highQuads = 0;
        p.straightTop = 0;
        p.straightFlushTop = 0;
        p.flushScore = 0;

        ArrayList<int[]> temp = new ArrayList<>(player);
        int clubs = 0;
        int diamonds = 0;
        int spades = 0;
        int hearts = 0;
        int same = 1;
        int pair = 0;
        int threeKind = 0;
        int fourKind = 0;
        int straightflush = 0;
        int streak = 1; // streak indicates array[i] = array[i + 1] - 1 | Ex: 1, 2, 3, 4, 5
        int maxStreak = 1;
        int rankTemp[] = new int[7];

        int straightFlushStreak = 1;

        // Set the highcard value beforehand
        if (player.get(0)[1] > player.get(1)[1]) {
            p.highcard = player.get(0)[1];
        } else {
            p.highcard = player.get(1)[1];
        }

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

        // flush score: ranks of the best five flush cards packed highest first
        // (list is still sorted by suit, then rank)
        int suitCount[] = { diamonds, hearts, clubs, spades };
        int flushCards = 0;
        for (int i = 6; i >= 0 && flushCards < 5; i--) {
            if (suitCount[player.get(i)[0]] >= 5) {
                p.flushScore = p.flushScore * 100 + player.get(i)[1]; // base 100, starts from last because highest
                                                                      // value is at the end (ascending order)
                flushCards++;
            }
        }

        // straight flush (list is still sorted by suit, then rank)
        for (int i = 0; i < 6; i++) {
            if (rankTemp[i] == rankTemp[i + 1] - 1 && player.get(i)[0] == player.get(i + 1)[0]) {
                straightFlushStreak++;
                if (straightFlushStreak >= 5) { // i + 1 is the top card of the run
                    straightflush = 1;
                    p.straightFlushTop = rankTemp[i + 1];
                }
            } else {
                straightFlushStreak = 1;
            }
        }

        // ace low straight flush (A, 2, 3, 4, 5 of the same suit)
        if (straightflush == 0) {
            for (int suit = 0; suit < 4; suit++) {
                boolean hasAce = false;
                int lowCards = 0; // counts the 2, 3, 4, 5 of this suit

                for (int[] card : player) {
                    if (card[0] != suit) {
                        continue;
                    }

                    if (card[1] == 14) {
                        hasAce = true;
                    } else if (card[1] <= 5) {
                        lowCards++;
                    }
                }

                if (hasAce && lowCards == 4) {
                    straightflush = 1;
                    p.straightFlushTop = 5;
                }
            }
        }

        // sort by rank only so straights and matching ranks are next to each other
        player.sort((a, b) -> Integer.compare(a[1], b[1]));

        for (int i = 0; i < 7; i++) {
            rankTemp[i] = player.get(i)[1];
        }

        for (int i = 0; i < 6; i++) {
            if (rankTemp[i] == rankTemp[i + 1] - 1) {// sees if next rank is same as current rank
                streak++;
                if (streak > maxStreak) {
                    maxStreak = streak;
                    if (maxStreak >= 5) {
                        p.straightTop = rankTemp[i + 1];
                    }
                }
            } else if (rankTemp[i] != rankTemp[i + 1]) // if cards not same and not in order then reset
            {
                streak = 1;
            }

            if (rankTemp[i] == rankTemp[i + 1]) {

                same++;
                if (i == 5) {
                    switch (same) {
                        case 2:
                            pair++;
                            if (rankTemp[i] > p.highPairOne) {
                                p.highPairTwo = p.highPairOne;
                                p.highPairOne = rankTemp[i];
                            } else if (rankTemp[i] > p.highPairTwo) {
                                p.highPairTwo = rankTemp[i];
                            }
                            break;
                        case 3:
                            threeKind++;
                            if (rankTemp[i] > p.highTrioOne) {
                                p.highTrioTwo = p.highTrioOne;
                                p.highTrioOne = rankTemp[i];
                            } else if (rankTemp[i] > p.highTrioTwo) {
                                p.highTrioTwo = rankTemp[i];
                            }
                            break;
                        case 4:
                            fourKind++;
                            if (rankTemp[i] > p.highQuads) {
                                p.highQuads = rankTemp[i];
                            }
                            break;
                        default:
                            break;
                    }
                }

            } else {

                switch (same) {
                    case 2:
                        pair++;
                        if (rankTemp[i] > p.highPairOne) {
                            p.highPairTwo = p.highPairOne;
                            p.highPairOne = rankTemp[i];
                        } else if (rankTemp[i] > p.highPairTwo) {
                            p.highPairTwo = rankTemp[i];
                        }
                        break;
                    case 3:
                        threeKind++;
                        if (rankTemp[i] > p.highTrioOne) {
                            p.highTrioTwo = p.highTrioOne;
                            p.highTrioOne = rankTemp[i];
                        } else if (rankTemp[i] > p.highTrioTwo) {
                            p.highTrioTwo = rankTemp[i];
                        }
                        break;
                    case 4:
                        fourKind++;
                        if (rankTemp[i] > p.highQuads) {
                            p.highQuads = rankTemp[i];
                        }
                        break;
                    default:
                        break;
                }
                same = 1;
            }
        }

        // with two trios, the lower trio is the pair of the full house
        if (p.highTrioTwo > p.highPairOne) {
            p.highPairOne = p.highTrioTwo;
        }

        // ace low straight (A, 2, 3, 4, 5)
        int lowRanks = 0;
        for (int i = 0; i < 6; i++) {
            if (rankTemp[i] >= 2 && rankTemp[i] <= 5 && (i == 0 || rankTemp[i] != rankTemp[i - 1])) {
                lowRanks++;
            }
        }
        if (rankTemp[6] == 14 && lowRanks == 4 && maxStreak < 5) {
            maxStreak = 5;
            p.straightTop = 5;
        }

        // highcard = rankTemp[6];
        if (pair > 0) {
            power = 2;
        }

        if (pair > 1) {
            power = 3;
        }

        if (threeKind > 0) {
            power = 4;
        }

        if (maxStreak >= 5) {
            power = 5;
        }

        if (Math.max(hearts, Math.max(diamonds, Math.max(clubs, spades))) >= 5) {
            power = 6;
        }

        if ((pair > 0 && threeKind > 0) || threeKind > 1) {
            power = 7;
        }

        if (fourKind > 0) {
            power = 8;
        }

        if (straightflush == 1) {

            power = 9;

            if (p.straightFlushTop == 14) {
                power = 10;
            }

        }
        player.clear();
        player.addAll(temp);
        return power;

    }

    static class Player {

        public int highPairOne = 0;
        public int highPairTwo = 0;
        public int highTrioOne = 0;
        public int highTrioTwo = 0;
        public int highQuads = 0;
        public int straightTop = 0;
        public int straightFlushTop = 0;
        public long flushScore = 0; // might exceed int limits
        public int id;
        public int cash = 200000;
        public int bet = 0;
        public int myBet = 0;
        public int highcard = 0;
        public int power = 0;
        public boolean folded = false;
        public volatile boolean connected = true;
        public ArrayList<int[]> hand = new ArrayList<>();
        public boolean turn = false;
        public Socket socket;
        public PrintWriter out;

        void send(String msg) {
            out.println(msg);
        }
    }

    public int ante = 1000;
    public int smallB = 2000;
    public int bigB = 4000;
    public int minR = 4000;
    public int pot = 0;
    public int highestCall = 0;
    public int minCall = 0;

    static class Action {

        int playerId;
        String[] parts; // chunking commandlines

        Action(int playerId, String line) {
            this.playerId = playerId;
            this.parts = line.trim().toUpperCase().split("\\s+"); // splits the blank lines and spaces so that command
                                                                  // can be formatted and understood
        }
    }

    public void raise(Player p, int x) {
        if (p.turn) {
            int t = x + highestCall - p.bet;
            if (t <= p.cash && x >= minR) {
                p.bet += t;
                p.cash -= t;
                p.turn = false;
            } else {
                System.out.println("Error");
            }
        }
        if (p.bet > highestCall) {
            highestCall = p.bet;
        }

    }

    public void minRaise(Player p) {
        int t = highestCall - p.bet;
        if (p.turn) {
            if (p.cash >= t + minR) {
                p.bet += minR + t;
                p.cash -= minR + t;
                p.turn = false;
            } else {
                allIn(p);
            }
        } else {
            System.out.println("Calm down son! Not your turn!");
        }

        if (p.bet > highestCall) {
            highestCall = p.bet;
        }
    }

    public void allIn(Player p) {
        if (p.turn) {
            p.bet += p.cash;
            p.cash = 0;
            p.turn = false;
            if (p.bet > highestCall) {
                highestCall = p.bet;
            }
        }
    }

    public void call(Player p) {
        if (p.turn) {
            if (highestCall - p.bet >= p.cash) {
                allIn(p);
            } else {
                int temp = highestCall - p.bet;
                p.bet += temp;
                p.cash -= temp;
            }
        }
        p.turn = false;
    }

    public void check(Player p) {
        if (p.turn) {
            if (highestCall == p.bet) {
                p.turn = false;
                System.out.println("Check");
            } else {
                System.out.println("Error!");
            }
        }
    }

    public void fold(Player p) {
        if (p.turn) {
            p.folded = true;
            p.turn = false;
        }
    }

    public volatile int goNextFinal = 0;

    public void betLoop() {
        while (goNextFinal <= 0) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    public void blind(Player p, int amount) {
        amount = Math.min(amount, p.cash);
        p.cash -= amount;
        p.bet += amount;
    }

    public int potNow() {
        int table = pot;
        for (Player p : players) {
            table += p.bet;
        }
        return table;
    }

    public int activeCount() {
        int n = 0;
        for (Player p : players) {
            if (!p.folded) {
                n++;
            }
        }
        return n;
    }

    public void broadcast(String msg) {
        for (Player p : players) {
            p.send(msg);
        }
    }

    public void broadcastBets() {
        for (Player p : players) {
            broadcast("BET " + p.id + " " + p.bet); // chips in front of the player this round
        }
    }

    public void announceBoard() {
        String table = "BOARD"; // switch case commandline
        for (int[] card : board) {
            table += " " + card[0] + "," + card[1]; // has empty space in the beginning so that chunking is possible in
                                                    // the send function
        }
        broadcast(table);
        broadcast("POT " + pot); // updates pot amount to all clients
    }

    public boolean roundDone(boolean[] acted) { // set value to true or false if pending actions remain from ANY player
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            if (p.folded || p.cash == 0) {
                continue; // ignores folded or broke players, can't participate in betting anymore
            }
            if (!acted[i] || p.bet != highestCall) {
                return false;
            }
        }
        return true;
    }

    public void bettingRound(int start) throws InterruptedException {
        boolean[] acted = new boolean[players.size()];
        int i = start; // initially 0
        while (activeCount() > 1 && !roundDone(acted)) { // active player on board > 1 AND pending actions remaining
            Player p = players.get(i);
            if (!p.folded && p.cash > 0 && !(acted[i] && p.bet == highestCall)) { // checks for unfolded, has cash, bet
                                                                                  // not equal to highestcall(+-) and
                                                                                  // acted is false
                int before = highestCall;
                takeTurn(p);
                acted[i] = true;
                if (highestCall > before) { // someone raised so everyone NEEDS an action, set value to false again
                    Arrays.fill(acted, false);
                    acted[i] = true; // set self value to true because if everyone calls no need for this player
                                     // action
                }
                broadcast("POT " + potNow()); // send pot value
                broadcastBets();
            }
            i = (i + 1) % players.size();
        }
    }

    public void takeTurn(Player p) throws InterruptedException {
        p.send("YOUR_TURN " + Math.max(0, highestCall - p.bet) + " " + p.cash); // formatted with required bet alongside
                                                                                // cash that player purse has
        p.turn = true;
        while (p.turn) {
            Action a = actions.take(); // takes the action commandline stored
            String cmd = a.parts[0]; // takes the already stripped part 0 (first part) and then assigns the value to
                                     // a string

            if (cmd.equals("DISCONNECT")) { // disconnected player counts as folded
                players.get(a.playerId).folded = true;
                broadcast("FOLDED " + a.playerId);
                if (a.playerId == p.id) {
                    p.turn = false;
                }
                continue;
            }
            if (a.playerId != p.id) {
                continue; // not their turn, ignore
            }
            switch (cmd) {
                case "FOLD":
                    fold(p);
                    broadcast("FOLDED" + " " + p.id);
                    break;
                case "CHECK":
                    check(p);
                    break;
                case "CALL":
                    call(p);
                    break;
                case "MINRAISE":
                    minRaise(p);
                    break;
                case "ALLIN":
                    allIn(p);
                    break;
                case "RAISE":
                    try {
                        raise(p, Integer.parseInt(a.parts[1])); // raise function takes params Player, int
                    } catch (NumberFormatException e) {
                    }
                    break;
            }
        }
    }

    public void awardLast() {
        for (Player p : players) {
            if (!p.folded) {
                p.cash += pot;
                broadcast("WINNER " + p.id + " " + pot); // sends money to the winner(s)
            }
        }
    }

    public void showdown() {
        ArrayList<Player> winners = new ArrayList<>();
        int best = 0;
        for (Player p : players) {
            if (p.folded) {
                continue;
            }
            int pPower = handEval(p);
            if (pPower > best) {
                best = pPower;
                winners.clear();
                winners.add(p);
            } else if (pPower == best) {
                int result = compareHands(p, winners.get(0), best); // every player in winners is tied, only need one
                                                                    // check
                if (result > 0) {
                    winners.clear();
                    winners.add(p);
                } else if (result == 0) {
                    winners.add(p); // tie
                }
            }
        }

        int share = pot / winners.size();
        for (Player p : winners) {
            p.cash += share;
            broadcast("WINNER " + p.id + " " + share);
        }
        winners.get(0).cash += pot % winners.size(); // extra chips go to the first winner
    }

    // returns 1 if a wins, -1 if b wins, 0 if they tie (both hands have the same
    // handPower)
    public int compareHands(Player a, Player b, int handPower) {
        if (handPower == 10) // royal flush always ties
        {
            return 0;
        }

        if (handPower == 9) { // straight flush
            if (a.straightFlushTop > b.straightFlushTop) {
                return 1;
            } else if (a.straightFlushTop < b.straightFlushTop) {
                return -1;
            }
            return 0;
        }

        if (handPower == 8) { // quads
            if (a.highQuads > b.highQuads) {
                return 1;
            } else if (a.highQuads < b.highQuads) {
                return -1;
            }
        }

        if (handPower == 7) { // full house
            if (a.highTrioOne > b.highTrioOne) {
                return 1;
            } else if (a.highTrioOne < b.highTrioOne) {
                return -1;
            }
            if (a.highPairOne > b.highPairOne) {
                return 1;
            } else if (a.highPairOne < b.highPairOne) {
                return -1;
            }
            return 0;
        }

        if (handPower == 6) { // flush
            if (a.flushScore > b.flushScore) {
                return 1;
            } else if (a.flushScore < b.flushScore) {
                return -1;
            }
            return 0;
        }

        if (handPower == 5) { // straight
            if (a.straightTop > b.straightTop) {
                return 1;
            } else if (a.straightTop < b.straightTop) {
                return -1;
            }
            return 0;
        }

        if (handPower == 4) { // trips
            if (a.highTrioOne > b.highTrioOne) {
                return 1;
            } else if (a.highTrioOne < b.highTrioOne) {
                return -1;
            }
        }

        if (handPower == 3) { // two pair
            if (a.highPairOne > b.highPairOne) {
                return 1;
            } else if (a.highPairOne < b.highPairOne) {
                return -1;
            }
            if (a.highPairTwo > b.highPairTwo) {
                return 1;
            } else if (a.highPairTwo < b.highPairTwo) {
                return -1;
            }
        }

        if (handPower == 2) { // one pair
            if (a.highPairOne > b.highPairOne) {
                return 1;
            } else if (a.highPairOne < b.highPairOne) {
                return -1;
            }
        }

        // last tiebreaker for quads, trips, two pair, one pair and high card
        if (a.highcard > b.highcard) {
            return 1;
        } else if (a.highcard < b.highcard) {
            return -1;
        }
        return 0;
    }

    public void flop() throws InterruptedException {
        Thread.sleep(1000);
        for (int i = 0; i < 3; i++) {
            board.add(drawCard());
            Thread.sleep(500); // delay between card deals
        }
        announceBoard();
        bettingRound(0);
        reset();
    }

    public void turn() throws InterruptedException {
        Thread.sleep(1000);
        board.add(drawCard());
        announceBoard();
        bettingRound(0);
        reset();
    }

    public void river() throws InterruptedException {
        Thread.sleep(1000);
        board.add(drawCard());
        announceBoard();
        bettingRound(0);
        reset();
    }

    public void reset() {
        for (Player p : players) {
            pot += p.bet;
            p.myBet += p.bet;
            p.bet = 0;
            p.turn = false;

        }
        highestCall = 0;
        minCall = 0;
        broadcastBets();
    }

    public void startGame() throws InterruptedException {
        initDeck();
        board.clear();
        pot = 0;
        for (Player p : players) {
            p.hand.clear();
            p.folded = (!p.connected); // if connected will return false, else will return true for dc player
            p.bet = 0;
            p.myBet = 0;
            p.turn = false;
            p.hand.add(drawCard());
            p.hand.add(drawCard());
            p.send("YOUR_CARDS " + p.hand.get(0)[0] + "," + p.hand.get(0)[1] + " "
                    + p.hand.get(1)[0] + "," + p.hand.get(1)[1]); // sends data on players hand cards
        }

        // blinds (player 0 small, player 1 big)
        blind(players.get(0), smallB);
        blind(players.get(1), bigB);
        highestCall = bigB;
        broadcastBets();

        bettingRound(2 % players.size());
        reset();
        if (activeCount() == 1) {
            awardLast();
            return;
        }
        flop();
        if (activeCount() == 1) {
            awardLast();
            return;
        }
        turn();
        if (activeCount() == 1) {
            awardLast();
            return;
        }
        river();
        if (activeCount() == 1) {
            awardLast();
            return;
        }
        for (Player p : players) {// reveal card ONLY for those that have stakes, not folded peeps
            if (!p.folded) {
                broadcast("SHOW " + p.id + " "
                        + p.hand.get(0)[0] + "," + p.hand.get(0)[1] + " "
                        + p.hand.get(1)[0] + "," + p.hand.get(1)[1]);
            }
        }
        Thread.sleep(1000);
        showdown();
    }

    public static void main(String[] args) throws Exception {
        Poker game = new Poker();
        ServerSocket server = new ServerSocket(5001); // port 5000 doesnt work rn for some reason, maybe something is
                                                      // listening on that

        while (players.size() < 5) { // table size set to 4 for game to start, can be increased or decreased,
                                     // holdback is UI elements!!


            Socket table = server.accept(); // blocker, must accept or doesnt fall through, socket object return type
            Player p = new Player();
            p.id = players.size(); // srv sends cli (actually sets) the id for the obj.
            p.socket = table;
            p.out = new PrintWriter(table.getOutputStream(), true); // autoflush is true, no need for flushing manually

            // Socket has two method - inputstream and outputstream, functions according to name, input listens, output sends, bot srv and cli haas output and input (2 way)

            players.add(p); // register in players
            p.send("YOU " + p.id);

            new Thread(() -> {
                try {
                    BufferedReader in = new BufferedReader(new InputStreamReader(table.getInputStream()));
                    String line;
                    while ((line = in.readLine()) != null) {
                        game.actions.add(new Action(p.id, line));
                    }
                } catch (IOException e) {
                }
                p.connected = false;
                game.actions.add(new Action(p.id, "DISCONNECT"));
            }).start();
        }

        while (!players.isEmpty()) {
            game.startGame();
            Thread.sleep(2000);
        }
        server.close();
    }
}
