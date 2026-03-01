package gui;

import chess.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainMenuFrame extends JFrame {

    public MainMenuFrame() {
        User user = Main.getInstance().getCurrentUser();

        setTitle("Chess Master - Main Menu");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 40, 50));
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(20, 30, 40));
        header.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JLabel logoLabel = new JLabel("Chess Master");
        logoLabel.setForeground(Color.WHITE);
        logoLabel.setFont(new Font("Serif", Font.BOLD, 22));

        JLabel userLabel = new JLabel(user.getEmail() + "  ●");
        userLabel.setForeground(Color.WHITE);

        header.add(logoLabel, BorderLayout.WEST);
        header.add(userLabel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);
        centerPanel.setMaximumSize(new Dimension(600, 600));

        JPanel statsPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        statsPanel.setOpaque(false);
        statsPanel.setMaximumSize(new Dimension(600, 120));

        statsPanel.add(createStatCard("★ " + user.getPoints(), "Total Points"));
        statsPanel.add(createStatCard("♟ " + user.getActiveGames().size(), "Active Games"));

        centerPanel.add(statsPanel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 50)));

        JButton newGameBtn = createMenuButton("New Game", "Start a new match against the computer");
        JButton continueBtn = createMenuButton("Continue Game", "Resume a game in progress");
        JButton logoutBtn = createMenuButton("Logout", "Return to login screen");

        centerPanel.add(newGameBtn);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        centerPanel.add(continueBtn);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        centerPanel.add(logoutBtn);

        centerWrapper.add(centerPanel);
        add(centerWrapper, BorderLayout.CENTER);

        newGameBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JTextField aliasField = new JTextField(15);
                aliasField.setText("Player1");

                String[] colors = {"WHITE", "BLACK"};
                JComboBox<String> colorBox = new JComboBox<String>(colors);

                JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
                panel.add(new JLabel("Enter your Alias (displayed in game):"));
                panel.add(aliasField);
                panel.add(Box.createRigidArea(new Dimension(0, 10)));
                panel.add(new JLabel("Choose your Color:"));
                panel.add(colorBox);

                int result = JOptionPane.showConfirmDialog(
                        MainMenuFrame.this,
                        panel,
                        "New Game Configuration",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                );

                if (result == JOptionPane.OK_OPTION) {
                    String alias = aliasField.getText().trim();
                    if (alias.isEmpty()) alias = "Player1";

                    Colors chosenColor = Colors.valueOf((String) colorBox.getSelectedItem());
                    Colors computerColor = (chosenColor == Colors.WHITE) ? Colors.BLACK : Colors.WHITE;

                    Player human = new Player(user.getEmail(), chosenColor);
                    Player computer = new Player("computer", computerColor);

                    int gameId = (int) Main.getInstance().getNextGameId();
                    Game newGame = new Game(gameId, human, computer);

                    user.addGame(newGame);
                    Main.getInstance().getGames().put((long) gameId, newGame);

                    GameFrame gameWindow = new GameFrame(newGame, alias);
                    gameWindow.setVisible(true);
                    dispose();
                }
            }
        });

        continueBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ActiveGamesFrame().setVisible(true);
                dispose();
            }
        });

        logoutBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Main.getInstance().write();
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
    }

    private JPanel createStatCard(String val, String desc) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(new Color(40, 50, 65));
        card.setBorder(BorderFactory.createLineBorder(new Color(60, 70, 85), 2));

        JLabel valLabel = new JLabel(val, SwingConstants.CENTER);
        valLabel.setForeground(Color.WHITE);
        valLabel.setFont(new Font("SansSerif", Font.BOLD, 28));

        JLabel descLabel = new JLabel(desc, SwingConstants.CENTER);
        descLabel.setForeground(new Color(150, 160, 170));

        card.add(valLabel);
        card.add(descLabel);
        return card;
    }

    private JButton createMenuButton(String title, String subtitle) {
        JButton btn = new JButton();
        btn.setLayout(new BoxLayout(btn, BoxLayout.Y_AXIS));
        btn.setMaximumSize(new Dimension(600, 85));
        btn.setPreferredSize(new Dimension(600, 85));
        btn.setBackground(new Color(45, 55, 70));
        btn.setFocusPainted(false);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);

        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 80, 95), 1),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));

        JLabel tLabel = new JLabel(title);
        tLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        tLabel.setForeground(Color.WHITE);
        tLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sLabel = new JLabel(subtitle);
        sLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sLabel.setForeground(new Color(160, 170, 180));
        sLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        btn.add(tLabel);
        btn.add(Box.createRigidArea(new Dimension(0, 2)));
        btn.add(sLabel);

        return btn;
    }
}