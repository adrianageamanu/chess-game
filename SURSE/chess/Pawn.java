package chess;

import java.util.List;

public class Pawn extends Piece implements ChessPiece{
    private PawnMoveStrategy moveStrategy;

    public Pawn(Colors color, Position position) {
        super(color);
        setPosition(position);
        this.moveStrategy = new PawnMoveStrategy();
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        return moveStrategy.getPossibleMoves(board, getPosition());
    }

    @Override
    public boolean checkForCheck(Board board, Position kingPosition) {
        Position pos = getPosition();
        if (pos == null) return false;

        int direction;
        if (getColor() == Colors.WHITE)
            direction = 1;
        else
            direction = -1;

        int yAttack = pos.y + direction;

        char xAttackLeft = (char) (pos.x - 1);
        if (xAttackLeft >= 'A' && xAttackLeft <= 'H' && yAttack >= 1 && yAttack <= 8)
            if (xAttackLeft == kingPosition.x && yAttack == kingPosition.y)
                return true;

        char xAttackRight = (char) (pos.x + 1);
        if (xAttackRight >= 'A' && xAttackRight <= 'H' && yAttack >= 1 && yAttack <= 8)
            if (xAttackRight == kingPosition.x && yAttack == kingPosition.y)
                return true;

        return false;
    }

    @Override
    public char type() {
        return 'P';
    }

    public void setFirstMoveDone() {
        moveStrategy.setFirstMoveDone();
    }
}
