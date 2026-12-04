package cs151.blackjack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// A deck of 52 cards. Cards are drawn from the end of the list.
public final class Deck {
    private final List<Card> cards = new ArrayList<>();

    // Makes a full, shuffled deck.
    public Deck() {
        reset();
    }

    // Makes a deck holding exactly these cards in this order (used when loading a save).
    public Deck(List<Card> cards) {
        this.cards.addAll(cards);
    }

    // Puts all 52 cards back and shuffles them.
    public void reset() {
        cards.clear();
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                cards.add(new Card(rank, suit));
            }
        }
        Collections.shuffle(cards);
    }

    public Card draw() {
        if (cards.isEmpty()) {
            reset();
        }
        return cards.remove(cards.size() - 1);
    }

    public int size() {
        return cards.size();
    }

    // A copy of the remaining cards, so callers cannot change the deck.
    public List<Card> getCards() {
        return new ArrayList<>(cards);
    }
}
