package gui;

import chess.Game;
import chess.Main;
import chess.User;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ActiveGamesFrame extends JFrame {
    private DefaultListModel<String> listModel;
    private JList<String> gamesList;

    public ActiveGamesFrame() {
        setTitle("Chess Master - Active Games");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        getContentPane().setBackground(new Color(30, 40, 50));

        JLabel titleLabel = new JLabel("Your Saved Games", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(40, 0, 20, 0));
        add(titleLabel, BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.setPreferredSize(new Dimension(800, 600));

        listModel = new DefaultListModel<>();
        populateGamesList();

        gamesList = new JList<>(listModel);
        gamesList.setBackground(new Color(25, 35, 45));
        gamesList.setForeground(Color.WHITE);
        gamesList.setFont(new Font("SansSerif", Font.PLAIN, 18));
        gamesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        gamesList.setFixedCellHeight(55);
        gamesList.setSelectionBackground(new Color(45, 100, 150));

        JScrollPane scrollPane = new JScrollPane(gamesList);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60, 70, 80), 2));
        scrollPane.getViewport().setBackground(new Color(25, 35, 45));

        contentPanel.add(scrollPane);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        JPanel buttonPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setMaximumSize(new Dimension(800, 50));

        JButton deleteBtn = new JButton("Delete");
        deleteBtn.setBackground(new Color(150, 40, 40));
        deleteBtn.setForeground(Color.WHITE);

        JButton loadBtn = new JButton("Continue");
        JButton detailsBtn = new JButton("Details");
        JButton backBtn = new JButton("Back");

        styleButton(loadBtn);
        styleButton(detailsBtn);
        styleButton(deleteBtn);
        styleButton(backBtn);

        buttonPanel.add(deleteBtn);
        buttonPanel.add(loadBtn);
        buttonPanel.add(detailsBtn);
        buttonPanel.add(backBtn);

        contentPanel.add(buttonPanel);
        centerWrapper.add(contentPanel);
        add(centerWrapper, BorderLayout.CENTER);

        loadBtn.addActionListener(e -> handleLoadGame());
        detailsBtn.addActionListener(e -> handleShowDetails());
        deleteBtn.addActionListener(e -> handleDeleteGame());
        backBtn.addActionListener(e -> {
            new MainMenuFrame().setVisible(true);
            dispose();
        });
    }

    private void styleButton(JButton b) {
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        if (b.getBackground().equals(UIManager.getColor("Button.background"))) {
            b.setBackground(new Color(45, 60, 80));
            b.setForeground(Color.WHITE);
        }
    }

    private void populateGamesList() {
        listModel.clear();
        User currentUser = Main.getInstance().getCurrentUser();
        List<Game> activeGames = currentUser.getActiveGames();

        if (activeGames == null || activeGames.isEmpty()) {
            listModel.addElement("No active games found.");
        } else {
            for (Game g : activeGames) {
                String p1Name = g.getPlayer1().getName();
                String p2Name = g.getPlayer2().getName();
                String opponentName = p1Name.equals(currentUser.getEmail()) ? p2Name : p1Name;
                listModel.addElement("Game #" + g.getGameId());
            }
        }
    }

    private void handleLoadGame() {
        int selectedIndex = gamesList.getSelectedIndex();
        if (selectedIndex != -1 && !listModel.get(selectedIndex).equals("No active games found.")) {
            Game selectedGame = Main.getInstance().getCurrentUser().getActiveGames().get(selectedIndex);
            new GameFrame(selectedGame).setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Please select a game!");
        }
    }

    private void handleShowDetails() {
        int selectedIndex = gamesList.getSelectedIndex();
        if (selectedIndex != -1 && !listModel.get(selectedIndex).equals("No active games found.")) {
            Game selectedGame = Main.getInstance().getCurrentUser().getActiveGames().get(selectedIndex);
            new GameDetailsFrame(this, selectedGame).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Select a game to see details!");
        }
    }

    private void handleDeleteGame() {
        int selectedIndex = gamesList.getSelectedIndex();
        if (selectedIndex != -1 && !listModel.get(selectedIndex).equals("No active games found.")) {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this game?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                User currentUser = Main.getInstance().getCurrentUser();

                Game gameToRemove = currentUser.getActiveGames().get(selectedIndex);
                Main.getInstance().getGames().remove((long) gameToRemove.getGameId());
                currentUser.getActiveGames().remove(selectedIndex);

                Main.getInstance().write();
                populateGamesList();

                JOptionPane.showMessageDialog(this, "Game deleted successfully!");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a game to delete!");
        }
    }
}