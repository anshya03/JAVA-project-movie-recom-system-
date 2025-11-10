// src/com/yourcompany/movietracker/ui/ProfilePage.java
package com.yourcompany.movietracker.ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

import com.yourcompany.movietracker.dao.ProfileDAO;
import com.yourcompany.movietracker.model.Profile;

public class ProfilePage extends JFrame implements ActionListener {

    private int userId;
    private JTextArea bioArea;
    private JTextField locationField;
    private JButton saveButton;
    private JLabel messageLabel;

    private ProfileDAO profileDAO;

    // Soft harmonious color palette
    private final Color PRIMARY_COLOR = new Color(120, 144, 255);    // Soft blue
    private final Color SECONDARY_COLOR = new Color(186, 104, 200);  // Soft purple
    private final Color CARD_COLOR = new Color(255, 255, 255, 240);  // Soft white
    private final Color TEXT_COLOR = new Color(44, 47, 57);
    private final Color ACCENT_COLOR = new Color(255, 213, 79);      // Soft gold
    private final Color BUTTON_COLOR = new Color(103, 114, 229);     // Soft indigo
    private final Color BUTTON_TEXT_COLOR = Color.WHITE;

    public ProfilePage(int userId) {
        this.userId = userId;

        setTitle("User Profile");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(480, 500);
        setLocationRelativeTo(null);

        // Gradient background
        JPanel gradientPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, PRIMARY_COLOR, 0, getHeight(), SECONDARY_COLOR);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        gradientPanel.setOpaque(false);

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(new EmptyBorder(18, 0, 10, 0));

        JLabel logoLabel = new JLabel("🎬");
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 50));
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel appTitleLabel = new JLabel("MovieVerse");
        appTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        appTitleLabel.setForeground(ACCENT_COLOR);
        appTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(logoLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        headerPanel.add(appTitleLabel);

        gradientPanel.add(headerPanel, BorderLayout.NORTH);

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
        cardPanel.setMaximumSize(new Dimension(390, 370));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(14, 8, 14, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel bioLabel = new JLabel("Bio:");
        bioLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        bioLabel.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.NORTHWEST;
        cardPanel.add(bioLabel, gbc);

        bioArea = new JTextArea(5, 20);
        bioArea.setLineWrap(true);
        bioArea.setWrapStyleWord(true);
        bioArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        bioArea.setBackground(new Color(255, 255, 255, 245));
        bioArea.setForeground(TEXT_COLOR);
        JScrollPane bioScrollPane = new JScrollPane(bioArea);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0; gbc.weighty = 1.0;
        cardPanel.add(bioScrollPane, gbc);

        JLabel locationLabel = new JLabel("Location:");
        locationLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        locationLabel.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 1; gbc.weighty = 0.0; gbc.anchor = GridBagConstraints.WEST;
        cardPanel.add(locationLabel, gbc);

        locationField = new JTextField(20);
        locationField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        locationField.setBackground(new Color(255, 255, 255, 245));
        locationField.setForeground(TEXT_COLOR);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1.0;
        cardPanel.add(locationField, gbc);

        saveButton = createStyledButton("Save Profile", BUTTON_COLOR, BUTTON_TEXT_COLOR);
        saveButton.addActionListener(this);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(22, 5, 10, 5);
        cardPanel.add(saveButton, gbc);

        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        messageLabel.setForeground(Color.RED);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(5, 5, 5, 5);
        cardPanel.add(messageLabel, gbc);

        gradientPanel.add(cardPanel, BorderLayout.CENTER);
        setContentPane(gradientPanel);

        profileDAO = new ProfileDAO();
        loadProfileData();

        setVisible(true);
    }

    private JButton createStyledButton(String text, Color bgColor, Color fgColor) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(160, 45));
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
        if (e.getSource() == saveButton) {
            saveProfileData();
        }
    }

    private void loadProfileData() {
        try {
            Profile profile = profileDAO.getUserProfile(userId);
            if (profile != null) {
                bioArea.setText(profile.getBio());
                locationField.setText(profile.getLocation());
                messageLabel.setText("");
            } else {
                bioArea.setText("");
                locationField.setText("");
                messageLabel.setText("No profile found. Create one below.");
                messageLabel.setForeground(PRIMARY_COLOR);
            }
        } catch (SQLException ex) {
            messageLabel.setText("Error loading profile: " + ex.getMessage());
            messageLabel.setForeground(Color.RED);
            ex.printStackTrace();
        }
    }

    private void saveProfileData() {
        String bio = bioArea.getText();
        String location = locationField.getText();
        try {
            profileDAO.saveUserProfile(userId, bio, location);
            messageLabel.setText("Profile saved successfully.");
            messageLabel.setForeground(new Color(46, 125, 50));
        } catch (SQLException ex) {
            messageLabel.setText("Error saving profile: " + ex.getMessage());
            messageLabel.setForeground(Color.RED);
            ex.printStackTrace();
        }
    }
}