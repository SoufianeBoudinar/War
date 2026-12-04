import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.*;

public class Game extends JFrame{
    Panel panel;
    public Game() {
        int windowWidth = 960;
        int windowHeight = 540;
        panel = new Panel();

        setTitle("War");
        setSize(windowWidth, windowHeight);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        add(panel);
        pack();
        setVisible(true);
    }
}

class Panel extends JPanel implements ActionListener {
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
    int fallingCardX = (tableWidth - cardWidth)/2 + offsetX;
    int fallingCardY = 0;
    int velocityX;
    int velocityY = 55;

    //Deck
    int deckX = (tableWidth - cardWidth)/2 + offsetX;
    int deckY = (tableHeight - cardWidth)/2 + offsetY;


    //Deck loop
    Timer gameLoop;

    public Panel() {
        setPreferredSize(new Dimension(tableWidth, tableHeight));

        //Load background image
        backGroundImage = new ImageIcon(getClass().getResource("./assets/table.png")).getImage();

        //Load deck images
        deckImages = new ArrayList<>();
        for (int i = 0; i< deckStackImages.length; i++) {
            deckImages.add(new ImageIcon(getClass().getResource(deckStackImages[i])).getImage());
        }

        //Load falling cards images
        AnimationImages = new ArrayList<>();
        for (int i = 0; i < animationImages.length; i++) {
            AnimationImages.add(new ImageIcon(getClass().getResource(animationImages[i])).getImage());
        }

        gameLoop = new Timer(1000/60, this);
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
        repaint();// Automatically calls paintComponent
        tick();
    }

    // Custom methods
    public void moveIntro() {
        int fallingCardYMax = (tableHeight - cardHeight)/2 - offsetY - cardHeight;

        // Corrects postion of falling card
        if (fallingCardY >= fallingCardYMax) {
            fallingCardY = 0;
        } else
            fallingCardY += velocityY;

    }

    public void movePlaying(){}

    public void drawIntro(Graphics g) {
        //Background
        g.drawImage(backGroundImage, 0, 0, tableWidth, tableHeight, null);

        //Deck
        updateDeckIntro(g);

        //Falling cards
        updateFallingCard(g);
    }

    public void drawPlaying(Graphics g) {
        //Background
        g.drawImage(backGroundImage, 0, 0, tableWidth, tableHeight, null);

        //Deck
        g.drawImage(deckImages.get(6), deckX, deckY, cardWidth, cardHeight, null);
    }

    public void updateDeckIntro(Graphics g) {
        if (tick % 30 == 0) {
            if (deckIndex < 6) {
                intro = false;
                playing = true;
                deckIndex++;
            }
        }
        g.drawImage(deckImages.get(deckIndex), deckX, deckY, cardWidth, cardHeight, null);
    }

    public void updateFallingCard(Graphics g) {
        if (tick % 4 == 0) {
            animationIndex ++;
            if (animationIndex > 9) animationIndex = 0;
        }
        g.drawImage(AnimationImages.get(animationIndex), fallingCardX, fallingCardY, cardWidth, cardHeight, null);
    }

    public void tick() {
        tick ++;
        if (tick > 60) tick = 1;
    }

    public void introAnimation(){

    }
}
