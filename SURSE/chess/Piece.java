package chess;

import java.util.List;

public abstract class Piece implements ChessPiece{
    private final Colors color;
    private Position position;

    public Piece(Colors color) {
        this.color = color;
        this.position = null;
    }

    public Colors getColor() {
        return color;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public abstract List<Position> getPossibleMoves(Board board);
    public abstract boolean checkForCheck(Board board, Position kingPosition);
    public abstract char type();


}
