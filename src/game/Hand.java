package game;

import cards.Card;

import java.util.Stack;

/**
 * Hand of a player: a face-down pile of cards stored in a
 * {@code Stack<Card>}. The player always plays the top card.
 *
 * @author Soufiane Boudinar
 */
public class Hand {
    private Stack<Card> hand;
    public Hand(){
        hand = new Stack<>();
    }

    public void toHand(Card card){
        hand.push(card);
    }

    public Card fromHand() {
        return hand.pop();
    }

    /** Checks if hand is empty
     * Improtant because if both discard pile and hand are empty player loses
     *
     * @return boolean
     */
    public boolean isEmpty() {
        return hand.empty();
    }

    public void showHand() {
        hand.peek().displayCard();
    }

    public void showHandAdmin(){
        int hand_size = hand.size() - 1;
        for (int i = hand_size; i >= 0; i--) {
            hand.elementAt(i).displayCard();
        }
    }

    public int handSize() {
        return hand.size();
    }
}
