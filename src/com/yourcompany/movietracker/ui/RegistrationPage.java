// src/com/yourcompany/movietracker/ui/RegistrationPage.java
package com.yourcompany.movietracker.ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

import com.yourcompany.movietracker.dao.UserDAO;

public class RegistrationPage extends JFrame implements ActionListener {

    private JTextField usernameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton registerButton;
    private JButton backButton;
    private JLabel messageLabel;

    private UserDAO userDAO;

    // UI Colors (matching other pages)
    private final Color PRIMARY_COLOR = new Color(120, 144, 255);    // Soft blue
    private final Color SECONDARY_COLOR = new Color(186, 104, 200);  // Soft purple
    private final Color CARD_COLOR = new Color(255, 255, 255, 240);  // Soft white
    private final Color TEXT_COLOR = new Color(44, 47, 57);
    private final Color ACCENT_COLOR = new Color(255, 213, 79);      // Soft gold
    private final Color BUTTON_COLOR = new Color(103, 114, 229);     // Soft indigo
    private final Color BUTTON_TEXT_COLOR = Color.WHITE;

    public RegistrationPage() {
        setTitle("Register - MovieVerse");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(460, 480);
        setLocationRelativeTo(null);

        // Gradient background
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, PRIMARY_COLOR, 0, getHeight(), SECONDARY_COLOR);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setOpaque(false);

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(new EmptyBorder(18, 0, 10, 0));

        JLabel logoLabel = new JLabel("🎬");
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel appTitleLabel = new JLabel("MovieVerse");
        appTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        appTitleLabel.setForeground(ACCENT_COLOR);
        appTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(logoLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        headerPanel.add(appTitleLabel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Card panel for form
        JPanel cardPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Drop shadow
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.13f));
                g2.setColor(Color.BLACK);
                g2.fillRoundRect(8, 8, getWidth() - 16, getHeight() - 16, 24, 24);
                // Card
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.98f));
                g2.setColor(CARD_COLOR);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
            }
        };
        cardPanel.setOpaque(false);
        cardPanel.setBorder(new EmptyBorder(28, 32, 28, 32));
        cardPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 8, 12, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        usernameLabel.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        cardPanel.add(usernameLabel, gbc);

        usernameField = createStyledTextField();
        gbc.gridx = 1; gbc.gridy = 0; cardPanel.add(usernameField, gbc);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        emailLabel.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 1; cardPanel.add(emailLabel, gbc);

        emailField = createStyledTextField();
        gbc.gridx = 1; gbc.gridy = 1; cardPanel.add(emailField, gbc);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passwordLabel.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 2; cardPanel.add(passwordLabel, gbc);

        passwordField = createStyledPasswordField();
        gbc.gridx = 1; gbc.gridy = 2; cardPanel.add(passwordField, gbc);

        JLabel confirmPasswordLabel = new JLabel("Confirm Password:");
        confirmPasswordLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        confirmPasswordLabel.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 3; cardPanel.add(confirmPasswordLabel, gbc);

        confirmPasswordField = createStyledPasswordField();
        gbc.gridx = 1; gbc.gridy = 3; cardPanel.add(confirmPasswordField, gbc);

        // Button panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 18, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(18, 0, 10, 0));
        registerButton = createStyledButton("Register", BUTTON_COLOR, BUTTON_TEXT_COLOR);
        backButton = createStyledButton("Back to Login", ACCENT_COLOR, TEXT_COLOR);
        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        cardPanel.add(buttonPanel, gbc);

        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridy = 5;
        cardPanel.add(messageLabel, gbc);

        mainPanel.add(cardPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);

        userDAO = new UserDAO();

        registerButton.addActionListener(this);
        backButton.addActionListener(this);

        setVisible(true);
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(20);
        field.setPreferredSize(new Dimension(220, 38));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(200, 200, 200), 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        field.setBackground(new Color(255, 255, 255, 245));
        field.setForeground(TEXT_COLOR);
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField(20);
        field.setPreferredSize(new Dimension(220, 38));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(200, 200, 200), 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        field.setBackground(new Color(255, 255, 255, 245));
        field.setForeground(TEXT_COLOR);
        return field;
    }

    private JButton createStyledButton(String text, Color bgColor, Color fgColor) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(140, 45));
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setForeground(fgColor);
        button.setBackground(bgColor);
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(bgColor.darker(), 2, true),
                new EmptyBorder(10, 15, 10, 15)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setContentAreaFilled(false);
        button.setOpaque(true);

        // Rounded corners
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(button.getBackground());
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 20, 20);
                super.paint(g, c);
                g2.dispose();
            }
        });

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
        return button;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == registerButton) {
            performRegistration();
        } else if (e.getSource() == backButton) {
            dispose();
        }
    }

    private void performRegistration() {
        String username = usernameField.getText();
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            messageLabel.setText("All fields are required.");
            messageLabel.setForeground(Color.RED);
            return;
        }

        if (!password.equals(confirmPassword)) {
            messageLabel.setText("Passwords do not match.");
            messageLabel.setForeground(Color.RED);
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            messageLabel.setText("Invalid email format.");
            messageLabel.setForeground(Color.RED);
            return;
        }

        String hashedPassword = password; // INSECURE: HASH THIS IN PRODUCTION

        try {
            if (userDAO.userExists(username, email)) {
                messageLabel.setForeground(Color.RED);
                messageLabel.setText("Username or email already exists.");
                return;
            }

            int newUserId = userDAO.registerUser(username, email, hashedPassword);

            if (newUserId != -1) {
                messageLabel.setForeground(new Color(46, 125, 50));
                messageLabel.setText("Registration successful! You can now log in.");
                usernameField.setText("");
                emailField.setText("");
                passwordField.setText("");
                confirmPasswordField.setText("");
            } else {
                messageLabel.setForeground(Color.RED);
                messageLabel.setText("Registration failed. Please try again.");
            }

        } catch (SQLException ex) {
            if (ex.getSQLState() != null && ex.getSQLState().startsWith("23")) {
                messageLabel.setForeground(Color.RED);
                messageLabel.setText("Username or email already exists (database constraint).");
            } else {
                messageLabel.setForeground(Color.RED);
                messageLabel.setText("Database error during registration: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }
}