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
import java.util.function.IntConsumer;


public final class SnakeView extends BorderPane {

    private Rectangle head;
    private Rectangle board;
    private Rectangle bar;
    private Rectangle bar2;
    private Rectangle bar3;
    private Rectangle bar4;
    private Label scoreLabel = new Label("Score: 0");
    private Label pauseLabel = new Label("Snake Game is paused.");
    private Label gameLabel = new Label("");
    private ArrayList<Rectangle> foodPieces = new ArrayList<>();
    private ArrayList<Rectangle> bodyParts = new ArrayList<>();
    private SnakeGame snakeGame = new SnakeGame();
    private Timeline timeline;
    private boolean inPlay;
    private boolean stopped;
    private IntConsumer onGameOver = score -> {};

    // Creates the snake game scene
    public SnakeView() {
        // Game Board (X: 200 to 760, Y: 20 to 560)
        createBoard();
        styleLabel();
        createPauseDisplay();

        // Creates a Snake Head
        createHead();

        // Creates initial Food pieces
        spawnFood(5);

        // Creates automatic movement of Snake, collision checks and food eating checks
        createTimeline();

        // Allows user key input to change direction
        setFocusTraversable(true);
        requestFocus();
        setOnKeyPressed(event -> {
            if (stopped) {
                return;
            }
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

    // Restarts the game on a clean slate
    private void restartGame() {
        foodPieces.clear();
        bodyParts.clear();
        setCenter(null);

        snakeGame = new SnakeGame();
        getChildren().clear();
        createBoard();
        updateScore();
        createPauseDisplay();

        createHead();

        // Creates initial Food pieces
        spawnFood(5);

        createTimeline();
    }

    // Spawns specific amount of food pieces
    private void spawnFood(int amount) {
        for (int i = 0; i < amount; ++i) {
            snakeGame.createFood();
        }
        for (int j = 0; j < snakeGame.getFoodListSize(); ++j) {
            createFoodBlock(j);
        }
    }

    // Creates a snake head randomly on the board
    private void createHead() {
        head = new Rectangle(20, 20);
        head.setX(snakeGame.getHead().getX());
        head.setY(snakeGame.getHead().getY());
        getChildren().add(head);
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

    // Creates a timeline that iterates through the gameplay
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
                inPlay = false;
                onGameOver.accept(snakeGame.getScore());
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

    // If food was eaten, removes food rectangle from scene replaces with new food piece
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
        increaseSpeed();
    }

    // Moves the rest of the body besides the head
    private void moveBody() {
        for (int i = 0; i < bodyParts.size(); ++i) {
            Rectangle movingBody = bodyParts.get(i);
            movingBody.setX(snakeGame.getBody(i).getX());
            movingBody.setY(snakeGame.getBody(i).getY());
        }
    }

    // Increases snake speed upon eating food
    private void increaseSpeed() {
        if (timeline.getRate() < 5) {
            timeline.setRate(timeline.getRate() * 1.05);
        }
    }

    // Creates a game over display and shows it
    private void displayGameOver() {
        gameLabel.setText("Game Over! Final Score: " + snakeGame.getScore() + "\nPress R to play again.");
        gameLabel.setViewOrder(-1);
        gameLabel.setStyle(
            "-fx-font-size: 50px;" +
            "-fx-font-family: Arial;" +
            "-fx-background-color: #FFB6C1;" +
            "-fx-border-color: #8DB2CC;" +
            "-fx-border-width: 2px;" +
            "-fx-padding: 8px;"
        );
        gameLabel.setTranslateX(-50);
        setCenter(gameLabel);
    }

    // Pauses the game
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

    // Creates a pause display
    private void createPauseDisplay() {
        setCenter(pauseLabel);
        pauseLabel.setViewOrder(-1);
        pauseLabel.setStyle(
            "-fx-font-size: 50px;" +
            "-fx-font-family: Arial;" +
            "-fx-background-color: #FFB6C1;" +
            "-fx-border-color: #8DB2CC;" +
            "-fx-border-width: 2px;" +
            "-fx-padding: 8px;"
        );
        pauseLabel.setTranslateX(-50);
        pauseLabel.setVisible(false);
    }

    // Creates the game board
    private void createBoard() {
        board = new Rectangle(200, 57, 600, 520);
        board.setStyle(
            "-fx-fill: transparent;" + 
            "-fx-stroke: blue;" +
            "-fx-stroke-width: 5;"
        );
        getChildren().add(board);
        bar = new Rectangle(0, 0, 960, 56);
        bar.setStyle(
            "-fx-fill: #DDE7E8;" 
        );
        getChildren().add(bar);
        bar2 = new Rectangle(0, 577, 960, 40);
        bar2.setStyle(
            "-fx-fill: #DDE7E8;" 
        );
        getChildren().add(bar2);
        bar3 = new Rectangle(801, 57, 159, 520);
        bar3.setStyle(
            "-fx-fill: #DDE7E8;" 
        );
        getChildren().add(bar3);
        bar4 = new Rectangle(0, 57, 199, 520);
        bar4.setStyle(
            "-fx-fill: #DDE7E8;" 
        );
        getChildren().add(bar4);
    }

    // Places a design on the label
    private void styleLabel() {
        setLeft(scoreLabel);
        setAlignment(scoreLabel, Pos.CENTER_LEFT);
        scoreLabel.setTranslateX(20);
        scoreLabel.setStyle(
            "-fx-font-size: 20px;" +
            "-fx-font-family: Arial;" +
            "-fx-background-color: #FFB6C1;" +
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

    public void setOnGameOver(IntConsumer listener) {
        onGameOver = listener == null ? score -> {} : listener;
    }

    public void stop() {
        stopped = true;
        inPlay = false;
        if (timeline != null) {
            timeline.stop();
        }
    }

}
