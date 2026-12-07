import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import cards.Card;
import game.DiscardPile;
import game.EmptyHandException;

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
    final int ANIM_TICKS = 6;      // length of each flight (20 ticks = 1/3 second)
    final int WAIT_TICKS = 6;      // length of the rest (30 ticks = 1/2 second)
    int roundWinner = 0;            // 1 or 2, decided at the end of the wait

    //Deck loop
    Timer gameLoop;
    Logic logic;
    RoundListener listener;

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
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (intro)
            drawIntro(g);
        if (playing)
            drawPlaying(g);
    }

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
    public void moveIntro() {
        int fallingCardYMax = (tableHeight - cardHeight) / 2 - offsetY - cardHeight;
        // Corrects postion of falling card
        if (fallingCardY >= fallingCardYMax) {
            fallingCardY = 0;
        } else
            fallingCardY += velocityY;
    }

    public void movePlaying() {
        if (animating)
            moveRound();
    }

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

    public void updateDeckIntro(Graphics g) {
        if (tick % 30 == 0) {
            if (deckIndex < 6) {
                deckIndex++;
            }
        }
        g.drawImage(deckImages.get(deckIndex), deckX, deckY, cardWidth, cardHeight, null);
    }

    public void updateFallingCard(Graphics g) {
        if (tick % 4 == 0) {
            animationIndex++;
            if (animationIndex > 9) animationIndex = 0;
        }
        g.drawImage(AnimationImages.get(animationIndex), fallingCardX, fallingCardY, cardWidth, cardHeight, null);
    }

    public void tick() {
        tick++;
        if (tick > 60) tick = 1;
    }

    // Turns a card count (0-54) into a stack image number (0-6), or -1 if empty
    public int stackIndex(int count) {
        if (count == 0) return -1;
        return (count - 1) * 7 / 54;
    }

    // Draws a stack picture that matches the number of cards
    public void drawStack(Graphics g, int count, int x, int y) {
        int index = stackIndex(count);
        if (index >= 0) {
            g.drawImage(deckImages.get(index), x, y, cardWidth, cardHeight, null);
        }
    }

    // Draws a discard pile: the stack (shows how many cards) with the top card face up on it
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

    // Called by the button: starts a round if the game is ready for one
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

    // Called on every tick while cards are flying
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

    // A position between start and end: animTick 0 gives start, ANIM_TICKS gives end
    public int between(int start, int end) {
        return start + (end - start) * animTick / ANIM_TICKS;
    }

    // The animation is over: now the game really moves the cards
    public void finishRound() {
        logic.finishStep();
        animating = false;
        phase = 0;
        if (logic.matchend)
            System.out.println("Winner: Player " + logic.winner);
        if (listener != null) listener.roundFinished();
    }

    // Draws one card face up
    public void drawCard(Graphics g, Card card, int x, int y) {
        g.drawImage(cardImages.get(card.getImageName()), x, y, cardWidth, cardHeight, null);
    }

    public void setListener(RoundListener listener) {
        this.listener = listener;
    }

    // The picture for the card at this position on the table
// Pairs 0, 4, 8... are face up, all the other pairs are face down
    public Image tableImage(int index) {
        if ((index / 2) % 4 == 0)
            return cardImages.get(logic.table.cardAt(index).getImageName());
        return cardImages.get("back");
    }

    // Draws every card on the table, one pair per row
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
