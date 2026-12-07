package game;

import cards.Card;

import java.util.Stack;

/**
 * Discard pile of a player: the cards the player has won.
 * The last card won is the one displayed. When the hand is empty,
 * this pile becomes the new hand (rule R5).
 *
 * @author Soufiane Boudinar
 */
public class DiscardPile {
    private Stack<Card> discard_pile;

    public DiscardPile() {
        this.discard_pile = new Stack<>();
    }

    public void toDiscard(Card card) {
        discard_pile.push(card);
    }

    public Card fromDiscard() {
        return discard_pile.pop();
    }

    /** Checks if discard pile is empty
     * Improtant because if both discard pile and hand are empty player loses
     *
     * @return boolean
     */
    public boolean isEmpty() {
        return discard_pile.empty();
    }

    public void showDiscardPile() {
        int table_size = discard_pile.size() - 1;
        for (int i = table_size; i >= 0; i--) {
            discard_pile.elementAt(i).displayCard();
        }
    }

    public int discardSize() {
        return discard_pile.size();
    }

    public Card topCard() {
        if (discard_pile.empty()) return null;
        return discard_pile.peek();
    }
}
