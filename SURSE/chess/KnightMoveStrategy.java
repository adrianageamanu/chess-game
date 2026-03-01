package chess;

import java.util.ArrayList;
import java.util.List;

public class KnightMoveStrategy implements MoveStrategy {
    @Override
    public List<Position> getPossibleMoves(Board board, Position pos) {
        List<Position> moves = new ArrayList<Position>();
        if (pos == null) return moves;

        char x = pos.x;
        int y = pos.y;
        Piece knight = board.getPieceAt(pos);
        if (knight == null) return moves;

        int[] dx = {2, 1, -1, -2, -2, -1, 1, 2};
        int[] dy = {1, 2, 2, 1, -1, -2, -2, -1};

        for (int k = 0; k < 8; k++)
        {
            char nx = (char) (x + dx[k]);
            int ny = y + dy[k];

            if (nx >= 'A' && nx <= 'H' && ny >= 1 && ny <= 8)
            {
                Position nextPos = new Position(nx, ny);
                Piece pieceAtNewPosition = board.getPieceAt(nextPos);

                if (pieceAtNewPosition == null || pieceAtNewPosition.getColor() != knight.getColor()) {
                    moves.add(nextPos);
                }
            }
        }
        return moves;
    }
}
