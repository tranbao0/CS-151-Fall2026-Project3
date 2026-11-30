package cs151.snake;

public class SnakeGame {

    private Coordinate head;
    private Direction direction;
    private boolean gameOver;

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
        collisionCheck();
        if (gameOver) {
            return;
        }
    }

    public void collisionCheck() {
        if (head.getX() < 200 || head.getX() > 760 || head.getY() < 20 || head.getY() > 580) {
            gameOver = true;
            System.out.println("Game Over");
            System.out.println("Collided at x: " + head.getX() + ", y: " + head.getY());
        }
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
    
}
