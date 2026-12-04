package cs151.manager.menu;

import cs151.manager.accounts.Username;
import cs151.manager.games.Game;
import cs151.manager.games.GameSession;
import cs151.manager.scores.HighScore;
import cs151.manager.scores.HighScoreService;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import javafx.scene.Parent;

public final class MenuController {
    private static final Map<String, String> DEFAULT_TITLES = Map.of(
            MainMenuView.BLACKJACK_ID, "Blackjack",
            MainMenuView.SNAKE_ID, "Snake",
            MainMenuView.CONNECT_FOUR_ID, "Connect 4");

    private final HighScoreService scores;
    private final Map<String, Game> games = new LinkedHashMap<>();
    private Game activeGame;
    private GameSession activeSession;

    public MenuController(HighScoreService scores, List<Game> registeredGames) {
        this.scores = Objects.requireNonNull(scores);
        Objects.requireNonNull(registeredGames);
        for (Game game : registeredGames) {
            Objects.requireNonNull(game);
            HighScore.validateGameId(game.id());
            if (!DEFAULT_TITLES.containsKey(game.id())) {
                throw new IllegalArgumentException("Unknown game id: " + game.id());
            }
            if (games.putIfAbsent(game.id(), game) != null) {
                throw new IllegalArgumentException("Duplicate game id: " + game.id());
            }
        }
    }

    public List<MainMenuView.ScoreRow> loadTopScores() throws IOException {
        return scores.topFive().stream()
                .map(entry -> new MainMenuView.ScoreRow(
                        entry.player().displayName(),
                        displayTitle(entry.gameId()),
                        entry.score()))
                .toList();
    }

    public String displayTitle(String gameId) {
        Game game = games.get(gameId);
        if (game != null && game.title() != null && !game.title().isBlank()) {
            return game.title();
        }
        return DEFAULT_TITLES.getOrDefault(gameId, gameId);
    }

    public boolean hasGame(String gameId) {
        return games.containsKey(gameId);
    }

    public Parent startGame(String gameId, Username player, Consumer<String> onScoreError) {
        return startGame(gameId, player, onScoreError, null);
    }

    public Parent startGame(String gameId, Username player, Consumer<String> onScoreError, Runnable onExit) {
        Objects.requireNonNull(player);
        Game game = games.get(gameId);
        if (game == null) {
            return null;
        }
        stopActiveGame();
        GameSession session = createSession(player, game.id(), onScoreError, onExit);
        activeSession = session;
        Parent view;
        try {
            view = Objects.requireNonNull(game.start(session), "Game start returned null.");
        } catch (RuntimeException exception) {
            activeSession = null;
            throw exception;
        }
        activeGame = game;
        return view;
    }

    public void stopActiveGame() {
        if (activeGame == null) {
            activeSession = null;
            return;
        }
        Game running = activeGame;
        activeGame = null;
        activeSession = null;
        running.stop();
    }

    GameSession createSession(Username player, String gameId, Consumer<String> onScoreError, Runnable onExit) {
        Consumer<String> errorHandler = onScoreError == null ? message -> {} : onScoreError;
        Runnable exitHandler = onExit == null ? () -> {} : onExit;
        return new GameSession() {
            @Override
            public String username() {
                return player.displayName();
            }

            @Override
            public int bestScore() {
                try {
                    return scores.bestScore(player, gameId);
                } catch (IOException exception) {
                    errorHandler.accept("can't read high scores");
                    return HighScoreService.DEFAULT_SCORE;
                }
            }

            @Override
            public void reportScore(int score) {
                if (activeSession != this) {
                    return;
                }
                try {
                    scores.reportScore(player, gameId, score);
                } catch (IOException exception) {
                    errorHandler.accept("can't save high score");
                }
            }

            @Override
            public void exitGame() {
                if (activeSession != this) {
                    return;
                }
                exitHandler.run();
            }
        };
    }
}
