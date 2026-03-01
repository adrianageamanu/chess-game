package chess;

import java.util.ArrayList;
import java.util.List;

public class KingMoveStrategy implements MoveStrategy {
    @Override
    public List<Position> getPossibleMoves(Board board, Position pos) {
        List<Position> moves = new ArrayList<Position>();
        if (pos == null) return moves;

        char x = pos.x;
        int y = pos.y;
        Piece king = board.getPieceAt(pos);
        if (king == null) return moves;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;

                char newX = (char) (x + dx);
                int newY = y + dy;

                if (newX >= 'A' && newX <= 'H' && newY >= 1 && newY <= 8) {
                    Position nextPos = new Position(newX, newY);
                    Piece pieceAtNewPosition = board.getPieceAt(nextPos);

                    if (pieceAtNewPosition == null || pieceAtNewPosition.getColor() != king.getColor()) {
                        moves.add(nextPos);
                    }
                }
            }
        }
        return moves;
    }
}
