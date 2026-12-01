package cs151.snake;

import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.util.Duration;
import javafx.scene.control.*;
import cs151.ui.PaperPane;
import javafx.scene.paint.Color;
import java.util.ArrayList;


public class SnakeView extends BorderPane {

    private Rectangle head;
    private Rectangle board;
    private ArrayList<Rectangle> foodPieces = new ArrayList<>();

    SnakeGame snakeGame = new SnakeGame();

    Label scoreLabel = new Label("Score: 0");

    // Creates a snake head and makes it start moving on its own
    public SnakeView() {
        setTop(scoreLabel);

        // Game Board (X: 200 to 760, Y: 20 to 560)
        board = new Rectangle(200, 20, 560, 560);
        board.setFill(Color.TRANSPARENT);
        board.setStroke(Color.BLACK);
        board.setStrokeWidth(5);
        getChildren().add(board);

        // Snake Head
        head = new Rectangle(20, 20);
        head.setX(snakeGame.getHead().getX());
        head.setY(snakeGame.getHead().getY());
        getChildren().add(head);

        // Food pieces
        for (int i = 0; i < 5; ++i) {
            snakeGame.createFood();
        }
        for (int j = 0; j < snakeGame.getFoodListSize(); ++j) {
            createFoodBlock(j);
        }


        // Automatic movement of Snake
        Timeline timeline = new Timeline();
        timeline.getKeyFrames().add(
            new KeyFrame(
                Duration.seconds(1),
                e -> {      

            snakeGame.move();
            if (snakeGame.isEating()) {
                int eatenFoodNum = snakeGame.getEatenFoodNum();
                Rectangle eatenFood = foodPieces.get(eatenFoodNum);
                foodPieces.remove(eatenFoodNum);
                getChildren().remove(eatenFood);
                createFoodBlock(4);
                snakeGame.setEating(false);
                updateScore();
            }
            if (snakeGame.isGameOver()) {
                timeline.stop();
                scoreLabel.setText("Game Over! Final Score: " + scoreLabel.getText().substring(7));
            }
            else {
                head.setX(snakeGame.getHead().getX());
                head.setY(snakeGame.getHead().getY());
            }

        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

        // Allows user key input to change direction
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

    public void createFoodBlock(int foodNum) {
        Rectangle food = new Rectangle(20, 20);
        food.setFill(Color.GREEN);
        food.setX(snakeGame.getFoodNum(foodNum).getX());
        food.setY(snakeGame.getFoodNum(foodNum).getY());
        foodPieces.add(food);
        getChildren().add(food);
    }

    public void updateScore() {
        scoreLabel = new Label("Score:" + snakeGame.getScore());
        setTop(scoreLabel);
    }




}
