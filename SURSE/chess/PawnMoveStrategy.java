package chess;

import java.util.ArrayList;
import java.util.List;

public class PawnMoveStrategy implements MoveStrategy {
    private boolean firstMove = true;

    @Override
    public List<Position> getPossibleMoves(Board board, Position pos) {
        List<Position> moves = new ArrayList<Position>();
        if (pos == null) return moves;

        Piece pawn = board.getPieceAt(pos);
        if (pawn == null) return moves;

        int direction = (pawn.getColor() == Colors.WHITE) ? 1 : -1;
        char x = pos.x;

        int y1 = pos.y + direction;
        Position nextPos1 = new Position(x, y1);
        if (y1 >= 1 && y1 <= 8 && board.getPieceAt(nextPos1) == null) {
            moves.add(nextPos1);
            if (firstMove) {
                int y2 = pos.y + 2 * direction;
                Position nextPos2 = new Position(x, y2);
                if (y2 >= 1 && y2 <= 8 && board.getPieceAt(nextPos2) == null) {
                    moves.add(nextPos2);
                }
            }
        }

        int yCapture = pos.y + direction;
        char[] sides = {(char)(x - 1), (char)(x + 1)};
        for (int i = 0; i < sides.length; i++) {
            char xCap = sides[i];
            if (xCap >= 'A' && xCap <= 'H' && yCapture >= 1 && yCapture <= 8) {
                Position capPos = new Position(xCap, yCapture);
                Piece target = board.getPieceAt(capPos);
                if (target != null && target.getColor() != pawn.getColor()) {
                    moves.add(capPos);
                }
            }
        }
        return moves;
    }

    public void setFirstMoveDone() {
        this.firstMove = false;
    }

}
