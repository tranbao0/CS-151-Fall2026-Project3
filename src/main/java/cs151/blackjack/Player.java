package cs151.blackjack;

// A player who bets money. The human is a Player; the bots are ComputerPlayers.
public class Player extends Participant {
    private int money;
    private int bet;

    public Player(String name, int money) {
        super(name);
        this.money = money;
    }

    public int getMoney() {
        return money;
    }

    public int getBet() {
        return bet;
    }

    // A player is in the round only if they placed a bet.
    public boolean isInRound() {
        return bet > 0;
    }

    public void placeBet(int amount) {
        if (amount <= 0 || amount > money) {
            throw new IllegalArgumentException("Bet must be between 1 and " + money + ".");
        }
        bet = amount;
    }

    // Winners are paid an amount equal to their bet.
    public void winBet() {
        money += bet;
        bet = 0;
    }

    public void loseBet() {
        money -= bet;
        bet = 0;
    }

    // A tie (push): the player keeps their money.
    public void pushBet() {
        bet = 0;
    }

    public boolean isBroke() {
        return money <= 0;
    }
}
