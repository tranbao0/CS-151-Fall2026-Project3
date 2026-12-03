package cs151.snake;

import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.animation.KeyFrame;
import javafx.util.Duration;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import java.util.ArrayList;


public class SnakeView extends BorderPane {

    private Rectangle head;
    private Rectangle board;
    private Label scoreLabel = new Label("Score: 0");
    private Label pauseLabel = new Label("Snake Game is paused.");
    private Label gameLabel = new Label("");
    private ArrayList<Rectangle> foodPieces = new ArrayList<>();
    private ArrayList<Rectangle> bodyParts = new ArrayList<>();
    private SnakeGame snakeGame = new SnakeGame();
    private Timeline timeline;
    private boolean inPlay;

    // Creates the snake game scene
    public SnakeView() {
        // Game Board (X: 200 to 760, Y: 20 to 560)
        createBoard();
        styleLabel();
        createPauseDisplay();

        // Creates a Snake Head
        head = new Rectangle(20, 20);
        head.setX(snakeGame.getHead().getX());
        head.setY(snakeGame.getHead().getY());
        getChildren().add(head);

        // Creates initial Food pieces
        spawnFood(5);

        // Creates automatic movement of Snake, collision checks and food eating checks
        createTimeline();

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
                case ESCAPE:
                    pauseGame();
                    break;
                case R:
                    if (snakeGame.isGameOver()) {
                        restartGame();
                    }
                    break;
                default:
                    break;
            }
        });

    }

    private void restartGame() {
        foodPieces.clear();
        bodyParts.clear();
        setCenter(null);

        snakeGame = new SnakeGame();
        getChildren().clear();
        createBoard();
        updateScore();
        createPauseDisplay();

        // Creates a Snake Head
        head = new Rectangle(20, 20);
        head.setX(snakeGame.getHead().getX());
        head.setY(snakeGame.getHead().getY());
        getChildren().add(head);

        // Creates initial Food pieces
        spawnFood(5);

        createTimeline();
    }

    private void spawnFood(int amount) {
        for (int i = 0; i < amount; ++i) {
            snakeGame.createFood();
        }
        for (int j = 0; j < snakeGame.getFoodListSize(); ++j) {
            createFoodBlock(j);
        }
    }

    // Creates a visual food rectangle on the game board
    private void createFoodBlock(int foodNum) {
        Rectangle food = new Rectangle(20, 20);
        food.setFill(Color.GREEN);
        food.setX(snakeGame.getFoodNum(foodNum).getX());
        food.setY(snakeGame.getFoodNum(foodNum).getY());
        foodPieces.add(food);
        getChildren().add(food);
    }

    private void createTimeline() {
        timeline = new Timeline();
        timeline.getKeyFrames().add(
            new KeyFrame(
                Duration.seconds(0.5),
                e -> {      

            snakeGame.move();
            snakeGame.follow();

            eatCheck();
            if (snakeGame.isGameOver()) {
                timeline.stop();
                displayGameOver();
            }
            else {
                head.setX(snakeGame.getHead().getX());
                head.setY(snakeGame.getHead().getY());
                moveBody();
            }

        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
        inPlay = true;
    }

    // If food was eaten, removes food rectangle from scene and scene list, then creates a new food rectangle
    private void eatCheck() {
        if (snakeGame.isEating()) {
            int eatenFoodNum = snakeGame.getEatenFoodNum();
            Rectangle eatenFood = foodPieces.get(eatenFoodNum);
            foodPieces.remove(eatenFoodNum);
            getChildren().remove(eatenFood);
            createFoodBlock(4);
            snakeGame.setEating(false);
            addBody();
            updateScore();
        }
    }

    // Creates a snake body rectangle after eating food
    private void addBody() {
        Rectangle bodyPart = new Rectangle(20, 20);
        bodyPart.setX(snakeGame.getNewBody().getX());
        bodyPart.setY(snakeGame.getNewBody().getY());
        getChildren().add(bodyPart);
        bodyParts.add(bodyPart);
    }

    private void moveBody() {
        for (int i = 0; i < bodyParts.size(); ++i) {
            Rectangle movingBody = bodyParts.get(i);
            movingBody.setX(snakeGame.getBody(i).getX());
            movingBody.setY(snakeGame.getBody(i).getY());
        }
    }

    private void pauseGame() {
        if (inPlay) {
            timeline.pause();
            pauseLabel.setVisible(true);
            inPlay = false;
        }
        else {
            timeline.play();
            pauseLabel.setVisible(false);
            inPlay = true;
        }
    }

    private void createBoard() {
        board = new Rectangle(200, 20, 560, 560);
        board.setStyle(
            "-fx-fill: transparent;" + 
            "-fx-stroke: blue;" +
            "-fx-stroke-width: 5;"
        );
        getChildren().add(board);
    }

    // Places a design on the label
    private void styleLabel() {
        setLeft(scoreLabel);
        setAlignment(scoreLabel, Pos.CENTER_LEFT);
        scoreLabel.setTranslateX(30);
        scoreLabel.setStyle(
            "-fx-font-size: 20px;" +
            "-fx-font-family: Arial;" +
            "-fx-background-color: #DDE7E8;" +
            "-fx-border-color: #8DB2CC;" +
            "-fx-border-width: 2px;" +
            "-fx-padding: 8px;"
        );
    }

    // Updates the score when eating food
    private void updateScore() {
        scoreLabel = new Label("Score: " + snakeGame.getScore() + "\nHigh Score: " + snakeGame.getHighScore());
        styleLabel();
    }

    private void displayGameOver() {
        gameLabel.setText("Game Over! Final Score: " + snakeGame.getScore() + "\nPress R to play again.");
        gameLabel.setViewOrder(-1);
        gameLabel.setStyle(
            "-fx-font-size: 50px;" +
            "-fx-font-family: Arial;" +
            "-fx-background-color: #DDE7E8;" +
            "-fx-border-color: #8DB2CC;" +
            "-fx-border-width: 2px;" +
            "-fx-padding: 8px;"
        );
        gameLabel.setTranslateX(-50);
        setCenter(gameLabel);
    }

    private void createPauseDisplay() {
        setCenter(pauseLabel);
        pauseLabel.setViewOrder(-1);
        pauseLabel.setStyle(
            "-fx-font-size: 50px;" +
            "-fx-font-family: Arial;" +
            "-fx-background-color: #DDE7E8;" +
            "-fx-border-color: #8DB2CC;" +
            "-fx-border-width: 2px;" +
            "-fx-padding: 8px;"
        );
        pauseLabel.setTranslateX(-50);
        pauseLabel.setVisible(false);
    }

}
