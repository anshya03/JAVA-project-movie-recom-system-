
        package com.yourcompany.movietracker.ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import com.yourcompany.movietracker.dao.UserDAO;

public class LoginPage extends JFrame implements ActionListener {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JLabel messageLabel;

    private UserDAO userDAO;

    // Soft harmonious color palette
    private final Color PRIMARY_COLOR = new Color(120, 144, 255);    // Soft blue
    private final Color SECONDARY_COLOR = new Color(186, 104, 200);  // Soft purple
    private final Color CARD_COLOR = new Color(255, 255, 255, 240);  // Soft white
    private final Color TEXT_COLOR = new Color(44, 47, 57);
    private final Color ACCENT_COLOR = new Color(255, 213, 79);      // Soft gold
    private final Color BUTTON_COLOR = new Color(103, 114, 229);     // Soft indigo
    private final Color BUTTON_TEXT_COLOR = Color.WHITE;

    public LoginPage() {
        setTitle("MovieVerse Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 650);
        setLocationRelativeTo(null);

        // Gradient background panel
        JPanel gradientPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, PRIMARY_COLOR, 0, getHeight(), SECONDARY_COLOR);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        gradientPanel.setLayout(new BoxLayout(gradientPanel, BoxLayout.Y_AXIS));
        gradientPanel.setBorder(new EmptyBorder(35, 35, 35, 35));

        // Movie icon
        JLabel logoLabel = new JLabel("🎬");
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 70));
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        gradientPanel.add(logoLabel);
        gradientPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Title
        JLabel titleLabel = new JLabel("MovieVerse");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(ACCENT_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        gradientPanel.add(titleLabel);

        // Subtitle
        JLabel subtitleLabel = new JLabel("Your gateway to the world of movies");
        subtitleLabel.setFont(new Font("Segoe UI", Font.ITALIC, 15));
        subtitleLabel.setForeground(Color.WHITE);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        gradientPanel.add(subtitleLabel);

        // Movie quote
        JLabel quoteLabel = new JLabel("\"May the films be ever in your favor.\"");
        quoteLabel.setFont(new Font("Georgia", Font.ITALIC, 14));
        quoteLabel.setForeground(ACCENT_COLOR);
        quoteLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        gradientPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        gradientPanel.add(quoteLabel);
        gradientPanel.add(Box.createRigidArea(new Dimension(0, 30)));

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
        cardPanel.setBorder(new EmptyBorder(32, 32, 32, 32));
        cardPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.setMaximumSize(new Dimension(390, 370));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 5, 12, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        usernameLabel.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        cardPanel.add(usernameLabel, gbc);

        usernameField = createStyledTextField();
        gbc.gridy = 1;
        cardPanel.add(usernameField, gbc);

        // Password
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        passwordLabel.setForeground(TEXT_COLOR);
        gbc.gridy = 2;
        cardPanel.add(passwordLabel, gbc);

        passwordField = createStyledPasswordField();
        gbc.gridy = 3;
        cardPanel.add(passwordField, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 18, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(24, 0, 10, 0));

        loginButton = createStyledButton("Login", BUTTON_COLOR, BUTTON_TEXT_COLOR);
        registerButton = createStyledButton("Register", ACCENT_COLOR, TEXT_COLOR);

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        gbc.gridy = 4;
        gbc.insets = new Insets(24, 5, 10, 5);
        cardPanel.add(buttonPanel, gbc);

        // Message Label
        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridy = 5;
        cardPanel.add(messageLabel, gbc);

        gradientPanel.add(cardPanel);

        setContentPane(gradientPanel);
        userDAO = new UserDAO();
        setVisible(true);
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(20);
        field.setPreferredSize(new Dimension(300, 42));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(200, 200, 200), 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        field.setBackground(new Color(255, 255, 255, 245));
        field.setForeground(TEXT_COLOR);
        addFocusListener(field);
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField(20);
        field.setPreferredSize(new Dimension(300, 42));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(200, 200, 200), 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        field.setBackground(new Color(255, 255, 255, 245));
        field.setForeground(TEXT_COLOR);
        addFocusListener(field);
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

        button.addActionListener(this);
        return button;
    }

    private void addFocusListener(JComponent component) {
        component.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                component.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(ACCENT_COLOR, 2, true),
                        new EmptyBorder(6, 12, 6, 12)
                ));
            }
            @Override
            public void focusLost(FocusEvent e) {
                component.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(200, 200, 200), 1, true),
                        new EmptyBorder(6, 12, 6, 12)
                ));
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            performLogin();
        } else if (e.getSource() == registerButton) {
            openRegistrationPage();
        }
    }

    private void performLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter username and password.");
            messageLabel.setForeground(Color.RED);
            return;
        }

        try {
            int userId = userDAO.authenticateUser(username, password);
            if (userId != -1) {
                messageLabel.setText("Login successful!");
                messageLabel.setForeground(new Color(46, 125, 50));
                dispose();
                SwingUtilities.invokeLater(() -> new HomePage(userId));
            } else {
                messageLabel.setText("Invalid username or password.");
                messageLabel.setForeground(Color.RED);
            }
        } catch (SQLException ex) {
            messageLabel.setText("Database error: " + ex.getMessage());
            messageLabel.setForeground(Color.RED);
            ex.printStackTrace();
        }
    }

    private void openRegistrationPage() {
        SwingUtilities.invokeLater(() -> new RegistrationPage());
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new LoginPage());
    }
}