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
    int c = 0;
    int tableWidth = 960;
    int tableHeight = 540;

    //Cards
    int cardWidth = 52;
    int cardHeight = 70;

    //Images
    Image backGroundImage;
    Image deckImage;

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

    //Deck
    int offsetX = -4;
    int offsetY = -12;
    int deckX = (tableWidth - cardWidth)/2 + offsetX;
    int deckY = 0;
    int velocityX;
    int velocityY = 20;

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

    public void makeFallingCardAnimation(){

    }

    public void move() {
        int deckYMax = (tableHeight - cardWidth)/2 + offsetY;
        // Corrects postion of falling card
        if (deckY >= deckYMax) {
            deckY = deckYMax;
            return;
        } else
            deckY += velocityY;
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        //Background
        g.drawImage(backGroundImage, 0, 0, tableWidth, tableHeight, null);
        g.drawImage(deckImage, deckX, deckY, cardWidth, cardHeight, null);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        move();
        repaint();// Automatically calls paintComponent
        System.out.println(c++);
    }

    @Override
    public void repaint() {
        if (deckImages == null)
            super.repaint();
        else  {
            for (int i = 0; i <= deckImages.size(); i++) {
                this.deckImage = deckImages.get(i);
                super.repaint();
            }
        }
    }
}
