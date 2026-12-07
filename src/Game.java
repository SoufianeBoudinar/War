import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Game extends JFrame implements RoundListener {
    GamePanel panel;
    JButton dealButton;
    Logic logic;

    // Inner class: reacts to a click on the button.
    // It is a member (non-static) inner class, so it can use the panel of the outer Game.
    class DealListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            panel.startRound();
        }
    }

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

    @Override
    public void roundStarted() {
        dealButton.setEnabled(false);
    }

    @Override
    public void roundFinished() {
        if (logic.matchend) {
            dealButton.setText("Player " + logic.winner + " wins!");
        } else {
            dealButton.setEnabled(true);
        }
    }

    @Override
    public void introFinished() {
        dealButton.setEnabled(true);
    }
}