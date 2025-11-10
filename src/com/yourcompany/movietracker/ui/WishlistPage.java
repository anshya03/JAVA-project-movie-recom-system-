// src/com/yourcompany/movietracker/ui/WishlistPage.java
package com.yourcompany.movietracker.ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;

import com.yourcompany.movietracker.dao.WishlistDAO;
import com.yourcompany.movietracker.model.Movie;

public class WishlistPage extends JFrame implements ActionListener {

    private int userId;
    private JPanel wishlistMoviesPanel;
    private WishlistDAO wishlistDAO;

    // UI Colors (matching other pages)
    private final Color PRIMARY_COLOR = new Color(120, 144, 255);    // Soft blue
    private final Color SECONDARY_COLOR = new Color(186, 104, 200);  // Soft purple
    private final Color CARD_COLOR = new Color(255, 255, 255, 240);  // Soft white
    private final Color TEXT_COLOR = new Color(44, 47, 57);
    private final Color ACCENT_COLOR = new Color(255, 213, 79);      // Soft gold
    private final Color BUTTON_COLOR = new Color(103, 114, 229);     // Soft indigo
    private final Color BUTTON_TEXT_COLOR = Color.WHITE;

    public WishlistPage(int userId) {
        this.userId = userId;

        setTitle("My Wishlist");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(540, 480);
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
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 44));
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel appTitleLabel = new JLabel("MovieVerse");
        appTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        appTitleLabel.setForeground(ACCENT_COLOR);
        appTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(logoLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        headerPanel.add(appTitleLabel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Wishlist movies panel inside a card
        JPanel cardPanel = new JPanel(new BorderLayout()) {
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
        cardPanel.setBorder(new EmptyBorder(18, 24, 18, 24));
        cardPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        wishlistMoviesPanel = new JPanel();
        wishlistMoviesPanel.setLayout(new BoxLayout(wishlistMoviesPanel, BoxLayout.Y_AXIS));
        wishlistMoviesPanel.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(wishlistMoviesPanel);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        cardPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(cardPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);

        wishlistDAO = new WishlistDAO();
        loadWishlistMovies();

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getActionCommand() != null) {
            try {
                int movieIdToRemove = Integer.parseInt(e.getActionCommand());
                removeFromWishlist(movieIdToRemove);
            } catch (NumberFormatException ex) {
                System.err.println("Error parsing movie ID: " + e.getActionCommand());
                ex.printStackTrace();
            }
        }
    }

    private JButton createStyledButton(String text, Color bgColor, Color fgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(fgColor);
        button.setBackground(bgColor);
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(bgColor.darker(), 2, true),
                new EmptyBorder(8, 18, 8, 18)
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

    private void loadWishlistMovies() {
        wishlistMoviesPanel.removeAll();
        wishlistMoviesPanel.revalidate();
        wishlistMoviesPanel.repaint();

        try {
            List<Movie> wishlistMovies = wishlistDAO.getUserWishlist(userId);

            if (wishlistMovies.isEmpty()) {
                JLabel emptyLabel = new JLabel("Your wishlist is empty.", SwingConstants.CENTER);
                emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 16));
                emptyLabel.setForeground(Color.GRAY);
                emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                wishlistMoviesPanel.add(Box.createVerticalGlue());
                wishlistMoviesPanel.add(emptyLabel);
                wishlistMoviesPanel.add(Box.createVerticalGlue());
            } else {
                for (Movie movie : wishlistMovies) {
                    JPanel movieEntryPanel = new JPanel(new BorderLayout(10, 0)) {
                        @Override
                        protected void paintComponent(Graphics g) {
                            super.paintComponent(g);
                            Graphics2D g2 = (Graphics2D) g;
                            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                            g2.setColor(CARD_COLOR);
                            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                        }
                    };
                    movieEntryPanel.setOpaque(false);
                    movieEntryPanel.setBorder(new CompoundBorder(
                            new LineBorder(new Color(220, 220, 220), 1, true),
                            new EmptyBorder(12, 18, 12, 18)
                    ));

                    JLabel movieLabel = new JLabel(
                            "<html><b>" + movie.getTitle() + "</b> (" + movie.getReleaseYear() + ")<br><span style='font-size:11px;color:gray;'>Genre: " + movie.getGenre() + "</span></html>"
                    );
                    movieLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
                    movieLabel.setForeground(TEXT_COLOR);
                    movieLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                    final int currentMovieId = movie.getMovieId();
                    movieLabel.addMouseListener(new java.awt.event.MouseAdapter() {
                        public void mouseClicked(java.awt.event.MouseEvent evt) {
                            SwingUtilities.invokeLater(() -> new MovieDetailsPage(userId, currentMovieId));
                        }
                        @Override
                        public void mouseEntered(java.awt.event.MouseEvent e) {
                            movieEntryPanel.setBackground(new Color(230, 240, 255, 180));
                        }
                        @Override
                        public void mouseExited(java.awt.event.MouseEvent e) {
                            movieEntryPanel.setBackground(CARD_COLOR);
                        }
                    });

                    JButton removeButton = createStyledButton("Remove", BUTTON_COLOR, BUTTON_TEXT_COLOR);
                    removeButton.setActionCommand(String.valueOf(movie.getMovieId()));
                    removeButton.addActionListener(this);

                    JPanel infoAndButtonPanel = new JPanel(new BorderLayout());
                    infoAndButtonPanel.setOpaque(false);
                    infoAndButtonPanel.add(movieLabel, BorderLayout.CENTER);
                    infoAndButtonPanel.add(removeButton, BorderLayout.EAST);

                    movieEntryPanel.add(infoAndButtonPanel, BorderLayout.CENTER);

                    wishlistMoviesPanel.add(movieEntryPanel);
                    wishlistMoviesPanel.add(Box.createRigidArea(new Dimension(0, 10)));
                }
            }

            wishlistMoviesPanel.revalidate();
            wishlistMoviesPanel.repaint();

        } catch (SQLException ex) {
            JLabel errorLabel = new JLabel("Error loading wishlist: " + ex.getMessage(), SwingConstants.CENTER);
            errorLabel.setForeground(Color.RED);
            wishlistMoviesPanel.add(errorLabel);
            ex.printStackTrace();
        }
    }

    private void removeFromWishlist(int movieIdToRemove) {
        try {
            boolean removed = wishlistDAO.removeFromWishlist(userId, movieIdToRemove);

            if (removed) {
                JOptionPane.showMessageDialog(this, "Movie removed from wishlist.", "Wishlist", JOptionPane.INFORMATION_MESSAGE);
                loadWishlistMovies();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to remove movie from wishlist.", "Wishlist Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Wishlist Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}