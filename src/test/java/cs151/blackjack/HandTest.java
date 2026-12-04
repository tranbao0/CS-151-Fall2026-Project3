package cs151.blackjack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HandTest {
    private static Hand handOf(String... codes) {
        Hand hand = new Hand();
        for (String code : codes) {
            hand.add(Card.fromCode(code));
        }
        return hand;
    }

    @Test
    void addsCardValues() {
        assertEquals(19, handOf("10H", "9S").getValue());
        assertEquals(20, handOf("KH", "QS").getValue());
    }

    @Test
    void aceCountsAsElevenOrOne() {
        assertEquals(21, handOf("AS", "KD").getValue());
        assertEquals(12, handOf("AS", "AD").getValue());
        assertEquals(13, handOf("AS", "5D", "7C").getValue());
    }

    @Test
    void knowsSoftHands() {
        assertTrue(handOf("AS", "6D").isSoft());
        assertFalse(handOf("AS", "6D", "KC").isSoft());
        assertFalse(handOf("10S", "7D").isSoft());
    }

    @Test
    void knowsBust() {
        assertTrue(handOf("10S", "9D", "5C").isBust());
        assertFalse(handOf("10S", "AD").isBust());
    }
}
