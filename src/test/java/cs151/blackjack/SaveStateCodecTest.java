package cs151.blackjack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class SaveStateCodecTest {
    private static String handCodes(Participant person) {
        StringBuilder text = new StringBuilder();
        for (Card card : person.getHand().getCards()) {
            text.append(card.toCode()).append(' ');
        }
        return text.toString();
    }

    @Test
    void loadingASaveRestoresTheExactGame() throws InvalidSaveException {
        BlackjackGame game = new BlackjackGame();
        game.placeBet(75);
        game.stand();
        game.playAutoTurn(); // the game is now in the middle of the bots' turns

        BlackjackGame loaded = SaveStateCodec.decode(SaveStateCodec.encode(game));

        assertEquals(game.getPhase(), loaded.getPhase());
        assertEquals(game.getTurn(), loaded.getTurn());
        for (int i = 0; i < 3; i++) {
            Player before = game.getPlayers().get(i);
            Player after = loaded.getPlayers().get(i);
            assertEquals(before.getMoney(), after.getMoney());
            assertEquals(before.getBet(), after.getBet());
            assertEquals(handCodes(before), handCodes(after));
        }
        assertEquals(handCodes(game.getDealer()), handCodes(loaded.getDealer()));
        assertEquals(game.getDeck().size(), loaded.getDeck().size());
        assertEquals(game.getDeck().draw().toCode(), loaded.getDeck().draw().toCode());
    }

    @Test
    void saveStringDoesNotShowTheCards() {
        BlackjackGame game = new BlackjackGame();
        game.placeBet(10);
        String save = SaveStateCodec.encode(game);
        assertFalse(save.contains("phase"));
        assertFalse(save.contains(game.getHuman().getHand().getCards().get(0).toCode() + ","));
    }

    @Test
    void rejectsGarbage() {
        assertThrows(InvalidSaveException.class, () -> SaveStateCodec.decode("hello"));
        assertThrows(InvalidSaveException.class, () -> SaveStateCodec.decode(""));
    }
}
