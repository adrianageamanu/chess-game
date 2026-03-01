package gui;

import chess.Main;
import chess.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginFrame extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton signInButton;
    private JButton createAccountButton;

    public LoginFrame() {
        setTitle("Chess Master - Welcome Back");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        ImagePanel leftPanel = new ImagePanel("input/ChessSet.jpg");
        leftPanel.setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("CHESS MASTER", SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 72));

        leftPanel.add(titleLabel, BorderLayout.CENTER);

        JPanel rightWrapper = new JPanel(new GridBagLayout());
        rightWrapper.setBackground(Color.WHITE);

        JPanel formContainer = new JPanel();
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setBackground(Color.WHITE);
        formContainer.setPreferredSize(new Dimension(400, 500));
        formContainer.setMaximumSize(new Dimension(400, 500));

        JLabel welcomeLabel = new JLabel("Welcome back!");
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        welcomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        emailField = new JTextField();
        emailField.setPreferredSize(new Dimension(400, 45));
        emailField.setMaximumSize(new Dimension(400, 45));
        emailField.setFont(new Font("SansSerif", Font.PLAIN, 16));

        passwordField = new JPasswordField();
        passwordField.setPreferredSize(new Dimension(400, 45));
        passwordField.setMaximumSize(new Dimension(400, 45));

        signInButton = new JButton("Sign In");
        signInButton.setBackground(new Color(40, 120, 40));
        signInButton.setForeground(Color.WHITE);
        signInButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        signInButton.setFocusPainted(false);
        signInButton.setMaximumSize(new Dimension(400, 50));
        signInButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        createAccountButton = new JButton("Create New Account");
        createAccountButton.setMaximumSize(new Dimension(400, 50));
        createAccountButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        createAccountButton.setFont(new Font("SansSerif", Font.PLAIN, 14));

        formContainer.add(welcomeLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 40)));

        formContainer.add(new JLabel("EMAIL ADDRESS"));
        formContainer.add(Box.createRigidArea(new Dimension(0, 15)));
        formContainer.add(emailField);

        formContainer.add(Box.createRigidArea(new Dimension(0, 25)));

        formContainer.add(new JLabel("PASSWORD"));
        formContainer.add(Box.createRigidArea(new Dimension(0, 15)));
        formContainer.add(passwordField);

        formContainer.add(Box.createRigidArea(new Dimension(0, 40)));

        formContainer.add(signInButton);
        formContainer.add(Box.createRigidArea(new Dimension(0, 15)));
        formContainer.add(createAccountButton);

        rightWrapper.add(formContainer);

        mainPanel.add(leftPanel);
        mainPanel.add(rightWrapper);
        add(mainPanel);

        setupActions();
    }

    private void setupActions() {
        signInButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String email = emailField.getText();
                String pass = new String(passwordField.getPassword());
                User u = Main.getInstance().login(email, pass);
                if (u != null) {
                    new MainMenuFrame().setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(LoginFrame.this, "Invalid email or password!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        createAccountButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String email = emailField.getText();
                String pass = new String(passwordField.getPassword());
                if (email.isEmpty() || pass.isEmpty()) {
                    JOptionPane.showMessageDialog(LoginFrame.this, "Please fill in all fields!");
                    return;
                }
                if (Main.getInstance().newAccount(email, pass) != null) {
                    JOptionPane.showMessageDialog(LoginFrame.this, "Account created successfully!");
                } else {
                    JOptionPane.showMessageDialog(LoginFrame.this, "Email already exists!");
                }
            }
        });
    }

    class ImagePanel extends JPanel {
        private Image backgroundImage;

        public ImagePanel(String path) {
            this.backgroundImage = new ImageIcon(path).getImage();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);

            g2d.setColor(new Color(0, 0, 0, 100));
            g2d.fillRect(0, 0, getWidth(), getHeight());

            g2d.dispose();
        }
    }
}