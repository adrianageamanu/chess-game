package chess;

import java.util.List;

public class King extends Piece implements ChessPiece {

    private MoveStrategy moveStrategy;

    public King(Colors color, Position position) {
        super(color);
        setPosition(position);
        this.moveStrategy = new KingMoveStrategy();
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
        return 'K';
    }

}
