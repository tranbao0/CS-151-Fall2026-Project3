package cs151.manager.scores;

import java.util.Objects;
import java.util.regex.Pattern;
import cs151.manager.accounts.Username;

public record HighScore(Username player, String gameId, int score) {
    private static final Pattern GAME_ID = Pattern.compile("[a-z0-9-]{1,32}");

    public HighScore {
        Objects.requireNonNull(player);
        validateGameId(gameId);
    }

    public static void validateGameId(String gameId) {
        if (!GAME_ID.matcher(Objects.requireNonNull(gameId)).matches()) {
            throw new IllegalArgumentException("Invalid game id.");
        }
    }
}
