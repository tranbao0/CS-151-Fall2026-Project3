package cs151.blackjack;

// One playing card. A card never changes after it is made.
public final class Card {
    private final Rank rank;
    private final Suit suit;

    public Card(Rank rank, Suit suit) {
        this.rank = rank;
        this.suit = suit;
    }

    public Rank getRank() {
        return rank;
    }

    public Suit getSuit() {
        return suit;
    }

    public int getValue() {
        return rank.getValue();
    }

    // Short code used in save strings, for example "10H" or "QS".
    public String toCode() {
        return rank.getLabel() + suit.getCode();
    }

    public static Card fromCode(String code) {
        if (code == null || code.length() < 2) {
            throw new IllegalArgumentException("Bad card code: " + code);
        }
        Rank rank = Rank.fromLabel(code.substring(0, code.length() - 1));
        Suit suit = Suit.fromCode(code.charAt(code.length() - 1));
        return new Card(rank, suit);
    }

    // Text shown on screen, for example "Q♠".
    @Override
    public String toString() {
        return rank.getLabel() + suit.getSymbol();
    }
}
