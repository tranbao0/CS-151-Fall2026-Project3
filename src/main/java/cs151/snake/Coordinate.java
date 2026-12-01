package cs151.snake;

public class Coordinate {
    private int x;
    private int y;
    private int prevX;
    private int prevY;

    public Coordinate(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void setX(int x) {
        prevX = this.x;
        this.x = x;
    }

    public void setY(int y) {
        prevY = this.y;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getPrevX() {
        return prevX;
    }

    public int getPrevY() {
        return prevY;
    }
    
}
