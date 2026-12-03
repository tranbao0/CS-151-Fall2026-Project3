package cs151.blackjack;

// A bot player. It hits while its hand is below its own threshold, and always bets the same amount.
public class ComputerPlayer extends Player implements AutoPlayer {
    private final int hitBelow;
    private final int usualBet;

    public ComputerPlayer(String name, int money, int hitBelow, int usualBet) {
        super(name, money);
        this.hitBelow = hitBelow;
        this.usualBet = usualBet;
    }

    @Override
    public boolean shouldHit() {
        return getHand().getValue() < hitBelow;
    }

    // Bets its usual amount, or everything it has left if that is less. Returns 0 if it is out of money.
    public int chooseBet() {
        return Math.min(usualBet, getMoney());
    }
}
