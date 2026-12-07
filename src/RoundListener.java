/**
 * Listener used by {@code GamePanel} to inform the window of the
 * progress of a round, without knowing the window class.
 * It is implemented by {@code Game}.
 *
 * @author Soufiane Boudinar
 */
public interface RoundListener {
    /** Called when the introduction animation is finished. */
    void introFinished();


    /** Called when a round starts, so the button can be disabled. */
    void roundStarted();

    /** Called when a round is finished, so the button can be enabled again or the winner can be displayed. */
    void roundFinished();
}