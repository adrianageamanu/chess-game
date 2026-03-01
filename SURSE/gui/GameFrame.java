package gui;

import chess.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameFrame extends JFrame implements GameObserver {
    private JButton[][] squares = new JButton[8][8];
    private JTextArea moveHistoryArea;
    private JTextArea capturesArea;
    private JLabel statusLabel;
    private Game currentGame;
    private Position selectedPosition = null;

    private int userMatchPoints = 0;
    private int computerMatchPoints = 0;

    private Colors playerPerspective;
    private String displayAlias;

    public GameFrame(Game game) {
        this(game, null);
    }

    public GameFrame(Game game, String alias) {
        this.currentGame = game;
        game.addObserver(this);

        String myEmail = Main.getInstance().getCurrentUser().getEmail();

        if (alias != null) {
            this.displayAlias = alias;
        } else {
            this.displayAlias = cleanName(myEmail);
        }

        if (game.getPlayer1().getName().equals(myEmail)) {
            this.playerPerspective = game.getPlayer1().getColor();
        } else if (game.getPlayer2().getName().equals(myEmail)) {
            this.playerPerspective = game.getPlayer2().getColor();
        } else {
            this.playerPerspective = game.getPlayer1().getColor();
        }

        setTitle("Chess Master - Player: " + displayAlias);
        this.setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        setupHeader();

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(new Color(33, 37, 43));
        JPanel boardPanel = new JPanel(new GridLayout(8, 8));
        boardPanel.setPreferredSize(new Dimension(750, 750));
        initializeBoard(boardPanel);
        centerWrapper.add(boardPanel);
        add(centerWrapper, BorderLayout.CENTER);

        add(createLeftPanel(), BorderLayout.WEST);
        add(createRightPanel(), BorderLayout.EAST);


        if (game.getMoveHistory().isEmpty() && game.getBoard().getPieces().isEmpty()) {
            game.start();
        } else {
            recalculateY();
            onGameUpdate();
        }

        checkIfComputerShouldStart();
    }

    private String cleanName(String name) {
        if (name != null && name.contains("@")) {
            return name.split("@")[0];
        }
        return name;
    }

    private void checkIfComputerShouldStart() {
        if (currentGame.getCurrentPlayer().getName().equals("computer")) {
            updateStatusText();
            triggerComputerTurn();
        }
    }

    private void handleSquareClick(int row, int col) {
        if (currentGame.getCurrentPlayer().getName().equals("computer")) {
            return;
        }
        int logicRow, logicCol;
        if (playerPerspective == Colors.WHITE) {
            logicRow = 8 - row;
            logicCol = col;
        } else {
            logicRow = row + 1;
            logicCol = col;
        }

        char x = (char) ('A' + logicCol);
        Position currentPos = new Position(x, logicRow);
        Board board = currentGame.getBoard();

        if (selectedPosition == null) {
            Piece p = board.getPieceAt(currentPos);
            if (p != null && p.getColor() == currentGame.getCurrentPlayer().getColor()) {
                selectedPosition = currentPos;
                squares[row][col].setBackground(Color.YELLOW);

                List<Position> possibleMoves = p.getPossibleMoves(board);
                for (int i = 0; i < possibleMoves.size(); i++) {
                    Position pos = possibleMoves.get(i);
                    if (board.isValidMove(selectedPosition, pos)) {
                        int[] screenCoords = getScreenCoords(pos);
                        squares[screenCoords[0]][screenCoords[1]].setBackground(new Color(173, 216, 230));
                    }
                }
            }
        } else {
            try {
                if (board.isValidMove(selectedPosition, currentPos)) {
                    Piece captured = board.getPieceAt(currentPos);
                    if (captured != null) {
                        userMatchPoints += currentGame.getCurrentPlayer().getPieceValue(captured);
                    }
                    board.movePiece(selectedPosition, currentPos);
                    currentGame.addMove(currentGame.getCurrentPlayer(), selectedPosition, currentPos, captured);
                    if (currentGame.checkForCheckMate()) return;
                    currentGame.switchPlayer();
                    triggerComputerTurn();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid move!", "Move Error", JOptionPane.WARNING_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Move failed!");
            }
            selectedPosition = null;
            resetSquareColors();
        }
    }

    private int[] getScreenCoords(Position pos) {
        int logicCol = pos.getX() - 'A';
        int logicRow = pos.getY();
        if (playerPerspective == Colors.WHITE) {
            return new int[]{8 - logicRow, logicCol};
        } else {
            return new int[]{logicRow - 1, logicCol};
        }
    }

    private JPanel createLeftPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setPreferredSize(new Dimension(300, 0));
        p.setBackground(new Color(30, 40, 50));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("MOVE HISTORY", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        moveHistoryArea = new JTextArea();
        moveHistoryArea.setEditable(false);
        moveHistoryArea.setFont(new Font("Monospaced", Font.PLAIN, 16));
        moveHistoryArea.setBackground(new Color(25, 35, 45));
        moveHistoryArea.setForeground(Color.LIGHT_GRAY);

        p.add(title, BorderLayout.NORTH);
        p.add(new JScrollPane(moveHistoryArea), BorderLayout.CENTER);
        return p;
    }

    private JPanel createRightPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setPreferredSize(new Dimension(320, 0));
        p.setBackground(new Color(30, 40, 50));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("CAPTURED PIECES", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        capturesArea = new JTextArea(10, 1);
        capturesArea.setEditable(false);
        capturesArea.setLineWrap(true);
        capturesArea.setWrapStyleWord(true);
        capturesArea.setFont(new Font("SansSerif", Font.PLAIN, 26));
        capturesArea.setBackground(new Color(25, 35, 45));
        capturesArea.setForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(capturesArea);
        scroll.setMaximumSize(new Dimension(280, 400));

        Dimension btnSize = new Dimension(260, 60);
        JButton resignBtn = new JButton("Resign");
        resignBtn.setMaximumSize(btnSize);
        resignBtn.setBackground(new Color(150, 40, 40));
        resignBtn.setForeground(Color.WHITE);
        resignBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        resignBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleResign();
            }
        });

        JButton saveBtn = new JButton("Save & Exit");
        saveBtn.setMaximumSize(btnSize);
        saveBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        saveBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Main.getInstance().write();
                new MainMenuFrame().setVisible(true);
                dispose();
            }
        });

        JButton menuBtn = new JButton("Back to Menu");
        menuBtn.setMaximumSize(btnSize);
        menuBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        menuBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new MainMenuFrame().setVisible(true);
                dispose();
            }
        });

        p.add(title);
        p.add(Box.createRigidArea(new Dimension(0, 15)));
        p.add(scroll);
        p.add(Box.createVerticalGlue());
        p.add(resignBtn);
        p.add(Box.createRigidArea(new Dimension(0, 15)));
        p.add(saveBtn);
        p.add(Box.createRigidArea(new Dimension(0, 15)));
        p.add(menuBtn);

        return p;
    }

    @Override
    public void onGameUpdate() {
        updateBoardUI();
        updateMoveHistory();
        updateStatusText();
        updateCaptures();

        if (currentGame.checkForCheckMate()) {
            Player winner = currentGame.getOpponent(currentGame.getCurrentPlayer());

            String result;
            int bonus;

            if (winner.getColor() == playerPerspective) {
                result = "Victory by Checkmate";
                bonus = 300;
            } else {
                result = "Defeat";
                bonus = -300;
            }

            finalizeScoreAndExit(bonus);
            new FinalResultFrame(result, userMatchPoints + bonus).setVisible(true);
            this.dispose();
        }
    }

    private void updateBoardUI() {
        Board board = currentGame.getBoard();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                int logicRow, logicCol;

                if (playerPerspective == Colors.WHITE) {
                    logicRow = 8 - r;
                    logicCol = c;
                } else {
                    logicRow = r + 1;
                    logicCol = c;
                }

                Position pos = new Position((char)('A' + logicCol), logicRow);
                Piece p = board.getPieceAt(pos);

                if (p != null) {
                    squares[r][c].setText(getUnicodePiece(p.type(), p.getColor()));
                    squares[r][c].setFont(new Font("SansSerif", Font.PLAIN, 60));
                    squares[r][c].setForeground(p.getColor() == Colors.WHITE ? Color.WHITE : Color.BLACK);
                } else {
                    squares[r][c].setText("");
                }
            }
        }
    }

    private String getUnicodePiece(char type, Colors color) {
        if (color == Colors.WHITE) {
            switch (type) {
                case 'P': return "\u2659";
                case 'R': return "\u2656";
                case 'N': return "\u2658";
                case 'B': return "\u2657";
                case 'Q': return "\u2655";
                case 'K': return "\u2654";
                default: return "";
            }
        } else {
            switch (type) {
                case 'P': return "\u265F";
                case 'R': return "\u265C";
                case 'N': return "\u265E";
                case 'B': return "\u265D";
                case 'Q': return "\u265B";
                case 'K': return "\u265A";
                default: return "";
            }
        }
    }

    private void setupHeader() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(20, 30, 40));
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        statusLabel = new JLabel("Your Turn", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        statusLabel.setForeground(Color.GREEN);
        topPanel.add(statusLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);
    }

    private void initializeBoard(JPanel panel) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                final int r = row; final int c = col;
                JButton btn = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                        int logicRow = (playerPerspective == Colors.WHITE) ? (8 - r) : (r + 1);
                        int logicCol = (playerPerspective == Colors.WHITE) ? c : (7 - c);

                        if ((logicRow + logicCol) % 2 != 0) g2.setColor(new Color(235, 235, 208));
                        else g2.setColor(new Color(119, 148, 85));

                        g2.fillRect(0, 0, getWidth(), getHeight());
                        if (getText() != null && !getText().isEmpty()) {
                            g2.setColor(getForeground());
                            g2.setFont(getFont());
                            FontMetrics fm = g2.getFontMetrics();
                            int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                            int textY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                            g2.drawString(getText(), textX, textY);
                        }
                        if (getBackground().equals(new Color(173, 216, 230))) {
                            g2.setColor(new Color(0, 0, 0, 50));
                            int d = Math.min(getWidth(), getHeight()) / 4;
                            g2.fillOval((getWidth() - d) / 2, (getHeight() - d) / 2, d, d);
                        }
                        g2.dispose();
                    }
                };
                btn.setFocusPainted(false);
                btn.setBorder(null);
                btn.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        handleSquareClick(r, c);
                    }
                });
                squares[row][col] = btn;
                panel.add(btn);
            }
        }
    }

    private void resetSquareColors() {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                squares[r][c].setBackground(null);
            }
        }
    }

    private void updateMoveHistory() {
        StringBuilder sb = new StringBuilder();
        List<Move> history = currentGame.getMoveHistory();
        for (int i = 0; i < history.size(); i++) {
            Move m = history.get(i);
            sb.append(i + 1).append(". ").append(m.getFrom()).append(" -> ").append(m.getTo()).append("\n");
        }
        moveHistoryArea.setText(sb.toString());
    }

    private void updateCaptures() {
        StringBuilder w = new StringBuilder("White lost: ");
        StringBuilder b = new StringBuilder("Black lost: ");
        List<Move> history = currentGame.getMoveHistory();
        for (int i = 0; i < history.size(); i++) {
            Move m = history.get(i);
            Piece p = m.getCapturedPiece();
            if (p != null) {
                String s = getUnicodePiece(p.type(), p.getColor());
                if (p.getColor() == Colors.WHITE) w.append(s).append(" ");
                else b.append(s).append(" ");
            }
        }
        capturesArea.setText(w.toString() + "\n\n" + b.toString());
    }

    private void updateStatusText() {
        Player current = currentGame.getCurrentPlayer();
        String myEmail = Main.getInstance().getCurrentUser().getEmail();
        String nameToDisplay;
        int pointsToDisplay;

        if (current.getName().equals(myEmail)) {
            nameToDisplay = displayAlias;
            pointsToDisplay = userMatchPoints;
        } else {
            nameToDisplay = current.getName();
            pointsToDisplay = computerMatchPoints;
        }

        statusLabel.setText(nameToDisplay + "'s Turn (" + current.getColor() + ") | Points: " + pointsToDisplay);
        statusLabel.setForeground(current.getName().equals("computer") ? Color.RED : Color.GREEN);
    }

    private void finalizeScoreAndExit(int bonusOrPenalty) {
        User currentUser = Main.getInstance().getCurrentUser();
        int x_nou = currentUser.getPoints() + userMatchPoints + bonusOrPenalty;
        currentUser.setPoints(Math.max(0, x_nou));
        currentUser.getActiveGames().remove(currentGame);
        Main.getInstance().getGames().remove((long) currentGame.getGameId());
        Main.getInstance().write();
    }

    private void triggerComputerTurn() {
        if (currentGame.getCurrentPlayer().getName().equals("computer")) {
            Timer timer = new Timer(1000, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    executeComputerRandomMove();
                    ((Timer)e.getSource()).stop();
                }
            });
            timer.setRepeats(false);
            timer.start();
        }
    }

    private void executeComputerRandomMove() {
        Board board = currentGame.getBoard();
        Player computer = currentGame.getCurrentPlayer();
        ArrayList<Position[]> validMoves = new ArrayList<Position[]>();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Position from = new Position((char)('A' + c), 8 - r);
                Piece p = board.getPieceAt(from);
                if (p != null && p.getColor() == computer.getColor()) {
                    List<Position> moves = p.getPossibleMoves(board);
                    for (int i = 0; i < moves.size(); i++) {
                        Position to = moves.get(i);
                        if (board.isValidMove(from, to)) validMoves.add(new Position[]{from, to});
                    }
                }
            }
        }
        if (!validMoves.isEmpty()) {
            Position[] m = validMoves.get(new Random().nextInt(validMoves.size()));
            Piece cap = board.getPieceAt(m[1]);

            if (cap != null) {
                computerMatchPoints += computer.getPieceValue(cap);
            }

            board.movePiece(m[0], m[1]);
            currentGame.addMove(computer, m[0], m[1], cap);
            if (currentGame.checkForCheckMate()) return;
            currentGame.switchPlayer();
        }
    }

    private void handleResign() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure?", "Resign", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            finalizeScoreAndExit(-150);
            new FinalResultFrame("Defeat by Resignation", userMatchPoints - 150).setVisible(true);
            this.dispose();
        }
    }

    private void recalculateY() {
        userMatchPoints = 0;
        computerMatchPoints = 0;
        List<Move> history = currentGame.getMoveHistory();
        for (int i = 0; i < history.size(); i++) {
            Move m = history.get(i);
            if (m.getCapturedPiece() != null) {
                if (m.getPlayerColor() == playerPerspective) {
                    userMatchPoints += currentGame.getPlayer1().getPieceValue(m.getCapturedPiece());
                } else {
                    computerMatchPoints += currentGame.getPlayer1().getPieceValue(m.getCapturedPiece());
                }
            }
        }
        updateCaptures();
        updateStatusText();
    }
}