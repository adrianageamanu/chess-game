package chess;

public class Position implements Comparable<Position> {
    char x;
    int y;

    public Position(char x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public int compareTo(Position o) {
        if (this.y != o.y) {
            return this.y - o.y;
        }
        return this.x - o.x;
    }

    @Override
    public boolean equals(Object o){
        if(!(o instanceof Position p)){
            return false;
        }

        return this.x == p.x && this.y == p.y;
    }

    public char getX(){
        return x;
    }

    public int getY(){
        return y;
    }

    @Override
    public String toString() {
        return "" + x + y;
    }
}
