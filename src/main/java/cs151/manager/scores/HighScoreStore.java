package cs151.manager.scores;

import java.io.IOException;
import java.util.List;

public interface HighScoreStore {
    List<HighScore> readAll() throws IOException;

    void put(HighScore score) throws IOException;
}
