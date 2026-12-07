package cards;

/**
 * Ace card. It beats every court card and has rank 13.
 *
 * @author Soufiane Boudinar
 */
public class Ace extends Card {

    public Ace(int sindex) {
        super(sindex);
        this.id = count + 1;
        this.suit = suits[sindex];
        this.rank = 13;
        this.type = "A";

        count++;
    }
}
