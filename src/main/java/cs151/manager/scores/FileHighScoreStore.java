package cs151.manager.scores;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import cs151.manager.accounts.Username;

public final class FileHighScoreStore implements HighScoreStore {
    private final Path file;

    public FileHighScoreStore(Path file) {
        this.file = Objects.requireNonNull(file).toAbsolutePath();
    }

    @Override
    public List<HighScore> readAll() throws IOException {
        return List.copyOf(readScores().values());
    }

    @Override
    public void put(HighScore score) throws IOException {
        Map<ScoreKey, HighScore> scores = readScores();
        scores.put(new ScoreKey(score.player(), score.gameId()), score);
        writeScores(scores.values());
    }

    private Map<ScoreKey, HighScore> readScores() throws IOException {
        Map<ScoreKey, HighScore> scores = new LinkedHashMap<>();
        if (Files.notExists(file)) {
            return scores;
        }
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.isBlank()) {
                continue;
            }
            HighScore score = parseScore(line);
            ScoreKey key = new ScoreKey(score.player(), score.gameId());
            if (scores.putIfAbsent(key, score) != null) {
                throw new IOException("The high scores file contains a duplicate score.");
            }
        }
        return scores;
    }

    private static HighScore parseScore(String line) throws IOException {
        String[] fields = line.split("\t", -1);
        if (fields.length != 3) {
            throw new IOException("The high scores file contains an invalid line.");
        }
        try {
            return new HighScore(new Username(fields[0]), fields[1], Integer.parseInt(fields[2]));
        } catch (IllegalArgumentException exception) {
            throw new IOException("The high scores file contains an invalid score.", exception);
        }
    }

    private void writeScores(Collection<HighScore> scores) throws IOException {
        StringBuilder text = new StringBuilder();
        for (HighScore score : scores) {
            text.append(score.player().displayName()).append('\t')
                    .append(score.gameId()).append('\t')
                    .append(score.score()).append('\n');
        }
        Files.createDirectories(file.getParent());
        Path temporary = Files.createTempFile(file.getParent(), "high-scores-", ".tmp");
        try {
            Files.writeString(temporary, text, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private record ScoreKey(Username player, String gameId) {
    }
}
