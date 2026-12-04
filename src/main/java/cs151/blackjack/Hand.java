package cs151.blackjack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// The cards one player or the dealer is holding.
public final class Hand {
    private final List<Card> cards = new ArrayList<>();

    public void add(Card card) {
        cards.add(card);
    }

    public void clear() {
        cards.clear();
    }

    public List<Card> getCards() {
        return Collections.unmodifiableList(cards);
    }

    public int size() {
        return cards.size();
    }

    // Best total: aces count as 11 unless that would bust, then they count as 1.
    public int getValue() {
        int total = 0;
        int aces = 0;
        for (Card card : cards) {
            total += card.getValue();
            if (card.getRank() == Rank.ACE) {
                aces++;
            }
        }
        while (total > 21 && aces > 0) {
            total -= 10;
            aces--;
        }
        return total;
    }

    // A soft hand has an ace that is still being counted as 11.
    public boolean isSoft() {
        int hardTotal = 0;
        boolean hasAce = false;
        for (Card card : cards) {
            if (card.getRank() == Rank.ACE) {
                hardTotal += 1;
                hasAce = true;
            } else {
                hardTotal += card.getValue();
            }
        }
        return hasAce && hardTotal + 10 <= 21;
    }

    public boolean isBust() {
        return getValue() > 21;
    }
}
