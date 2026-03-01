package chess;

import java.util.ArrayList;
import java.util.List;

public class Game {
    private int gameId;
    private Board board;
    private Player player1;
    private Player player2;
    private List<Move> moveHistory;
    private int currentPlayerIndex;

    private List<GameObserver> observers = new ArrayList<>();

    public Game(int gameId, Player player1, Player player2) {
        this.gameId = gameId;
        this.board = new Board();
        this.player1 = player1;
        this.player2 = player2;
        this.moveHistory = new ArrayList<>();
        this.currentPlayerIndex = 0;
    }

    public void addObserver(GameObserver observer) {
        observers.add(observer);
    }

    public void notifyObservers() {
        for (int i = 0; i < observers.size(); i++) {
            observers.get(i).onGameUpdate();
        }
    }

    public void start() {
        board.initialize();
        moveHistory.clear();
        currentPlayerIndex = (player1.getColor() == Colors.WHITE) ? 0 : 1;
        initializePlayerPieces();
        notifyObservers();
    }

    private void initializePlayerPieces() {
        List<Piece> pieces = board.getPieces();
        for (int i = 0; i < pieces.size(); i++) {
            Piece piece = pieces.get(i);
            if (piece.getColor() == player1.getColor()) {
                player1.addOwnedPiece(piece);
            } else {
                player2.addOwnedPiece(piece);
            }
        }
    }

    public void switchPlayer() {
        currentPlayerIndex = 1 - currentPlayerIndex;
        notifyObservers();
    }

    public void addMove(Player p, Position from, Position to) {
        addMove(p, from, to, null);
    }

    public void addMove(Player p, Position from, Position to, Piece captured) {
        moveHistory.add(new Move(p.getColor(), from, to, captured));
        notifyObservers();
    }

    public boolean checkForCheckMate() {
        Player currentPlayer = getCurrentPlayer();
        Colors playerColor = currentPlayer.getColor();

        if (!board.isKingInCheck(playerColor)) {
            return false;
        }

        List<Piece> piecesOnBoard = board.getPieces();
        for (int i = 0; i < piecesOnBoard.size(); i++) {
            Piece piece = piecesOnBoard.get(i);

            if (piece.getColor() == playerColor) {
                Position currentPos = piece.getPosition();
                List<Position> possibleMoves = piece.getPossibleMoves(board);

                for (int j = 0; j < possibleMoves.size(); j++) {
                    Position to = possibleMoves.get(j);
                    if (board.isValidMove(currentPos, to)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public Player getCurrentPlayer() {
        return (currentPlayerIndex == 0) ? player1 : player2;
    }

    public Player getOpponent(Player p) {
        return (p == player1) ? player2 : player1;
    }

    public int getGameId() { return gameId; }
    public Board getBoard() { return board; }
    public List<Move> getMoveHistory() { return moveHistory; }
    public Player getPlayer1() { return player1; }
    public Player getPlayer2() { return player2; }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Game) {
            return ((Game) obj).getGameId() == this.gameId;
        }
        return false;
    }
}