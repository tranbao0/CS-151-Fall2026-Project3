package cs151.snake;
import java.util.ArrayList;
import java.util.Random;

public class SnakeGame {

    private Coordinate head;
    private Coordinate front;
    private Direction direction;
    private ArrayList<Coordinate> foodList = new ArrayList<>();
    private ArrayList<Coordinate> bodyList = new ArrayList<>();
    private boolean eating;
    private int eatenFood;
    private static int highScore;
    private int score;
    private boolean gameOver;
    private Random random = new Random();

    // creates the snake head
    public SnakeGame() {
        spawnHead();
    }

    // Moves the snake head in chosen direction and does gameplay checks
    public void move() {
        head.updatePrev();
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
        bodyCollisionCheck();
        if (gameOver) {
            return;
        }
    }

    // Gets each body part to follow the movement of the one in front
    public void follow() {
        for (int i = 0; i < bodyList.size(); ++i) {
            Coordinate movingBody = bodyList.get(i);
            front = movingBody.getFrontBody();
            movingBody.updatePrev();
            movingBody.setX(front.getPrevX());
            movingBody.setY(front.getPrevY());
        }
    }

    // Creates a random food coordinate, adds it to the food list
    public void createFood() {
        int randomX;
        int randomY;
        randomX = (random.nextInt(30) + 10) * 20;
        randomY = (random.nextInt(26) + 3) * 20 - 3;
        Coordinate food = new Coordinate(randomX, randomY);

        if (checkDuplicate(food)) {
            createFood();
        }
        else {
            foodList.add(food);
        }
    }

    // Sets the direction of the snake head
    public void setDirection(Direction direction) {
        this.direction = direction;
        System.out.println("Snake now moving: " + direction);
    }

    // Set & get methods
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

    public int getHighScore() {
        return highScore;
    }

    public Coordinate getNewBody() {
        return bodyList.getLast();
    }

    public Coordinate getBody(int index) {
        return bodyList.get(index);
    }

    // Spawns the head with random coordinates and direction
    private void spawnHead() {
        int x = (random.nextInt(10) + 20) * 20;
        int y = (random.nextInt(10) + 10) * 20 - 3;
        head = new Coordinate(x, y);
        int d = random.nextInt(4);
        switch (d) {
            case 0:
                direction = Direction.UP;
                break;
            case 1:
                direction = Direction.DOWN;
                break;
            case 2:
                direction = Direction.LEFT;
                break;
            case 3:
                direction = Direction.RIGHT;
                break;
        }
    }

    // Checks if snake head hits the border wall
    private void collisionCheck() {
        if (head.getX() < 200 || head.getX() > 780 || head.getY() < 57 || head.getY() > 557) {
            gameOver();
        }
    }

    // Checks if snake head hits a body part
    private void bodyCollisionCheck() {
        for (Coordinate bodyPart : bodyList) {
            if (head.getX() == bodyPart.getX() && head.getY() == bodyPart.getY()) {
                gameOver();
            }
        }
    }

    // Checks if the snake head is on a piece of food. If so, eats the food
    private void foodCheck() {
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
    private void eatFood(int count) {
        foodList.remove(count);
        createFood();
        eating = true;
        ++score;
        if (score > highScore) {
            highScore = score;
        }
        createBodyPart();
    }

    // Creates a snake body coordinate after eating food
    private void createBodyPart() {
        if (bodyList.isEmpty()) {
            front = head;
        }
        else {
            front = bodyList.getLast();
        }
        Coordinate newBody = new Coordinate(front.getPrevX(), front.getPrevY());
        newBody.setFrontBody(front);
        bodyList.add(newBody);
    }

    // Displays game over message
    private void gameOver() {
        gameOver = true;
        System.out.println("Game Over");
        System.out.println("Collided at x: " + head.getX() + ", y: " + head.getY());
    }

    // Checks if a new food piece is on the snake or another food piece
    private boolean checkDuplicate(Coordinate food) {
        for (Coordinate foodPiece : foodList) {
            if (food.getX() == foodPiece.getX() && food.getY() == foodPiece.getY()) {
                return true;
            }
            else if (food.getX() == head.getX() && food.getY() == head.getY()) {
                return true;
            }
            for (Coordinate body : bodyList) {
                if (food.getX() == body.getX() && food.getY() == body.getY()) {
                    return true;
                }
            }
        }
        return false;
    }
    
}
