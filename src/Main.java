/**
 * Entry point of the program. It creates the game window.
 *
 * @author Soufiane Boudinar
 */
public class Main {
    public static void main(String[] args) {
        Logic logic = new Logic();
        new Game(logic);
    }
}