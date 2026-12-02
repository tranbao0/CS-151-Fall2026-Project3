package cs151.snake;

public class Coordinate {
    private int x;
    private int y;
    private int prevX;
    private int prevY;
    private Coordinate frontBody;

    public Coordinate(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public void updatePrev() {
        prevX = this.x;
        prevY = this.y;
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

    public void setFrontBody(Coordinate bodyPart) {
        frontBody = bodyPart;
    }

    public Coordinate getFrontBody() {
        return frontBody;
    }
    
}
