package chess;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.TreeSet;

public class Player {
    String playerName;
    Colors color;
    private List<Piece> pieces;
    private TreeSet<ChessPair<Position, Piece> > availablePieces;
    private int totalPoints;
    public Player(String playerName, Colors color) {
        this.playerName = playerName;
        this.color = color;
        this.pieces = new ArrayList<>();
        this.availablePieces = new TreeSet<>();
        this.totalPoints = 0;
    }

    public int getPieceValue(Piece piece) {
        if (piece == null) return 0;

        char type = piece.type();

        if (type == 'P') return 10;
        if (type == 'N') return 30;
        if (type == 'B') return 30;
        if (type == 'R') return 50;
        if (type == 'Q') return 90;

        return 0;
    }

    public void addOwnedPiece(Piece piece) {
        if (piece.getColor() == this.color) {
            availablePieces.add(new ChessPair<>(piece.getPosition(), piece));
        }
    }

    public void makeMove(Position from, Position to, Board board){
        Piece movingPiece = board.getPieceAt(from);

        if (movingPiece == null || movingPiece.getColor() != this.color) {
            return;
        }

        Piece capturedPiece = board.getPieceAt(to);

        board.movePiece(from, to);

        availablePieces.remove(new ChessPair<>(from, movingPiece));

        Piece pieceAfterMove = board.getPieceAt(to);

        if (pieceAfterMove != null && pieceAfterMove.getColor() == this.color) {
            availablePieces.add(new ChessPair<>(to, pieceAfterMove));
        }

        if (capturedPiece != null && capturedPiece.getColor() != this.color) {
            pieces.add(capturedPiece);
            this.totalPoints += getPieceValue(capturedPiece);
        }
    }

    public List<Piece> getCapturedPieces() {
        return pieces;
    }

    public List<ChessPair<Position, Piece>> getOwnedPieces() {
        List<ChessPair<Position, Piece>> list = new ArrayList<>();
        Iterator<ChessPair<Position, Piece>> iterator = availablePieces.iterator();
        while (iterator.hasNext()) {
            list.add(iterator.next());
        }
        return list;
    }

    public void removePiece(Position pos, Piece piece) {
        availablePieces.remove(new ChessPair<>(pos, piece));
    }

    public int getPoints() {
        return totalPoints;
    }

    public void setPoints(int totalPoints) {
        this.totalPoints = totalPoints;
    }

    public String getName() {
        return playerName;
    }

    public Colors getColor() {
        return color;
    }
}
