package cs151.manager.games;

import javafx.scene.Parent;

public interface Game {
    // Stable menu slot id: "blackjack", "snake", or "connect-four".
    String id();

    String title();

    // The manager calls this each time the player opens the game, adds the screen to the window, and gives it keyboard focus.
    Parent start(GameSession session);

    // The manager calls this when the player leaves the game; the game stops its timers, animations, and threads here.
    void stop();
}
