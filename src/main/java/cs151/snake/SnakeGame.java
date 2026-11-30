package cs151.snake;

public class SnakeGame {

    private Coordinate head;
    private Direction direction;

    // creates the snake head
    public SnakeGame() {
        head = new Coordinate(100, 100);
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
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
        System.out.println("Snake now moving: " + direction);
    }

    public Coordinate getHead() {
        return head;
    }
    
}
