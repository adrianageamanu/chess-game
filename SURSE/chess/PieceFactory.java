package chess;

public class PieceFactory {
    public static Piece createPiece(String piece, Colors color, Position position) {
        if (piece == null)
            return null;

        String p = piece.toUpperCase();
        switch (p) {
            case "PAWN":
                return new Pawn(color, position);
            case "KING":
                return new King(color, position);
            case "QUEEN":
                return new Queen(color, position);
            case "ROOK":
                return new Rook(color, position);
            case "BISHOP":
                return new Bishop(color, position);
            case "KNIGHT":
                return new Knight(color, position);
            default:
                return null;
        }
    }
}
