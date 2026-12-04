package cs151.blackjack;

// Base class for everyone at the table: the players and the dealer all have a name and a hand.
public abstract class Participant {
    private final String name;
    private final Hand hand = new Hand();

    protected Participant(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public Hand getHand() {
        return hand;
    }

    public void takeCard(Card card) {
        hand.add(card);
    }

    public void clearHand() {
        hand.clear();
    }
}
