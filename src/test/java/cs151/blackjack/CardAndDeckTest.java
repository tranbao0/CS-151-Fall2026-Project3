package cs151.blackjack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

class CardAndDeckTest {
    @Test
    void cardCodesGoBothWays() {
        for (String code : List.of("AS", "10H", "QD", "7C")) {
            assertEquals(code, Card.fromCode(code).toCode());
        }
        assertThrows(IllegalArgumentException.class, () -> Card.fromCode("ZZ"));
    }

    @Test
    void newDeckHas52DifferentCards() {
        Deck deck = new Deck();
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 52; i++) {
            seen.add(deck.draw().toCode());
        }
        assertEquals(52, seen.size());
        assertEquals(0, deck.size());
    }

    @Test
    void resetPutsEveryCardBack() {
        Deck deck = new Deck();
        deck.draw();
        deck.draw();
        deck.reset();
        assertEquals(52, deck.size());
    }

    @Test
    void savedDeckDrawsFromTheEnd() {
        Deck deck = new Deck(List.of(Card.fromCode("2S"), Card.fromCode("KH")));
        assertEquals("KH", deck.draw().toCode());
        assertEquals("2S", deck.draw().toCode());
    }
}
