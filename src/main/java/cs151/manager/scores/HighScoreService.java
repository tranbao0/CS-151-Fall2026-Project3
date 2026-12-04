package cs151.manager.scores;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.OptionalInt;
import cs151.manager.accounts.Username;

public final class HighScoreService {
    public static final int DEFAULT_SCORE = 1000;

    private static final Comparator<HighScore> RANKING =
            Comparator.comparingInt(HighScore::score).reversed()
                    .thenComparing(score -> score.player().key())
                    .thenComparing(HighScore::gameId);

    private final HighScoreStore store;

    public HighScoreService(HighScoreStore store) {
        this.store = Objects.requireNonNull(store);
    }

    public int bestScore(Username player, String gameId) throws IOException {
        Objects.requireNonNull(player);
        HighScore.validateGameId(gameId);
        return savedScore(player, gameId).orElse(DEFAULT_SCORE);
    }

    public boolean reportScore(Username player, String gameId, int score) throws IOException {
        HighScore result = new HighScore(player, gameId, score);
        OptionalInt saved = savedScore(player, gameId);
        if (saved.isPresent() && score <= saved.getAsInt()) {
            return false;
        }
        store.put(result);
        return true;
    }

    public List<HighScore> topFive() throws IOException {
        return store.readAll().stream().sorted(RANKING).limit(5).toList();
    }

    private OptionalInt savedScore(Username player, String gameId) throws IOException {
        return store.readAll().stream()
                .filter(score -> score.player().matches(player) && score.gameId().equals(gameId))
                .mapToInt(HighScore::score)
                .findFirst();
    }
}
