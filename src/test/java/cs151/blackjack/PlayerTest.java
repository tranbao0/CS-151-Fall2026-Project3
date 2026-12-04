package cs151.blackjack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PlayerTest {
    @Test
    void winningAndLosingChangesMoney() {
        Player player = new Player("You", 100);
        player.placeBet(30);
        player.winBet();
        assertEquals(130, player.getMoney());
        player.placeBet(50);
        player.loseBet();
        assertEquals(80, player.getMoney());
        player.placeBet(10);
        player.pushBet();
        assertEquals(80, player.getMoney());
        assertEquals(0, player.getBet());
    }

    @Test
    void cannotBetMoreThanYouHave() {
        Player player = new Player("You", 20);
        assertThrows(IllegalArgumentException.class, () -> player.placeBet(25));
        assertThrows(IllegalArgumentException.class, () -> player.placeBet(0));
    }

    @Test
    void botsUseTheirOwnThreshold() {
        ComputerPlayer careful = new ComputerPlayer("Bot", 100, 15, 25);
        careful.takeCard(Card.fromCode("10S"));
        careful.takeCard(Card.fromCode("4D"));
        assertTrue(careful.shouldHit());
        careful.takeCard(Card.fromCode("AC"));
        assertFalse(careful.shouldHit());
    }

    @Test
    void botBetsWhatItCanAfford() {
        assertEquals(25, new ComputerPlayer("Bot", 100, 15, 25).chooseBet());
        assertEquals(10, new ComputerPlayer("Bot", 10, 15, 25).chooseBet());
        assertEquals(0, new ComputerPlayer("Bot", 0, 15, 25).chooseBet());
    }

    @Test
    void dealerHitsOnSoft17AndStandsOnHard17() {
        Dealer soft = new Dealer();
        soft.takeCard(Card.fromCode("AS"));
        soft.takeCard(Card.fromCode("6D"));
        assertTrue(soft.shouldHit());

        Dealer hard = new Dealer();
        hard.takeCard(Card.fromCode("10S"));
        hard.takeCard(Card.fromCode("7D"));
        assertFalse(hard.shouldHit());

        Dealer low = new Dealer();
        low.takeCard(Card.fromCode("10S"));
        low.takeCard(Card.fromCode("6D"));
        assertTrue(low.shouldHit());
    }
}
