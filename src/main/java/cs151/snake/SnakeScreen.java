package cs151.snake;

import javafx.scene.layout.BorderPane;
import javafx.scene.control.*;

public class SnakeScreen extends BorderPane {

    Label scoreLabel = new Label("Score: 0");

    public SnakeScreen() {
        setTop(scoreLabel);
    }
}
