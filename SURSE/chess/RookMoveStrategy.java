package chess;

import java.util.ArrayList;
import java.util.List;

public class RookMoveStrategy implements MoveStrategy {
    @Override
    public List<Position> getPossibleMoves(Board board, Position pos) {
        List<Position> moves = new ArrayList<Position>();
        if (pos == null) return moves;

        Piece rook = board.getPieceAt(pos);
        if (rook == null) return moves;

        int x = pos.x;
        int y = pos.y;

        for (int dx = -1; dx <= 1; dx++)
        {
            for (int dy = -1; dy <= 1; dy++)
            {
                if ((dx != 0 && dy != 0) || (dx == 0 && dy == 0))
                    continue;

                int nx = x;
                int ny = y;
                while (true)
                {
                    nx += dx;
                    ny += dy;

                    if (nx < 'A' || nx > 'H' || ny < 1 || ny > 8)
                        break;

                    Position nextPos = new Position((char) nx, ny);
                    Piece pieceAtNewPosition = board.getPieceAt(nextPos);

                    if (pieceAtNewPosition == null)
                        moves.add(nextPos);
                    else {
                        if (pieceAtNewPosition.getColor() != rook.getColor())
                            moves.add(nextPos);
                        break;
                    }
                }
            }
        }
        return moves;
    }
}
