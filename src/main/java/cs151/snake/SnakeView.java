package cs151.snake;

import javafx.scene.layout.BorderPane;
import javafx.scene.shape.Rectangle;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.util.Duration;
import javafx.scene.control.*;


public class SnakeView extends BorderPane {

    private Rectangle head;
    
    Label scoreLabel = new Label("Score: 0");

    SnakeGame snakeGame = new SnakeGame();

    public SnakeView() {
        setTop(scoreLabel);
        head = new Rectangle (20, 20);
        head.setX(snakeGame.getHead().getX());
        head.setY(snakeGame.getHead().getY());
        getChildren().add(head);

        Timeline timeline = new Timeline();

        timeline.getKeyFrames().add(
            new KeyFrame(
                Duration.seconds(1),
                e -> {      
            snakeGame.move();
            head.setX(snakeGame.getHead().getX());
            head.setY(snakeGame.getHead().getY());
        }));

        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }




}
