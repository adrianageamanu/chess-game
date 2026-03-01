package chess;

import java.util.List;

public class Bishop extends Piece implements ChessPiece{
    private MoveStrategy moveStrategy;

    public Bishop(Colors color, Position position) {
        super(color);
        setPosition(position);
        this.moveStrategy = new BishopMoveStrategy();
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
        return 'B';
    }
}
