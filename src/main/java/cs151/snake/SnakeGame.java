package cs151.snake;
import java.util.ArrayList;
import java.util.Random;

public class SnakeGame {

    private Coordinate head;
    private Direction direction;
    private ArrayList<Coordinate> foodList = new ArrayList<>();
    private boolean eating;
    private int eatenFood;
    private int score;
    private boolean gameOver;
    private Random random = new Random();

    // creates the snake head
    public SnakeGame() {
        head = new Coordinate(400, 200);
        direction = Direction.RIGHT;

    }

    public void move() {

        switch (direction) {
            case UP:
                head.setY(head.getY() - 20);
                break;
            case DOWN:
                head.setY(head.getY() + 20);
                break;
            case LEFT:
                head.setX(head.getX() - 20);
                break;
            case RIGHT:
                head.setX(head.getX() + 20);
                break;
        }
        foodCheck();
        collisionCheck();
        if (gameOver) {
            return;
        }
    }

    // Checks if snake head hits the border wall
    public void collisionCheck() {
        if (head.getX() < 200 || head.getX() > 740 || head.getY() < 20 || head.getY() > 580) {
            gameOver = true;
            System.out.println("Game Over");
            System.out.println("Collided at x: " + head.getX() + ", y: " + head.getY());
        }
    }

    // Checks if the snake head is on a piece of food. If so, eats the food
    public void foodCheck() {
        int count = 0;
        for (Coordinate foodPiece : foodList) {
            if (head.getX() == foodPiece.getX() && head.getY() == foodPiece.getY()) {
                eatenFood = count;
                eatFood(count);
                return;
            }
            count++;
        }
    }

    // Removes food from food list, creates another food coordinate in game, and adds +1 score
    public void eatFood(int count) {
        foodList.remove(count);
        createFood();
        eating = true;
        ++score;
        createBodyPart();
    }

    // Creates a random food coordinate, adds it to the food list
    public void createFood() {
        int randomX;
        int randomY;
        randomX = (random.nextInt(28) + 10) * 20;
        randomY = (random.nextInt(28) + 1) * 20;
        Coordinate food = new Coordinate(randomX, randomY);

        if (checkDuplicate(food)) {
            createFood();
        }
        else {
            foodList.add(food);
        }
    }

    // Creates another snake body coordinate after eating food
    public void createBodyPart() {
        
    }

    // Checks if a new food piece is on the snake or another food piece
    public boolean checkDuplicate(Coordinate food) {
        for (Coordinate foodPiece : foodList) {
            if (food.getX() == foodPiece.getX() && food.getY() == foodPiece.getY()) {
                return true;
            }
            else if (food.getX() == head.getX() && food.getY() == head.getY()) {
                return true;
            }
        }
        return false;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
        System.out.println("Snake now moving: " + direction);
    }

    public Coordinate getHead() {
        return head;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isEating() {
        return eating;
    }

    public void setEating(boolean eat) {
        eating = eat;
    }

    public Coordinate getFoodNum(int foodNum) {
        return foodList.get(foodNum);
    }

    public int getFoodListSize() {
        return foodList.size();
    }

    public int getEatenFoodNum() {
        return eatenFood;
    }

    public int getScore() {
        return score;
    }
    
}
