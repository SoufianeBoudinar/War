import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Main window of the game. It contains the {@code GamePanel} and the
 * "Play card" button, and implements {@code RoundListener} to enable or
 * disable the button and display the winner.
 *
 * @author Soufiane Boudinar
 */
public class Game extends JFrame implements RoundListener {
    GamePanel panel;
    JButton dealButton;
    Logic logic;

    /**
     * Inner class (non static) that handles the click on the button.
     * It calls {@code startRound()} of the panel.
     */
    class DealListener implements ActionListener {

        /**
         * Called when the player clicks the button. Starts a round.
         *
         * @param e the click event
         */
        @Override
        public void actionPerformed(ActionEvent e) {
            panel.startRound();
        }
    }

    /**
     * Creates the window: the game panel in the center and the
     * "Play card" button at the bottom, greyed out until the introduction
     * is finished.
     *
     * @param logic the rules and data of the match
     */
    public Game(Logic logic) {
        this.logic = logic;
        panel = new GamePanel(logic);
        panel.setListener(this);

        dealButton = new JButton("Play card");
        dealButton.addActionListener(new DealListener());
        dealButton.setEnabled(false);   // greyed out until the intro is over

        setTitle("War");
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        add(panel, BorderLayout.CENTER);
        add(dealButton, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /** Called at the start of a round: greys out the button during the animation. */
    @Override
    public void roundStarted() {
        dealButton.setEnabled(false);
    }

    /**
     * Called at the end of a round: enables the button again, or shows
     * "Player X wins!" on it if the match is over (rule R10).
     */
    @Override
    public void roundFinished() {
        if (logic.matchend) {
            dealButton.setText("Player " + logic.winner + " wins!");
        } else {
            dealButton.setEnabled(true);
        }
    }

    /** Called when the introduction is finished: enables the button. */
    @Override
    public void introFinished() {
        dealButton.setEnabled(true);
    }
}