package cs151.blackjack;

import java.util.ArrayList;
import java.util.List;

/*
Runs the rules of Blackjack. This class has no JavaFX code: the screen asks it what to show
and calls its methods when the player clicks a button.

Turn order: You (turn 0) -> Bot 1 (turn 1) -> Bot 2 (turn 2) -> Dealer (turn 3).
*/
public final class BlackjackGame {
    public static final int STARTING_MONEY = 1000;
    public static final int DEALER_TURN = 3;

    private final Deck deck;
    private final Player human;
    private final ComputerPlayer bot1;
    private final ComputerPlayer bot2;
    private final Dealer dealer;
    private GamePhase phase;
    private int turn;
    private String status;

    // A brand new game: everyone starts with the same money.
    public BlackjackGame() {
        this(new Deck(), new Player("You", STARTING_MONEY),
                makeBot1(STARTING_MONEY), makeBot2(STARTING_MONEY), new Dealer(),
                GamePhase.BETTING, 0);
        status = "Place your bet to start the round.";
    }

    // Rebuilds a game from saved pieces. Used by SaveStateCodec.
    BlackjackGame(Deck deck, Player human, ComputerPlayer bot1, ComputerPlayer bot2,
                  Dealer dealer, GamePhase phase, int turn) {
        this.deck = deck;
        this.human = human;
        this.bot1 = bot1;
        this.bot2 = bot2;
        this.dealer = dealer;
        this.phase = phase;
        this.turn = turn;
        this.status = "Game loaded. " + describeTurn();
    }

    // Bot 1 is careful (hits below 15); Bot 2 is bolder (hits below 17) and bets more.
    static ComputerPlayer makeBot1(int money) {
        return new ComputerPlayer("Bot 1", money, 15, 25);
    }

    static ComputerPlayer makeBot2(int money) {
        return new ComputerPlayer("Bot 2", money, 17, 50);
    }

    // ---------- Actions ----------

    // Starts a round: everyone bets, then everyone gets two cards.
    public void placeBet(int amount) {
        if (phase != GamePhase.BETTING) {
            throw new IllegalStateException("You can only bet before a round starts.");
        }
        human.placeBet(amount);
        for (ComputerPlayer bot : List.of(bot1, bot2)) {
            int botBet = bot.chooseBet();
            if (botBet > 0) {
                bot.placeBet(botBet);
            }
        }
        dealStartingCards();
        phase = GamePhase.PLAYER_TURNS;
        turn = 0;
        status = "You bet $" + amount + ". Hit or stand?";
        if (human.getHand().getValue() == 21) {
            status = "Blackjack! You stand on 21.";
            nextTurn();
        }
    }

    public void hit() {
        if (!isHumanTurn()) {
            return;
        }
        human.takeCard(deck.draw());
        int value = human.getHand().getValue();
        if (human.getHand().isBust()) {
            status = "You bust with " + value + "!";
            nextTurn();
        } else if (value == 21) {
            status = "You have 21 and stand.";
            nextTurn();
        } else {
            status = "You hit and have " + value + ".";
        }
    }

    public void stand() {
        if (!isHumanTurn()) {
            return;
        }
        status = "You stand on " + human.getHand().getValue() + ".";
        nextTurn();
    }

    // Makes one move for the bot or dealer whose turn it is. The screen calls this on a timer.
    public void playAutoTurn() {
        if (!isAutoTurn()) {
            return;
        }
        Participant current = getCurrentParticipant();
        AutoPlayer auto = (AutoPlayer) current;
        Hand hand = current.getHand();
        if (auto.shouldHit()) {
            current.takeCard(deck.draw());
            if (hand.isBust()) {
                status = current.getName() + " hits and busts with " + hand.getValue() + "!";
                nextTurn();
            } else {
                status = current.getName() + " hits and has " + hand.getValue() + ".";
            }
        } else {
            status = current.getName() + " stands on " + hand.getValue() + ".";
            nextTurn();
        }
    }

    // Shuffles every card back into the deck and goes back to betting. Money carries over.
    public void startNextRound() {
        if (phase != GamePhase.ROUND_OVER) {
            return;
        }
        for (Participant person : getEveryone()) {
            person.clearHand();
        }
        deck.reset();
        phase = GamePhase.BETTING;
        turn = 0;
        status = "New round. Place your bet.";
    }

    // ---------- Questions the screen asks ----------

    public Player getHuman() {
        return human;
    }

    public Dealer getDealer() {
        return dealer;
    }

    // The three betting players, in turn order.
    public List<Player> getPlayers() {
        return List.of(human, bot1, bot2);
    }

    public GamePhase getPhase() {
        return phase;
    }

    public int getTurn() {
        return turn;
    }

    public String getStatus() {
        return status;
    }

    public boolean isHumanTurn() {
        return phase == GamePhase.PLAYER_TURNS && turn == 0;
    }

    public boolean isAutoTurn() {
        return phase == GamePhase.PLAYER_TURNS && turn > 0;
    }

    // The dealer's second card stays face down until the dealer's turn.
    public boolean isDealerCardHidden() {
        return phase == GamePhase.PLAYER_TURNS && turn < DEALER_TURN;
    }

    public Participant getCurrentParticipant() {
        return turn == DEALER_TURN ? dealer : getPlayers().get(turn);
    }

    public String describeTurn() {
        switch (phase) {
            case BETTING:
                return "Your turn to bet.";
            case PLAYER_TURNS:
                return turn == 0 ? "Your turn." : getCurrentParticipant().getName() + "'s turn.";
            case ROUND_OVER:
                return "Round over.";
            default:
                return "Game over.";
        }
    }

    // Package-private so SaveStateCodec can save the remaining cards.
    Deck getDeck() {
        return deck;
    }

    // ---------- Steps used inside this class ----------

    private void dealStartingCards() {
        for (int i = 0; i < 2; i++) {
            for (Player player : getPlayers()) {
                if (player.isInRound()) {
                    player.takeCard(deck.draw());
                }
            }
            dealer.takeCard(deck.draw());
        }
    }

    // Moves to the next player still in the round, skipping bots that are out of money.
    private void nextTurn() {
        turn++;
        while (turn < DEALER_TURN && !getPlayers().get(turn).isInRound()) {
            turn++;
        }
        if (turn > DEALER_TURN) {
            settleRound();
        }
    }

    // Runs once the dealer is done: pays out every bet.
    private void settleRound() {
        int dealerValue = dealer.getHand().getValue();
        List<String> results = new ArrayList<>();
        results.add(dealer.getHand().isBust()
                ? "Dealer busts!" : "Dealer has " + dealerValue + ".");
        for (Player player : getPlayers()) {
            if (player.isInRound()) {
                results.add(settle(player, dealerValue));
            }
        }
        status = String.join("  ", results);
        turn = 0;
        if (human.isBroke()) {
            phase = GamePhase.GAME_OVER;
            status += "  You are out of money. Game over!";
        } else {
            phase = GamePhase.ROUND_OVER;
        }
    }

    private String settle(Player player, int dealerValue) {
        Hand hand = player.getHand();
        int bet = player.getBet();
        if (hand.isBust()) {
            player.loseBet();
            return player.getName() + verb(player, " lose", " loses") + " $" + bet + ".";
        }
        if (dealer.getHand().isBust() || hand.getValue() > dealerValue) {
            player.winBet();
            return player.getName() + verb(player, " win", " wins") + " $" + bet + ".";
        }
        if (hand.getValue() < dealerValue) {
            player.loseBet();
            return player.getName() + verb(player, " lose", " loses") + " $" + bet + ".";
        }
        player.pushBet();
        return player.getName() + verb(player, " tie", " ties") + " (bet returned).";
    }

    // "You win" but "Bot 1 wins".
    private String verb(Player player, String forHuman, String forBot) {
        return player == human ? forHuman : forBot;
    }

    private List<Participant> getEveryone() {
        return List.of(human, bot1, bot2, dealer);
    }
}
