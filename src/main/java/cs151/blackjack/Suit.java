package cs151.blackjack;

// The four card suits. Each suit has a symbol for the screen and a one-letter code for save strings.
public enum Suit {
    SPADES("♠", 'S', false),
    HEARTS("♥", 'H', true),
    DIAMONDS("♦", 'D', true),
    CLUBS("♣", 'C', false);

    private final String symbol;
    private final char code;
    private final boolean red;

    Suit(String symbol, char code, boolean red) {
        this.symbol = symbol;
        this.code = code;
        this.red = red;
    }

    public String getSymbol() {
        return symbol;
    }

    public char getCode() {
        return code;
    }

    public boolean isRed() {
        return red;
    }

    public static Suit fromCode(char code) {
        for (Suit suit : values()) {
            if (suit.code == code) {
                return suit;
            }
        }
        throw new IllegalArgumentException("Unknown suit: " + code);
    }
}
