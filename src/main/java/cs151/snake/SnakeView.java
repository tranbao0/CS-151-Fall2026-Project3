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

    // Creates a snake head and makes it start moving on its own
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

        setFocusTraversable(true);
        requestFocus();
        
        setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case UP:
                    snakeGame.setDirection(Direction.UP);
                    break;
                case DOWN:
                    snakeGame.setDirection(Direction.DOWN);
                    break;
                case LEFT:
                    snakeGame.setDirection(Direction.LEFT);
                    break;
                case RIGHT:
                    snakeGame.setDirection(Direction.RIGHT);
                    break;
                default:
                    break;
            }
        });
    }




}
