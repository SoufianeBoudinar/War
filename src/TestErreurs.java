import cards.Ace;
import cards.Number;
import game.*;

// Tests of error scenarios (E1-E4) and of the main game rules (V1-V3).
// Run it from the compiled classes: java -cp out/production/War TestErreurs
public class TestErreurs {
    static int passed = 0;
    static int failed = 0;

    // Prints OK or FAIL and counts the result
    static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("OK: " + name);
        } else {
            failed++;
            System.out.println("FAIL: " + name);
        }
    }

    public static void main(String[] args) {
        // E1: a player with an empty hand and an empty discard pile has to play
        Player player = new Player(new Table(), new Hand(), new DiscardPile(), 1);
        try {
            player.playCard();   // must fail
            check("E1 exception expected but none was thrown", false);
        } catch (EmptyHandException e) {
            passed++;
            System.out.println("OK: " + e.getMessage());
        }

        // E2: empty hand but cards in the discard pile -> no error, the pile becomes the hand
        Table table2 = new Table();
        DiscardPile pile2 = new DiscardPile();
        pile2.toDiscard(new Number(0, 0));
        Player player2 = new Player(table2, new Hand(), pile2, 1);
        try {
            player2.playCard();
            check("E2 empty hand refilled from the discard pile",
                    table2.tableSize() == 1 && pile2.isEmpty());
        } catch (EmptyHandException e) {
            check("E2 empty hand refilled from the discard pile", false);
        }

        // E3: a player loses all his cards -> the match ends and the other player wins
        Logic logic3 = new Logic();
        while (!logic3.hand1.isEmpty()) logic3.hand1.fromHand();
        logic3.decideWinner();
        check("E3 player 1 has no cards: match over, player 2 wins",
                logic3.matchend && logic3.winner == 2);

        // E4: a player has no cards at the start of a war -> the war stops, the other player wins
        Logic logic4 = new Logic();
        while (!logic4.hand1.isEmpty()) logic4.hand1.fromHand();
        logic4.iswar = true;
        boolean played = logic4.playCards();
        check("E4 war with no cards left: nobody plays, player 2 wins",
                !played && !logic4.iswar && logic4.matchend && logic4.winner == 2);

        // V1: the 54 cards are dealt 27 / 27
        Logic logic5 = new Logic();
        check("V1 deal: 27 cards for each player",
                logic5.hand1.handSize() == 27 && logic5.hand2.handSize() == 27);

        // V2: the higher card wins and the winner takes both cards
        Logic logic6 = new Logic();
        logic6.table.toTable(new Ace(0));        // player 1 plays an ace (rank 13)
        logic6.table.toTable(new Number(0, 0));  // player 2 plays a 2 (rank 1)
        logic6.warStep = 0;
        logic6.finishStep();
        check("V2 higher card wins: player 1 gets the 2 cards",
                logic6.discardPile1.discardSize() == 2 && logic6.table.tableSize() == 0);

        // V3: two cards of the same rank start a war
        Logic logic7 = new Logic();
        logic7.table.toTable(new Number(0, 3));  // 5 of hearts
        logic7.table.toTable(new Number(1, 3));  // 5 of diamonds
        logic7.warStep = 0;
        logic7.finishStep();
        check("V3 same rank: a war starts", logic7.iswar);

        System.out.println("Result: " + passed + " passed, " + failed + " failed");
    }
}
