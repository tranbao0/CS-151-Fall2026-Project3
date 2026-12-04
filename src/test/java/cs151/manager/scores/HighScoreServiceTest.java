package cs151.manager.scores;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import cs151.manager.accounts.Username;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class HighScoreServiceTest {
    private static final Username BAO = new Username("Bao");
    private static final Username NAM = new Username("Nam");

    @TempDir
    Path directory;

    private Path scoreFile() {
        return directory.resolve("high_scores.txt");
    }

    private HighScoreService openScores() {
        return new HighScoreService(new FileHighScoreStore(scoreFile()));
    }

    @Test
    void newPlayerStartsAtOneThousand() throws IOException {
        assertEquals(1000, openScores().bestScore(BAO, "snake"));
    }

    @Test
    void savesFirstResultAndThenOnlyHigherResults() throws IOException {
        HighScoreService scores = openScores();

        assertTrue(scores.reportScore(BAO, "snake", 12));
        assertEquals(12, scores.bestScore(BAO, "snake"));
        assertFalse(scores.reportScore(BAO, "snake", 8));
        assertFalse(scores.reportScore(BAO, "snake", 12));
        assertEquals(12, scores.bestScore(BAO, "snake"));
        assertTrue(scores.reportScore(BAO, "snake", 15));
        assertEquals(15, scores.bestScore(BAO, "snake"));
    }

    @Test
    void keepsSeparateScoresForEachPlayerAndGame() throws IOException {
        HighScoreService scores = openScores();
        scores.reportScore(BAO, "snake", 12);

        assertEquals(1000, scores.bestScore(NAM, "snake"));
        assertEquals(1000, scores.bestScore(BAO, "blackjack"));

        scores.reportScore(NAM, "snake", 30);
        scores.reportScore(BAO, "blackjack", 40);
        assertEquals(12, scores.bestScore(BAO, "snake"));
        assertEquals(30, scores.bestScore(NAM, "snake"));
        assertEquals(40, scores.bestScore(BAO, "blackjack"));
    }

    @Test
    void matchesNamesIgnoringCaseAndKeepsLatestSavedSpelling() throws IOException {
        HighScoreService scores = openScores();
        Username lowerCase = new Username("bao");
        scores.reportScore(BAO, "snake", 12);

        assertEquals(12, scores.bestScore(lowerCase, "snake"));
        assertTrue(scores.reportScore(lowerCase, "snake", 15));
        assertEquals(15, scores.bestScore(BAO, "snake"));
        List<HighScore> saved = scores.topFive();
        assertEquals(1, saved.size());
        assertEquals("bao", saved.getFirst().player().displayName());
    }

    @Test
    void savedScoreSurvivesReopeningTheStore() throws IOException {
        openScores().reportScore(BAO, "snake", 12);

        assertEquals(12, openScores().bestScore(BAO, "snake"));
    }

    @Test
    void ranksAtMostFiveSavedResultsByScoreThenPlayerAndGame() throws IOException {
        HighScoreService scores = openScores();
        Username amy = new Username("amy");
        assertTrue(scores.topFive().isEmpty());
        scores.reportScore(NAM, "snake", 20);
        scores.reportScore(amy, "snake", 20);
        scores.reportScore(BAO, "snake", 20);
        scores.reportScore(BAO, "blackjack", 20);
        scores.reportScore(NAM, "blackjack", -1);
        scores.reportScore(amy, "blackjack", 30);

        List<HighScore> top = scores.topFive();
        assertEquals(List.of(
                new HighScore(amy, "blackjack", 30),
                new HighScore(amy, "snake", 20),
                new HighScore(BAO, "blackjack", 20),
                new HighScore(BAO, "snake", 20),
                new HighScore(NAM, "snake", 20)), top);
        assertThrows(UnsupportedOperationException.class, top::clear);
    }

    @Test
    void writesTabSeparatedLinesAndKeepsReplacementInPlace() throws IOException {
        HighScoreService scores = openScores();
        scores.reportScore(BAO, "snake", 12);
        scores.reportScore(NAM, "connect-four", Integer.MIN_VALUE);
        scores.reportScore(BAO, "snake", 16);
        scores.reportScore(new Username("Bao Nam"), "blackjack", Integer.MAX_VALUE);

        assertEquals("Bao\tsnake\t16\nNam\tconnect-four\t-2147483648\nBao Nam\tblackjack\t2147483647\n",
                Files.readString(scoreFile()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Bao\tsnake\n", "Bo\tsnake\t12\n", "Bao\tSnake\t12\n",
            "Bao\tsnake\t2147483648\n", "Bao\tsnake\t12\nbao\tsnake\t20\n"})
    void rejectsBrokenFilesAndKeepsTheirContents(String content) throws IOException {
        Files.writeString(scoreFile(), content);

        assertThrows(IOException.class, () -> openScores().bestScore(BAO, "snake"));
        FileHighScoreStore store = new FileHighScoreStore(scoreFile());
        assertThrows(IOException.class, () -> store.put(new HighScore(NAM, "snake", 30)));
        assertEquals(content, Files.readString(scoreFile()));
    }
}
