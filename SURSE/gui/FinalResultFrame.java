package gui;

import chess.Main;
import chess.User;
import javax.swing.*;
import java.awt.*;

public class FinalResultFrame extends JFrame {

    public FinalResultFrame(String resultText, int pointsChange) {
        setTitle("Chess Master - Game Summary");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setExtendedState(JFrame.MAXIMIZED_BOTH);

        User user = Main.getInstance().getCurrentUser();
        int xNou = user.getPoints();

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(33, 37, 43));

        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setOpaque(false);

        JLabel titleLabel = new JLabel(resultText.toUpperCase());
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 72));
        titleLabel.setForeground(pointsChange > 0 ? new Color(76, 175, 80) : new Color(231, 76, 60));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel matchPointsLabel = new JLabel((pointsChange >= 0 ? "+" : "") + pointsChange + " points in this match");
        matchPointsLabel.setFont(new Font("SansSerif", Font.PLAIN, 28));
        matchPointsLabel.setForeground(Color.LIGHT_GRAY);
        matchPointsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        matchPointsLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 40, 0));

        JPanel totalScoreBox = new JPanel();
        totalScoreBox.setBackground(new Color(44, 54, 64));
        totalScoreBox.setBorder(BorderFactory.createLineBorder(new Color(70, 80, 90), 3));
        totalScoreBox.setPreferredSize(new Dimension(500, 160));
        totalScoreBox.setMaximumSize(new Dimension(500, 160));
        totalScoreBox.setLayout(new BorderLayout());

        JLabel totalTitle = new JLabel("NEW TOTAL SCORE", SwingConstants.CENTER);
        totalTitle.setForeground(Color.GRAY);
        totalTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        totalTitle.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        JLabel totalValue = new JLabel(String.valueOf(xNou), SwingConstants.CENTER);
        totalValue.setFont(new Font("SansSerif", Font.BOLD, 65));
        totalValue.setForeground(Color.WHITE);

        totalScoreBox.add(totalTitle, BorderLayout.NORTH);
        totalScoreBox.add(totalValue, BorderLayout.CENTER);
        totalScoreBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton menuBtn = createStyledButton("BACK TO MAIN MENU", new Color(52, 152, 219));
        JButton closeBtn = createStyledButton("EXIT", new Color(60, 65, 75));

        menuBtn.addActionListener(e -> {
            dispose();
            new MainMenuFrame().setVisible(true);
        });

        closeBtn.addActionListener(e -> System.exit(0));

        container.add(titleLabel);
        container.add(matchPointsLabel);
        container.add(totalScoreBox);
        container.add(Box.createRigidArea(new Dimension(0, 60)));
        container.add(menuBtn);
        container.add(Box.createRigidArea(new Dimension(0, 15)));
        container.add(closeBtn);

        mainPanel.add(container);
        add(mainPanel);
    }

    private JButton createStyledButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(400, 60));
        btn.setMaximumSize(new Dimension(400, 60));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 18));
        btn.setBorder(BorderFactory.createEmptyBorder());
        return btn;
    }
}