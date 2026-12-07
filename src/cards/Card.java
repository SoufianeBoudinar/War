package cards;

/**
 * Base class of all playing cards. A card has a suit, a color and a rank.
 * The rank is computed by each subclass and is used to compare cards
 * (from 1 for the 2 up to 14 for the joker).
 *
 * @author Soufiane Boudinar
 */

public class Card {

    protected static final String[] suits = {"Hearts", "Diamonds", "Spades", "Clubs","Joker", "Colored Joker"};
    protected static final String[] colors = {"Red", "Black"};
    protected String suit;
    protected String color;
    protected int rank;

    protected String type;
    protected static int count = 0;
    protected int id;

    public Card() {}

    public Card(int sindex) {
        this.suit = suits[sindex];

        //Assign color based on suit
        if (suit.contentEquals("Hearts") || suit.contentEquals("Diamonds")) {
            this.color = colors[0];
        } else {
            this.color = colors[1];
        }
    }

    /**
     * Returns the rank of this card, used to decide which card wins a round.
     * Two cards with the same rank start a war.
     *
     * @return the rank, from 1 (the 2) to 14 (the joker)
     */
    public int getRank () {
        return rank;
    }

    /**
     * Returns the name of this card, used to load in the image of the card.
     *
     * @return the name
     */
    public String getImageName() {
        String letter = "";
        switch (suit) {
            case "Hearts" -> letter = "h";
            case "Diamonds" -> letter = "d";
            case "Spades" -> letter = "s";
            case "Clubs" -> letter = "c";
            case "Colored Joker" -> { return "j1"; }
            case "Joker" -> { return "j2"; }
        }
        return letter + type.toLowerCase();
    }

    public void displayCard() {
        String symbol = "";
        String red;
        String black;
        String end = "  \u001B[0m\n";
        String heart = "\u2665";
        String diamond = "\u2666";
        String spade = "\u2660";
        String club = "\u2663";

        if (type.contentEquals("10")){
            red = "\u001B[48;5;15;38;5;160m ";
            black = "\u001B[48;5;15;38;5;16m ";
        }
        else {
            red = "\u001B[48;5;15;38;5;160m  ";
            black = "\u001B[48;5;15;38;5;16m  ";
        }

        switch (suit){
            case "Hearts" ->  symbol = red + type + heart + end;
            case "Diamonds" -> symbol = red + type + diamond + end;
            case "Spades" -> symbol = black + type + spade + end;
            case "Clubs" -> symbol = black + type + club + end;
            case "Joker" -> symbol = black + type + " " + end;
            case "Colored Joker" -> symbol = red + type + " " + end;
        }
        System.out.println(symbol);
    };
    // Use this to see color intensity in your terminal
    // for i in {0..255}; do printf "\x1b[48;5;${i}m %3d \x1b[0m" "$i"; if [ $((($i + 1) % 16)) -eq 0 ]; then echo; if done
}
