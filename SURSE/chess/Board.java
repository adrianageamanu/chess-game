package chess;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.TreeSet;

public class Board {
    TreeSet<ChessPair<Position, Piece>> pieces;

    public Board() {
        pieces = new TreeSet<>();
    }

    public void addPiece(Piece piece) {
        pieces.add(new ChessPair<>(piece.getPosition(), piece));
    }

    public List<Piece> getPieces() {
        List<Piece> pieceList = new ArrayList<>();
        for (ChessPair<Position, Piece> pair : pieces) {
            pieceList.add(pair.getValue());
        }
        return pieceList;
    }

    public void initialize() {
        pieces.clear();

        addPiece(PieceFactory.createPiece("ROOK",   Colors.WHITE, new Position('A', 1)));
        addPiece(PieceFactory.createPiece("KNIGHT", Colors.WHITE, new Position('B', 1)));
        addPiece(PieceFactory.createPiece("BISHOP", Colors.WHITE, new Position('C', 1)));
        addPiece(PieceFactory.createPiece("QUEEN",  Colors.WHITE, new Position('D', 1)));
        addPiece(PieceFactory.createPiece("KING",   Colors.WHITE, new Position('E', 1)));
        addPiece(PieceFactory.createPiece("BISHOP", Colors.WHITE, new Position('F', 1)));
        addPiece(PieceFactory.createPiece("KNIGHT", Colors.WHITE, new Position('G', 1)));
        addPiece(PieceFactory.createPiece("ROOK",   Colors.WHITE, new Position('H', 1)));
        for (char c = 'A'; c <= 'H'; c++) {
            addPiece(PieceFactory.createPiece("PAWN", Colors.WHITE, new Position(c, 2)));
        }

        addPiece(PieceFactory.createPiece("ROOK",   Colors.BLACK, new Position('A', 8)));
        addPiece(PieceFactory.createPiece("KNIGHT", Colors.BLACK, new Position('B', 8)));
        addPiece(PieceFactory.createPiece("BISHOP", Colors.BLACK, new Position('C', 8)));
        addPiece(PieceFactory.createPiece("QUEEN",  Colors.BLACK, new Position('D', 8)));
        addPiece(PieceFactory.createPiece("KING",   Colors.BLACK, new Position('E', 8)));
        addPiece(PieceFactory.createPiece("BISHOP", Colors.BLACK, new Position('F', 8)));
        addPiece(PieceFactory.createPiece("KNIGHT", Colors.BLACK, new Position('G', 8)));
        addPiece(PieceFactory.createPiece("ROOK",   Colors.BLACK, new Position('H', 8)));
        for (char c = 'A'; c <= 'H'; c++) {
            addPiece(PieceFactory.createPiece("PAWN", Colors.BLACK, new Position(c, 7)));
        }
    }

    public void movePiece(Position from, Position to) {
        if (!isValidMove(from, to))
            throw new InvalidMoveException("Invalid move!");

        Piece movingPiece = getPieceAt(from);
        pieces.remove(new ChessPair<>(from, movingPiece));

        Piece captured = getPieceAt(to);
        if (captured != null)
            pieces.remove(new ChessPair<>(to, captured));

        movingPiece.setPosition(to);
        pieces.add(new ChessPair<>(to, movingPiece));

        if (movingPiece instanceof Pawn)
        {
            boolean promotionWhite = movingPiece.getColor() == Colors.WHITE && to.y == 8;
            boolean promotionBlack = movingPiece.getColor() == Colors.BLACK && to.y == 1;

            if (promotionWhite || promotionBlack)
            {
                Piece promoted = PieceFactory.createPiece("QUEEN", movingPiece.getColor(), to);
                pieces.remove(new ChessPair<>(to, movingPiece));
                pieces.add(new ChessPair<>(to, promoted));
            }
        }
    }

    public Piece getPieceAt(Position position){

        Iterator<ChessPair<Position, Piece>> iterator = pieces.iterator();
        while (iterator.hasNext()) {
            ChessPair<Position, Piece> pair = iterator.next();
            Position pos = pair.getKey();
            if (pos.x == position.x && pos.y == position.y) {
                return pair.getValue();
            }
        }
        return null;
    }

    public Position getKingPosition(Colors color) {
        for (ChessPair<Position, Piece> pair : pieces) {
            Piece piece = pair.getValue();
            if (piece.getColor() == color && piece.type() == 'K') {
                return pair.getKey();
            }
        }
        return null;
    }

    public boolean isKingInCheck(Colors kingColor) {
        Position kingPos = getKingPosition(kingColor);
        if (kingPos == null) return false;

        Colors opponentColor = (kingColor == Colors.WHITE) ? Colors.BLACK : Colors.WHITE;

        for (ChessPair<Position, Piece> pair : pieces) {
            Piece piece = pair.getValue();

            if (piece.getColor() == opponentColor) {
                if (piece.checkForCheck(this, kingPos)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isValidMove(Position from, Position to) {
        Piece piece = getPieceAt(from);
        if (piece == null) return false;

        List<Position> moves = piece.getPossibleMoves(this);
        boolean canPhysicallyMove = false;
        for (int i = 0; i < moves.size(); i++) {
            if (moves.get(i).x == to.x && moves.get(i).y == to.y) {
                canPhysicallyMove = true;
                break;
            }
        }
        if (!canPhysicallyMove) return false;

        Piece captured = getPieceAt(to);

        pieces.remove(new ChessPair<>(from, piece));
        if (captured != null) pieces.remove(new ChessPair<>(to, captured));

        Position originalPos = piece.getPosition();
        piece.setPosition(to);
        pieces.add(new ChessPair<>(to, piece));

        boolean kingStillInCheck = isKingInCheck(piece.getColor());

        pieces.remove(new ChessPair<>(to, piece));
        piece.setPosition(originalPos);
        pieces.add(new ChessPair<>(from, piece));
        if (captured != null) pieces.add(new ChessPair<>(to, captured));

        return !kingStillInCheck;
    }
}
