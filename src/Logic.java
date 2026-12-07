import game.*;
import cards.Card;

public class Logic {
    Deck deck = new Deck();
    Table table = new Table();
    Hand hand1 = new Hand();
    Hand hand2 = new Hand();
    DiscardPile discardPile1 = new DiscardPile();
    DiscardPile discardPile2 = new DiscardPile();
    Player player1 = new Player(table, hand1, discardPile1, 1);
    Player player2 = new Player(table, hand2, discardPile2, 2);
    Card lastCard1;
    Card lastCard2;

    // Game logic variables
    public boolean iswar = false;
    public boolean matchend = false;
    public int winner;
    public int warwinner = 0;
    public int warcount = 0;
    int wartable4_result;
    int round = 0;
    int warStep = 0;

    public Logic() {
        // Set up a new game
        deck.shuffleDeck();
        deck.dealCards(hand1, hand2);
    }

    // Decide war winner
    // Check hand and discardPile, if both are empty then declare war end
    public void warWinner() {
        if (hand1.isEmpty() && discardPile1.isEmpty()) {
            warwinner = 2;
            iswar = false;
            warcount++; // Make sure decideTable doesn't run in do while loop
            System.out.println("War winner: player " + warwinner);
        } else if (hand2.isEmpty() && discardPile2.isEmpty()) {
            warwinner = 1;
            iswar = false;
            warcount++;
            System.out.println("War winner: player " + warwinner);
        }
    }

    // Decide match winner
    // Check hand and discardPile, if both are empty then declare match end
    public void decideWinner() {
        if (hand1.isEmpty() && discardPile1.isEmpty()) {
            winner = 2;
            matchend = true;
        } else if (hand2.isEmpty() && discardPile2.isEmpty()) {
            winner = 1;
            matchend = true;
        }
    }

    // War logic
    public void war() {

        // Only works if war is declared (iswar = true)
        if (iswar) {
            System.out.println("========War==========");

            // Play 3 cards in row for both players without deciding table
            for (int i = 0; i < 3; i++) {
                // Declare war end and war result if any player has empty hand & discardPile
                warWinner();
                // Break loop
                if (!iswar) {
                    return;
                }

                System.out.println("===========\nWar table " + (i + 1) + "\n===========");
                player1.playCard();
                player2.playCard();
                table.showTable();
            }

            // War table 4 and the war decider if both players had enough cards
            System.out.println("===========\nWar table 4\n===========");
            player1.playCard();
            player2.playCard();
            table.showTable();

            // Put table into war table 4 winner's discardPile
            // Return tableResult into wartable4_result
            wartable4_result = decideTable();

            // Check whether hand & discardPile is empty or not
            // In case another war is decided but a player has no card in hand
            warWinner();

            // Put discardPile into hand of war winner and ends war if there is a war winner
            // Very important else do while loop runs again
            // Also decides war winner if warWinner doesn't run
            switch (wartable4_result) {
                case 1 -> {
                    player1.discardToHand();
                    warwinner = 1;
                    iswar = false; // Declares war end if there is a war winner
                }
                case 2 -> {
                    player2.discardToHand();
                    warwinner = 2;
                    iswar = false;
                }
            }
        }
    }

    // Choose which discardPile to put table to
    public int decideTable() {
        int result;
        result = table.tableResult();

        // Declares war if cards equal
        if (result == 0) {
            iswar = true;
            warcount++; // Make sure decideTable doesn't run in do while loop
            return result;
        }
        // Put table to discardPile of round winner
        switch (result) {
            case 1 -> player1.tableToDiscard();
            case 2 -> player2.tableToDiscard();
        }
        return result;
    }

    // Play 1 round
    // Player 1/2 play cards
    // One click = one pair of cards on the table
    // Returns false if nobody could play (a player ran out of cards during a war)
    public boolean playCards() {
        if (iswar) {
            warWinner();             // if a player has no cards left, this ends the war
            if (!iswar) {
                warStep = 0;
                decideWinner();      // the player who still has cards wins the match
                return false;
            }
            warStep++;               // 1, 2, 3 = face down, 4 = the deciding cards
        } else {
            warStep = 0;
        }

        System.out.println("======Table " + round + "=======");
        round++;

        player1.playCard();
        player2.playCard();

        lastCard1 = table.cardAt(table.tableSize() - 2);
        lastCard2 = table.cardAt(table.tableSize() - 1);
        table.showTable();
        return true;
    }

    // Called when the animation of a pair is over: now the game really moves the cards
    public void finishStep() {
        if (warStep >= 1 && warStep <= 3) return;   // face-down cards: nothing to decide

        int result = table.tableResult();
        if (result == 0) {            // tie: war starts on the next click
            iswar = true;
            warStep = 0;
            return;
        }

        if (result == 1) player1.tableToDiscard();
        else player2.tableToDiscard();

        if (warStep == 4) {           // war won: the winner's pile goes to his hand (your rule)
            if (result == 1) player1.discardToHand();
            else player2.discardToHand();
            iswar = false;
            warStep = 0;
        }
        decideWinner();
    }

    // Decide table winner
    public void resolveTable() {
        // War checker
        do {
            // Only works if no wars are currently ongoing
            if (warcount == 0)
                decideTable();
            war();
        } while (iswar);
        // Reset warcount so decideTable works if no war
        warcount = 0;

        decideWinner();
    }

    public void playRound() {
        // Do nothing if the match is already over
        if (matchend)
            return;

        playCards();
        resolveTable();
    }
}