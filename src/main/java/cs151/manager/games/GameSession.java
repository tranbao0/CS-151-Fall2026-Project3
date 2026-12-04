package cs151.manager.games;

public interface GameSession {
    String username();

    // The player's best score in this game so far, or 1000 if they never played it.
    int bestScore();

    // The manager saves the score to high_scores.txt.
    void reportScore(int score);

    // Returns to the main menu from inside a game.
    default void exitGame() {
    }
}
