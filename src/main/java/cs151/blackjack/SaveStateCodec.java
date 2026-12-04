package cs151.blackjack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cs151.utils.TextCipher;
import cs151.utils.UnreadableTextException;

/*
Turns a game into a save string and back. Before encryption the text looks like:

    phase=PLAYER_TURNS
    turn=1
    deck=4H,QS,...
    you=950|50|AS,7D
    bot1=1000|25|10C,9H
    bot2=1000|50|2S,KD
    dealer=JH,6C

Player lines are money|bet|cards. The text is then encrypted with the team's shared cipher,
so nobody can read the cards from the save string.
*/
public final class SaveStateCodec {
    private static final TextCipher CIPHER = new TextCipher("blackjack-save");

    private SaveStateCodec() {
    }

    public static String encode(BlackjackGame game) {
        List<Player> players = game.getPlayers();
        String text = "phase=" + game.getPhase() + "\n"
                + "turn=" + game.getTurn() + "\n"
                + "deck=" + cardsToText(game.getDeck().getCards()) + "\n"
                + "you=" + playerToText(players.get(0)) + "\n"
                + "bot1=" + playerToText(players.get(1)) + "\n"
                + "bot2=" + playerToText(players.get(2)) + "\n"
                + "dealer=" + cardsToText(game.getDealer().getHand().getCards()) + "\n";
        return CIPHER.encrypt(text);
    }

    public static BlackjackGame decode(String saveString) throws InvalidSaveException {
        try {
            Map<String, String> values = readLines(CIPHER.decrypt(saveString.trim()));
            GamePhase phase = GamePhase.valueOf(values.get("phase"));
            int turn = Integer.parseInt(values.get("turn"));
            if (turn < 0 || turn > BlackjackGame.DEALER_TURN) {
                throw new InvalidSaveException();
            }
            Deck deck = new Deck(textToCards(values.get("deck")));

            String[] you = values.get("you").split("\\|", -1);
            String[] first = values.get("bot1").split("\\|", -1);
            String[] second = values.get("bot2").split("\\|", -1);
            Player human = new Player("You", Integer.parseInt(you[0]));
            ComputerPlayer bot1 = BlackjackGame.makeBot1(Integer.parseInt(first[0]));
            ComputerPlayer bot2 = BlackjackGame.makeBot2(Integer.parseInt(second[0]));
            restoreBetAndCards(human, you);
            restoreBetAndCards(bot1, first);
            restoreBetAndCards(bot2, second);

            Dealer dealer = new Dealer();
            for (Card card : textToCards(values.get("dealer"))) {
                dealer.takeCard(card);
            }
            return new BlackjackGame(deck, human, bot1, bot2, dealer, phase, turn);
        } catch (UnreadableTextException | RuntimeException exception) {
            throw new InvalidSaveException(exception);
        }
    }

    // ---------- Helpers ----------

    private static String playerToText(Player player) {
        return player.getMoney() + "|" + player.getBet() + "|" + cardsToText(player.getHand().getCards());
    }

    // parts holds money, bet, cards. The money was already used to make the player.
    private static void restoreBetAndCards(Player player, String[] parts) {
        int bet = Integer.parseInt(parts[1]);
        if (bet > 0) {
            player.placeBet(bet);
        }
        for (Card card : textToCards(parts[2])) {
            player.takeCard(card);
        }
    }

    private static String cardsToText(List<Card> cards) {
        List<String> codes = new ArrayList<>();
        for (Card card : cards) {
            codes.add(card.toCode());
        }
        return String.join(",", codes);
    }

    private static List<Card> textToCards(String text) {
        List<Card> cards = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return cards;
        }
        for (String code : text.split(",")) {
            cards.add(Card.fromCode(code));
        }
        return cards;
    }

    private static Map<String, String> readLines(String text) {
        Map<String, String> values = new HashMap<>();
        for (String line : text.split("\n")) {
            int equals = line.indexOf('=');
            if (equals > 0) {
                values.put(line.substring(0, equals), line.substring(equals + 1));
            }
        }
        return values;
    }
}
