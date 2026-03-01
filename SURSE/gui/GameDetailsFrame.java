package gui;

import chess.Game;
import chess.Move;
import chess.Player;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class GameDetailsFrame extends JFrame {

    public GameDetailsFrame(JFrame parent, Game game) {
        setTitle("Game Details - #" + game.getGameId());
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        getContentPane().setBackground(new Color(30, 40, 50));

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(52, 73, 94));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        JLabel title = new JLabel("GAME DETAILS - ID " + game.getGameId());
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        headerPanel.add(title);
        add(headerPanel, BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setOpaque(false);
        mainPanel.setPreferredSize(new Dimension(800, 750));

        mainPanel.add(createPlayerInfoPanel(game.getPlayer1(), game));
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        mainPanel.add(createPlayerInfoPanel(game.getPlayer2(), game));
        mainPanel.add(Box.createRigidArea(new Dimension(0, 40)));

        JLabel historyLabel = new JLabel("MOVE HISTORY");
        historyLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        historyLabel.setForeground(new Color(189, 195, 199));
        historyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(historyLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        JTextArea historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setBackground(new Color(25, 35, 45));
        historyArea.setForeground(new Color(236, 240, 241));
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 18));
        historyArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        List<Move> history = game.getMoveHistory();
        StringBuilder sb = new StringBuilder();
        if (history == null || history.isEmpty()) {
            sb.append("No moves recorded yet.");
        } else {
            for (int i = 0; i < history.size(); i++) {
                Move m = history.get(i);
                sb.append(String.format("%3d.  %-8s %-5s %s", (i + 1), m.getPlayerColor(), m.getFrom(), "→ " + m.getTo()));
                if (m.getCapturedPiece() != null) {
                    sb.append("   (captured: ").append(m.getCapturedPiece().type()).append(")");
                }
                sb.append("\n");
            }
        }
        historyArea.setText(sb.toString());

        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.setPreferredSize(new Dimension(800, 450));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(70, 80, 90), 2));
        mainPanel.add(scrollPane);

        centerWrapper.add(mainPanel);
        add(centerWrapper, BorderLayout.CENTER);

        JPanel southPanel = new JPanel();
        southPanel.setOpaque(false);
        southPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 50, 0));

        JButton backBtn = new JButton("BACK");
        backBtn.setPreferredSize(new Dimension(250, 55));
        backBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        backBtn.setBackground(new Color(52, 152, 219));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.addActionListener(e -> {
            new ActiveGamesFrame().setVisible(true);
            dispose();
        });

        southPanel.add(backBtn);
        add(southPanel, BorderLayout.SOUTH);
    }

    private JPanel createPlayerInfoPanel(Player p, Game g) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));
        panel.setMaximumSize(new Dimension(800, 70));
        panel.setBackground(new Color(44, 62, 80));

        JLabel nameLabel = new JLabel(p.getName().toUpperCase() + " (" + p.getColor() + ")");
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        nameLabel.setForeground(Color.WHITE);

        int currentMatchPoints = 0;
        if (g.getMoveHistory() != null) {
            for (Move m : g.getMoveHistory()) {
                if (m.getPlayerColor() == p.getColor() && m.getCapturedPiece() != null) {
                    currentMatchPoints += p.getPieceValue(m.getCapturedPiece());
                }
            }
        }

        JLabel pointsLabel = new JLabel("MATCH POINTS: " + currentMatchPoints);
        pointsLabel.setForeground(new Color(46, 204, 113));
        pointsLabel.setFont(new Font("SansSerif", Font.BOLD, 20));

        panel.add(nameLabel, BorderLayout.WEST);
        panel.add(pointsLabel, BorderLayout.EAST);
        return panel;
    }
}