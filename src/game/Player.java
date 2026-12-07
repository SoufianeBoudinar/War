package game;

/**
 * Player of the game. A player uses his hand, his discard pile and the
 * table shared by both players, all received through the constructor.
 *
 * @author Soufiane Boudinar
 */
public class Player {
    private int player_id;
    private Hand hand;
    private Table table;
    private DiscardPile discardPile;

    public Player(Table table, Hand hand, DiscardPile discardPile,int player) {
        this.table = table;
        this.hand = hand;
        this.discardPile = discardPile;
        this.player_id = player;
    }

    /**
     * Moves all the cards of the table to the discard pile of this player,
     * because he won the round.
     */
    public void tableToDiscard(){
        int tablesize = table.tableSize() - 1;
        for (int i = tablesize; i >= 0; i--) {
            discardPile.toDiscard(table.fromTable(i));
        }
    }

    public void discardToHand(){
        int discardsize = discardPile.discardSize() - 1;
        for (int i = discardsize; i >= 0; i--) {
            hand.toHand(discardPile.fromDiscard());
        }
    }

    public void seeHand(){
        hand.showHand();
    }

    /**
     * Plays the top card of the hand onto the table. If the hand is empty,
     * the discard pile becomes the new hand first (rule R5).
     *
     * @return the card placed on the table
     * @throws EmptyHandException if both the hand and the discard pile are empty
     */
    public void playCard() {


        if (hand.isEmpty() && discardPile.isEmpty()) {
            throw new EmptyHandException(player_id);
        } else if (hand.isEmpty()) {
            discardToHand();
        }

        table.toTable(hand.fromHand());

        System.out.println("Player " + player_id +  " hand size:" + hand.handSize() + ", discard size: " + discardPile.discardSize());
    }
}
