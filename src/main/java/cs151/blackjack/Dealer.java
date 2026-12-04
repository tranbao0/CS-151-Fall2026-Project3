package cs151.blackjack;

// The dealer hits on soft 17 or lower and stands otherwise.
public class Dealer extends Participant implements AutoPlayer {
    public Dealer() {
        super("Dealer");
    }

    @Override
    public boolean shouldHit() {
        int value = getHand().getValue();
        return value < 17 || (value == 17 && getHand().isSoft());
    }
}
