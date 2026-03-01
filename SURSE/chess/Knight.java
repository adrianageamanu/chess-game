package chess;

import java.util.List;

public class Knight extends Piece implements ChessPiece{
    private MoveStrategy moveStrategy;

    public Knight(Colors color, Position position) {
        super(color);
        setPosition(position);
        this.moveStrategy = new KnightMoveStrategy();
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        return moveStrategy.getPossibleMoves(board, getPosition());
    }

    @Override
    public boolean checkForCheck(Board board, Position kingPosition) {
        return getPossibleMoves(board).contains(kingPosition);
    }

    @Override
    public char type() {
        return 'N';
    }
}
