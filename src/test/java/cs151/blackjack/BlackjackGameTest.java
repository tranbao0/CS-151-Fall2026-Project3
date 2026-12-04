package cs151.blackjack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class BlackjackGameTest {
    // A deck with known cards. Cards are drawn from the end, so the list is reversed here.
    private static Deck stackedDeck(String... drawOrder) {
        List<Card> cards = new ArrayList<>();
        for (int i = drawOrder.length - 1; i >= 0; i--) {
            cards.add(Card.fromCode(drawOrder[i]));
        }
        return new Deck(cards);
    }

    private static BlackjackGame gameWithDeck(Deck deck) {
        return new BlackjackGame(deck, new Player("You", 1000),
                BlackjackGame.makeBot1(1000), BlackjackGame.makeBot2(1000), new Dealer(),
                GamePhase.BETTING, 0);
    }

    @Test
    void newGameStartsWithBetting() {
        BlackjackGame game = new BlackjackGame();
        assertEquals(GamePhase.BETTING, game.getPhase());
        for (Player player : game.getPlayers()) {
            assertEquals(BlackjackGame.STARTING_MONEY, player.getMoney());
        }
    }

    @Test
    void bettingDealsTwoCardsToEveryone() {
        BlackjackGame game = new BlackjackGame();
        game.placeBet(50);
        for (Player player : game.getPlayers()) {
            assertEquals(2, player.getHand().size());
        }
        assertEquals(2, game.getDealer().getHand().size());
        assertTrue(game.isDealerCardHidden());
    }

    @Test
    void cannotBetTwice() {
        BlackjackGame game = new BlackjackGame();
        game.placeBet(50);
        assertThrows(IllegalStateException.class, () -> game.placeBet(50));
    }

    @Test
    void turnsGoHumanThenBotsThenDealerThenPayout() {
        // Deal order per pass: You, Bot 1, Bot 2, Dealer.
        Deck deck = stackedDeck(
                "10S", "10H", "10D", "10C",
                "9S", "8H", "9D", "7C");
        BlackjackGame game = gameWithDeck(deck);
        game.placeBet(100);

        assertTrue(game.isHumanTurn());
        game.stand();
        assertEquals(1, game.getTurn());
        game.playAutoTurn(); // Bot 1 has 18 and stands
        assertEquals(2, game.getTurn());
        game.playAutoTurn(); // Bot 2 has 19 and stands
        assertEquals(BlackjackGame.DEALER_TURN, game.getTurn());
        game.playAutoTurn(); // Dealer has 17 and stands

        assertEquals(GamePhase.ROUND_OVER, game.getPhase());
        assertEquals(1100, game.getHuman().getMoney()); // 19 beats 17
        assertEquals(1025, game.getPlayers().get(1).getMoney()); // 18 beats 17
        assertEquals(1050, game.getPlayers().get(2).getMoney()); // 19 beats 17
    }

    @Test
    void bustingLosesTheBet() {
        Deck deck = stackedDeck(
                "10S", "10H", "10D", "10C",
                "6S", "8H", "9D", "7C",
                "KS");
        BlackjackGame game = gameWithDeck(deck);
        game.placeBet(100);
        game.hit(); // 10 + 6 + K = 26
        assertEquals(1, game.getTurn());
        while (game.isAutoTurn()) {
            game.playAutoTurn();
        }
        assertEquals(900, game.getHuman().getMoney());
    }

    @Test
    void nextRoundKeepsMoneyAndRefillsDeck() {
        BlackjackGame game = new BlackjackGame();
        game.placeBet(100);
        game.stand();
        while (game.isAutoTurn()) {
            game.playAutoTurn();
        }
        int money = game.getHuman().getMoney();
        game.startNextRound();
        assertEquals(GamePhase.BETTING, game.getPhase());
        assertEquals(money, game.getHuman().getMoney());
        assertEquals(0, game.getHuman().getHand().size());
        assertEquals(52, game.getDeck().size());
    }

    @Test
    void losingAllMoneyEndsTheGame() {
        Deck deck = stackedDeck(
                "10S", "10H", "10D", "10C",
                "6S", "8H", "9D", "7C",
                "KS");
        BlackjackGame game = new BlackjackGame(deck, new Player("You", 100),
                BlackjackGame.makeBot1(1000), BlackjackGame.makeBot2(1000), new Dealer(),
                GamePhase.BETTING, 0);
        game.placeBet(100);
        game.hit();
        while (game.isAutoTurn()) {
            game.playAutoTurn();
        }
        assertEquals(GamePhase.GAME_OVER, game.getPhase());
    }
}
