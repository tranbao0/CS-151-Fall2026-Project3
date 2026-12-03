package cs151.manager.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cs151.manager.accounts.Username;
import cs151.manager.games.Game;
import cs151.manager.games.GameSession;
import cs151.manager.scores.HighScore;
import cs151.manager.scores.HighScoreService;
import cs151.manager.scores.HighScoreStore;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.scene.Parent;
import javafx.scene.layout.Pane;
import org.junit.jupiter.api.Test;

class MenuControllerTest {
    @Test
    void rejectsInvalidUnknownAndDuplicateGameIds() {
        HighScoreService scores = new HighScoreService(new MemoryStore());

        assertThrows(IllegalArgumentException.class,
                () -> new MenuController(scores, List.of(new StubGame("Snake!", "Snake"))));
        assertThrows(IllegalArgumentException.class,
                () -> new MenuController(scores, List.of(new StubGame("connect4", "Connect 4"))));
        assertThrows(IllegalArgumentException.class,
                () -> new MenuController(scores, List.of(
                        new StubGame("snake", "Snake"),
                        new StubGame("snake", "Snake 2"))));
    }

    @Test
    void loadsFormattedTopFiveScores() throws IOException {
        MemoryStore store = new MemoryStore();
        HighScoreService scores = new HighScoreService(store);
        scores.reportScore(new Username("Nam"), "snake", 42);
        scores.reportScore(new Username("Bao"), "blackjack", 1450);
        scores.reportScore(new Username("Alex"), "connect-four", 18);

        MenuController controller = new MenuController(scores, List.of(new StubGame("snake", "Snake")));

        assertEquals(List.of(
                new MainMenuView.ScoreRow("Bao", "Blackjack", 1450),
                new MainMenuView.ScoreRow("Nam", "Snake", 42),
                new MainMenuView.ScoreRow("Alex", "Connect 4", 18)),
                controller.loadTopScores());
    }

    @Test
    void startsAndStopsGamesAndPersistsScoresThroughSession() throws IOException {
        MemoryStore store = new MemoryStore();
        HighScoreService scores = new HighScoreService(store);
        StubGame snake = new StubGame("snake", "Snake");
        MenuController controller = new MenuController(scores, List.of(snake));
        Username player = new Username("Bao");

        assertFalse(controller.hasGame("blackjack"));
        assertNull(controller.startGame("blackjack", player, null));

        assertTrue(controller.hasGame("snake"));
        Parent view = controller.startGame("snake", player, null);
        assertEquals(snake.root, view);
        assertEquals("Bao", snake.session.username());
        assertEquals(HighScoreService.DEFAULT_SCORE, snake.session.bestScore());

        snake.session.reportScore(35);
        assertEquals(35, snake.session.bestScore());

        controller.stopActiveGame();
        assertEquals(1, snake.stops);
        controller.stopActiveGame();
        assertEquals(1, snake.stops);
    }

    @Test
    void catchesScoreIoErrorsInsideGameSession() {
        HighScoreService scores = new HighScoreService(new FailingStore());
        StubGame snake = new StubGame("snake", "Snake");
        MenuController controller = new MenuController(scores, List.of(snake));
        List<String> errors = new ArrayList<>();

        controller.startGame("snake", new Username("Bao"), errors::add);

        assertEquals(HighScoreService.DEFAULT_SCORE, snake.session.bestScore());
        snake.session.reportScore(12);
        assertEquals(List.of("can't read high scores", "can't save high score"), errors);
    }

    private static final class StubGame implements Game {
        private final String id;
        private final String title;
        private final Pane root = new Pane();
        private GameSession session;
        private int stops;

        private StubGame(String id, String title) {
            this.id = id;
            this.title = title;
        }

        @Override
        public String id() {
            return id;
        }

        @Override
        public String title() {
            return title;
        }

        @Override
        public Parent start(GameSession session) {
            this.session = session;
            return root;
        }

        @Override
        public void stop() {
            stops++;
        }
    }

    private static final class MemoryStore implements HighScoreStore {
        private final Map<String, HighScore> entries = new LinkedHashMap<>();

        @Override
        public List<HighScore> readAll() {
            return List.copyOf(entries.values());
        }

        @Override
        public void put(HighScore score) {
            entries.put(score.player().key() + ":" + score.gameId(), score);
        }
    }

    private static final class FailingStore implements HighScoreStore {
        @Override
        public List<HighScore> readAll() throws IOException {
            throw new IOException("disk error");
        }

        @Override
        public void put(HighScore score) throws IOException {
            throw new IOException("disk error");
        }
    }
}
