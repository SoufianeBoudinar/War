import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import cards.Card;
import game.DiscardPile;
import game.EmptyHandException;

/**
 * Panel that draws the table, the piles and the cards, and animates
 * each round with a {@code javax.swing.Timer} (60 frames per second).
 * A round has three phases: FLY (cards fly to the table), WAIT (cards
 * stay on the table) and COLLECT (cards fly to the winner's discard pile).
 *
 * @author Soufiane Boudinar
 */
class GamePanel extends JPanel implements ActionListener {
    int tick = 1;
    int deckIndex = 0;
    int animationIndex = 0;
    boolean intro = true;
    boolean playing;
    int tableWidth = 960;
    int tableHeight = 540;

    //Cards
    int cardWidth = 52;
    int cardHeight = 70;

    //Images
    Image backGroundImage;
    ArrayList<Image> deckImages;
    ArrayList<Image> AnimationImages;
    HashMap<String, Image> cardImages = new HashMap<>();
    String[] deckStackImages = {
            "./assets/card-stack/deck_stack_01.png",
            "./assets/card-stack/deck_stack_02.png",
            "./assets/card-stack/deck_stack_03.png",
            "./assets/card-stack/deck_stack_04.png",
            "./assets/card-stack/deck_stack_05.png",
            "./assets/card-stack/deck_stack_06.png",
            "./assets/card-stack/deck_stack_07.png",
    };
    String[] animationImages = {
            "./assets/animation/tilt_0.png",
            "./assets/animation/tilt_L06.png",
            "./assets/animation/tilt_L12.png",
            "./assets/animation/tilt_L18.png",
            "./assets/animation/tilt_L24.png",
            "./assets/animation/tilt_L30.png",
            "./assets/animation/tilt_R06.png",
            "./assets/animation/tilt_R12.png",
            "./assets/animation/tilt_R18.png",
            "./assets/animation/tilt_R24.png",
            "./assets/animation/tilt_R30.png",
    };


    int offsetX = -4;
    int offsetY = -12;

    //Falling cards
    int fallingCardX = (tableWidth - cardWidth) / 2 + offsetX;
    int fallingCardY = 0;
    int velocityX;
    int velocityY = 55;

    //Deck
    int deckX = (tableWidth - cardWidth) / 2 + offsetX;
    int deckY = (tableHeight - cardWidth) / 2 + offsetY;

    //Layout
    int hand1X = deckX, hand1Y = 410;
    int pile1X = 600, pile1Y = 410;
    int hand2X = deckX, hand2Y = 60;
    int pile2X = 600, pile2Y = 60;
    int table1X = 400, table2X = 508, tableY = 235;

    //Round animation
    boolean animating = false;
    int phase = 0;                  // which part of the animation is running
    final int FLY = 1;              // cards fly from the hands to the table
    final int WAIT = 2;             // cards rest on the table
    final int COLLECT = 3;          // cards fly to the winner's pile
    int animTick = 0;
    final int ANIM_TICKS = 30;      // length of each flight (20 ticks = 1/3 second)
    final int WAIT_TICKS = 50;      // length of the rest (30 ticks = 1/2 second)
    int roundWinner = 0;            // 1 or 2, decided at the end of the wait

    //Deck loop
    Timer gameLoop;
    Logic logic;
    RoundListener listener;

    /**
     * Creates the panel: loads the background, the deck stack images, the
     * falling card animation and the 54 card images from the classpath,
     * then starts the 60 frames per second timer.
     *
     * @param logic the rules and data of the match to display
     */
    public GamePanel(Logic logic) {
        this.logic = logic;
        setPreferredSize(new Dimension(tableWidth, tableHeight));

        //Load background image
        backGroundImage = new ImageIcon(getClass().getResource("./assets/table.png")).getImage();

        //Load deck images
        deckImages = new ArrayList<>();
        for (int i = 0; i < deckStackImages.length; i++) {
            deckImages.add(new ImageIcon(getClass().getResource(deckStackImages[i])).getImage());
        }

        //Load falling cards images
        AnimationImages = new ArrayList<>();
        for (int i = 0; i < animationImages.length; i++) {
            AnimationImages.add(new ImageIcon(getClass().getResource(animationImages[i])).getImage());
        }

        //Load card images (4 suits x 13 ranks + 2 jokers = 54)
        String[] suitLetters = {"c", "d", "h", "s"};
        String[] ranks = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "j", "q", "k", "a"};
        for (int i = 0; i < suitLetters.length; i++) {
            for (int j = 0; j < ranks.length; j++) {
                String name = suitLetters[i] + ranks[j];
                cardImages.put(name, new ImageIcon(getClass().getResource("./assets/cards/" + name + ".png")).getImage());
            }
        }
        cardImages.put("j1", new ImageIcon(getClass().getResource("./assets/cards/j1.png")).getImage());
        cardImages.put("j2", new ImageIcon(getClass().getResource("./assets/cards/j2.png")).getImage());
        cardImages.put("back", new ImageIcon(getClass().getResource("./assets/cards/back.png")).getImage());

        //Game loop
        gameLoop = new Timer(1000 / 60, this);
        gameLoop.start();
    }

    // Overridden methods
    /**
     * Draws the introduction or the game, depending on the current state.
     *
     * @param g the graphics context
     */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (intro)
            drawIntro(g);
        if (playing)
            drawPlaying(g);
    }

    /**
     * Called by the timer on every tick: updates the positions, asks for a
     * redraw and increases the tick counter.
     *
     * @param e the timer event
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (intro)
            moveIntro();
        if (playing)
            movePlaying();
        repaint();
        tick();
    }

    // Custom methods
    /** Moves the falling card of the introduction down, and restarts it at the top. */
    public void moveIntro() {
        int fallingCardYMax = (tableHeight - cardHeight) / 2 - offsetY - cardHeight;
        // Corrects postion of falling card
        if (fallingCardY >= fallingCardYMax) {
            fallingCardY = 0;
        } else
            fallingCardY += velocityY;
    }

    /** Moves the cards of the current round, if an animation is running. */
    public void movePlaying() {
        if (animating)
            moveRound();
    }

    /**
     * Draws the introduction: the deck that grows and the falling card.
     * When the deck is full, it starts the game and calls
     * {@code introFinished()} on the listener.
     *
     * @param g the graphics context
     */
    public void drawIntro(Graphics g) {
        //Background
        g.drawImage(backGroundImage, 0, 0, tableWidth, tableHeight, null);

        //Deck
        updateDeckIntro(g);

        //Falling cards
        updateFallingCard(g);

        if (deckIndex == 6) {
            intro = false;
            playing = true;
            if (listener != null) listener.introFinished();
        }
    }

    /**
     * Draws the game: the background, the two hands, the two discard piles
     * and the cards on the table.
     *
     * @param g the graphics context
     */
    public void drawPlaying(Graphics g) {
        //Background
        g.drawImage(backGroundImage, 0, 0, tableWidth, tableHeight, null);

        //Hands and discard piles
        drawStack(g, logic.hand1.handSize(), hand1X, hand1Y);
        drawPile(g, logic.discardPile1, pile1X, pile1Y);
        drawStack(g, logic.hand2.handSize(), hand2X, hand2Y);
        drawPile(g, logic.discardPile2, pile2X, pile2Y);

        //Cards on the table
        drawTable(g);
    }

    /**
            * Draws the deck image of the introduction. The deck grows one level
     * every half second.
     *
             * @param g the graphics context
     */
    public void updateDeckIntro(Graphics g) {
        if (tick % 30 == 0) {
            if (deckIndex < 6) {
                deckIndex++;
            }
        }
        g.drawImage(deckImages.get(deckIndex), deckX, deckY, cardWidth, cardHeight, null);
    }

    /**
     * Draws the falling card of the introduction and changes its image
     * every 4 ticks.
     *
     * @param g the graphics context
     */
    public void updateFallingCard(Graphics g) {
        if (tick % 4 == 0) {
            animationIndex++;
            if (animationIndex > 9) animationIndex = 0;
        }
        g.drawImage(AnimationImages.get(animationIndex), fallingCardX, fallingCardY, cardWidth, cardHeight, null);
    }


    /** Increases the tick counter, which goes back to 1 after 60 ticks. */
    public void tick() {
        tick++;
        if (tick > 60) tick = 1;
    }

    /**
     * Turns a number of cards into the number of the stack image to draw.
     *
     * @param count the number of cards (0 to 54)
     * @return the image index from 0 to 6, or -1 if there is no card
     */
    public int stackIndex(int count) {
        if (count == 0) return -1;
        return (count - 1) * 7 / 54;
    }

    /**
     * Draws a face-down stack whose height matches the number of cards.
     * Draws nothing if the count is 0.
     *
     * @param g     the graphics context
     * @param count the number of cards in the stack
     * @param x     the x position of the stack
     * @param y     the y position of the stack
     */
    public void drawStack(Graphics g, int count, int x, int y) {
        int index = stackIndex(count);
        if (index >= 0) {
            g.drawImage(deckImages.get(index), x, y, cardWidth, cardHeight, null);
        }
    }

    /**
     * Draws a discard pile: the stack image with the last card won face up
     * on top. Draws nothing if the pile is empty.
     *
     * @param g    the graphics context
     * @param pile the discard pile to draw
     * @param x    the x position of the pile
     * @param y    the y position of the pile
     */
    public void drawPile(Graphics g, DiscardPile pile, int x, int y) {
        Card top = pile.topCard();
        if (top == null) return;   // empty pile: draw nothing

        // 1. The stack picture
        int k = stackIndex(pile.discardSize());
        g.drawImage(deckImages.get(k), x, y, cardWidth, cardHeight, null);

        // 2. The face-up card, placed on the stack's own top card
        // The stack picture is 38x48 and its top card is 32x42,
        int cardX = x + (6 - k) * cardWidth / 38;
        int cardY = y + (6 - k) * cardHeight / 48;
        g.drawImage(cardImages.get(top.getImageName()), cardX, cardY,
                32 * cardWidth / 38, 42 * cardHeight / 48, null);
    }


    /** Starts a round when the player clicks the button. The click is
     * ignored during the introduction, during an animation and after the
     * end of the match. If an {@code EmptyHandException} is caught, the
     * winner of the match is decided and the window is informed.
     */
    public void startRound() {
        if (intro || animating || logic.matchend) return;

        try {
            if (!logic.playCards()) {   // nobody could play: the game is over
                if (logic.matchend)
                    System.out.println("Winner: Player " + logic.winner);
                if (listener != null) listener.roundFinished();
                return;
            }
        } catch (EmptyHandException e) {
            // A player had no cards: print the message and end the match
            System.out.println(e.getMessage());
            logic.decideWinner();
            if (listener != null) listener.roundFinished();
            return;
        }

        animating = true;
        phase = FLY;
        animTick = 0;
        if (listener != null) listener.roundStarted();
    }

    /**
     * Advances the animation of a round by one tick. The round has three
     * phases: FLY (cards go to the table), WAIT (cards stay) and COLLECT
     * (cards go to the winner's pile). Face-down war cards and ties end
     * the round without the COLLECT phase.
     */
    public void moveRound() {
        animTick++;

        if (phase == FLY && animTick >= ANIM_TICKS) {
            if (logic.warStep >= 1 && logic.warStep <= 3) {
                finishRound();   // face-down cards: they just stay on the table
            } else {
                phase = WAIT;
                animTick = 0;
            }
        } else if (phase == WAIT && animTick >= WAIT_TICKS) {
            roundWinner = logic.table.tableResult();
            if (roundWinner == 0) {
                finishRound();   // tie: war starts on the next click
            } else {
                phase = COLLECT;
                animTick = 0;
            }
        } else if (phase == COLLECT && animTick >= ANIM_TICKS) {
            finishRound();
        }
    }

    /**
     * Computes a position between a start and an end, depending on the
     * progress of the current flight.
     *
     * @param start the position at the beginning of the flight
     * @param end   the position at the end of the flight
     * @return the position for the current tick
     */
    public int between(int start, int end) {
        return start + (end - start) * animTick / ANIM_TICKS;
    }

    /**
     * Ends the animation: calls {@code finishStep()} so the game really
     * moves the cards, then informs the window with {@code roundFinished()}.
     */
    public void finishRound() {
        logic.finishStep();
        animating = false;
        phase = 0;
        if (logic.matchend)
            System.out.println("Winner: Player " + logic.winner);
        if (listener != null) listener.roundFinished();
    }

    /**
     * Draws one card face up.
     *
     * @param g    the graphics context
     * @param card the card to draw
     * @param x    the x position
     * @param y    the y position
     */
    public void drawCard(Graphics g, Card card, int x, int y) {
        g.drawImage(cardImages.get(card.getImageName()), x, y, cardWidth, cardHeight, null);
    }

    /**
     * Sets the object informed of the progress of the rounds.
     *
     * @param listener the listener, usually the {@code Game} window
     */
    public void setListener(RoundListener listener) {
        this.listener = listener;
    }

    /**
     * Gives the image of a card on the table. In a war, the pairs 0, 4, 8...
     * are face up and all the other pairs are face down.
     *
     * @param index the position of the card on the table
     * @return the card image, or the back image if the card is face down
     */
    public Image tableImage(int index) {
        if ((index / 2) % 4 == 0)
            return cardImages.get(logic.table.cardAt(index).getImageName());
        return cardImages.get("back");
    }

    /**
     * Draws all the cards of the table, one pair per row. The newest pair
     * flies from the hands during FLY, and all the cards fly to the
     * winner's pile during COLLECT.
     *
     * @param g the graphics context
     */
    public void drawTable(Graphics g) {
        int pairs = logic.table.tableSize() / 2;
        for (int p = 0; p < pairs; p++) {
            int y = tableY + Math.min(p, 12) * 8;   // each pair a bit lower than the one before
            int x1 = table1X;
            int y1 = y;
            int x2 = table2X;
            int y2 = y;

            if (animating && phase == FLY && p == pairs - 1) {
                // the newest pair flies in from the hands
                x1 = between(hand1X, table1X);
                y1 = between(hand1Y, y);
                x2 = between(hand2X, table2X);
                y2 = between(hand2Y, y);
            } else if (animating && phase == COLLECT) {
                // all the cards fly to the winner's pile
                int pileX = pile1X;
                int pileY = pile1Y;
                if (roundWinner == 2) {
                    pileX = pile2X;
                    pileY = pile2Y;
                }
                x1 = between(table1X, pileX);
                y1 = between(y, pileY);
                x2 = between(table2X, pileX);
                y2 = between(y, pileY);
            }

            g.drawImage(tableImage(2 * p), x1, y1, cardWidth, cardHeight, null);
            g.drawImage(tableImage(2 * p + 1), x2, y2, cardWidth, cardHeight, null);
        }
    }
}
