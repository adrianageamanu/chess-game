package chess;

public class Move {

    private Colors playerColor;
    private Position from;
    private Position to;
    private Piece capturedPiece;

    public Move(Colors playerColor, Position from, Position to, Piece capturedPiece) {
        this.playerColor = playerColor;
        this.from = from;
        this.to = to;
        this.capturedPiece = capturedPiece;
    }

    public Colors getPlayerColor() {
        return playerColor;
    }

    public Position getFrom() {
        return from;
    }

    public Position getTo() {
        return to;
    }

    public Piece getCapturedPiece() {
        return capturedPiece;
    }
}
