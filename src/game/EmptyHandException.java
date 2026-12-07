package game;

// Thrown when a player has to play a card but has no cards left.
public class EmptyHandException extends RuntimeException {
    public EmptyHandException(int playerId) {
        super("Player " + playerId + " has no cards left to play");
    }
}