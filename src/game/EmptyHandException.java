package game;

/**
 * Unchecked exception thrown when a player must play a card but has
 * no cards left, neither in the hand nor in the discard pile.
 * The message is "Player X has no cards left to play".
 *
 * @author Soufiane Boudinar
 */
public class EmptyHandException extends RuntimeException {
    public EmptyHandException(int playerId) {
        super("Player " + playerId + " has no cards left to play");
    }
}