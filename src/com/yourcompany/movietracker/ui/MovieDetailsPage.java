package com.yourcompany.movietracker.ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;

import com.yourcompany.movietracker.dao.MovieDAO;
import com.yourcompany.movietracker.dao.ReviewDAO;
import com.yourcompany.movietracker.dao.WishlistDAO;
import com.yourcompany.movietracker.model.Review;

public class MovieDetailsPage extends JFrame implements ActionListener {

    private int loggedInUserId;
    private int movieId;
    private JLabel titleLabel;
    private JLabel genreYearLabel;
    private JLabel durationLabel;
    private JTextArea synopsisArea;
    private JButton addToWishlistButton;
    private JLabel averageRatingLabel;
    private JSpinner ratingSpinner;
    private JTextArea reviewTextArea;
    private JButton submitReviewButton;
    private JLabel reviewMessageLabel;
    private JPanel reviewsPanel;

    private MovieDAO movieDAO;
    private ReviewDAO reviewDAO;
    private WishlistDAO wishlistDAO;

    // Color palette
    private final Color PRIMARY_COLOR = new Color(120, 144, 255);
    private final Color SECONDARY_COLOR = new Color(186, 104, 200);
    private final Color CARD_COLOR = new Color(255, 255, 255, 240);
    private final Color TEXT_COLOR = new Color(44, 47, 57);
    private final Color ACCENT_COLOR = new Color(255, 213, 79);
    private final Color BUTTON_COLOR = new Color(103, 114, 229);
    private final Color BUTTON_TEXT_COLOR = Color.WHITE;

    public MovieDetailsPage(int userId, int movieId) {
        this.loggedInUserId = userId;
        this.movieId = movieId;

        setTitle("Movie Details");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 700);
        setLocationRelativeTo(null);

        movieDAO = new MovieDAO();
        reviewDAO = new ReviewDAO();
        wishlistDAO = new WishlistDAO();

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
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 44));
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel appTitleLabel = new JLabel("MovieVerse");
        appTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        appTitleLabel.setForeground(ACCENT_COLOR);
        appTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(logoLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        headerPanel.add(appTitleLabel);
        gradientPanel.add(headerPanel, BorderLayout.NORTH);

        // Movie Info Card
        JPanel movieInfoCard = createCardPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        titleLabel = new JLabel("Title: Loading...");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        movieInfoCard.add(titleLabel, gbc);

        genreYearLabel = new JLabel("Genre: Loading... | Year: Loading...");
        genreYearLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        genreYearLabel.setForeground(TEXT_COLOR);
        gbc.gridy = 1;
        movieInfoCard.add(genreYearLabel, gbc);

        durationLabel = new JLabel("Duration: Loading...");
        durationLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        durationLabel.setForeground(TEXT_COLOR);
        gbc.gridy = 2;
        movieInfoCard.add(durationLabel, gbc);

        averageRatingLabel = new JLabel("Average Rating: N/A");
        averageRatingLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        averageRatingLabel.setForeground(ACCENT_COLOR);
        gbc.gridy = 3; gbc.gridwidth = 1;
        movieInfoCard.add(averageRatingLabel, gbc);

        addToWishlistButton = createStyledButton("Add to Wishlist", BUTTON_COLOR, BUTTON_TEXT_COLOR);
        addToWishlistButton.addActionListener(this);
        gbc.gridx = 1; gbc.gridy = 3; gbc.anchor = GridBagConstraints.EAST;
        movieInfoCard.add(addToWishlistButton, gbc);

        gradientPanel.add(movieInfoCard, BorderLayout.WEST);

        // Center Split: Synopsis and Review Submission
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 18, 0));
        centerPanel.setOpaque(false);

        // Synopsis Card (smaller, top-aligned)
        JPanel synopsisCard = createCardPanel(new BorderLayout());
        synopsisCard.setBorder(new CompoundBorder(
                synopsisCard.getBorder(),
                new EmptyBorder(10, 10, 10, 10)
        ));
        synopsisCard.setMaximumSize(new Dimension(340, 120));
        synopsisCard.setPreferredSize(new Dimension(340, 120));
        synopsisCard.setAlignmentY(Component.TOP_ALIGNMENT);

        JLabel synopsisLabel = new JLabel("Synopsis");
        synopsisLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        synopsisLabel.setForeground(ACCENT_COLOR);
        synopsisCard.add(synopsisLabel, BorderLayout.NORTH);

        synopsisArea = new JTextArea();
        synopsisArea.setEditable(false);
        synopsisArea.setLineWrap(true);
        synopsisArea.setWrapStyleWord(true);
        synopsisArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        synopsisArea.setForeground(TEXT_COLOR);
        synopsisArea.setBackground(new Color(255, 255, 255, 0));
        synopsisArea.setRows(3); // Show only a few lines

        JScrollPane synopsisScrollPane = new JScrollPane(synopsisArea);
        synopsisScrollPane.setBorder(null);
        synopsisScrollPane.setPreferredSize(new Dimension(320, 60));
        synopsisCard.add(synopsisScrollPane, BorderLayout.CENTER);

        // Review Submission Card
        JPanel reviewCard = createCardPanel(new BorderLayout());
        reviewCard.setBorder(new CompoundBorder(
                reviewCard.getBorder(),
                new EmptyBorder(10, 10, 10, 10)
        ));
        JLabel reviewLabel = new JLabel("Submit Your Review");
        reviewLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        reviewLabel.setForeground(ACCENT_COLOR);
        reviewCard.add(reviewLabel, BorderLayout.NORTH);

        JPanel reviewInputPanel = new JPanel(new GridBagLayout());
        reviewInputPanel.setOpaque(false);
        GridBagConstraints reviewGbc = new GridBagConstraints();
        reviewGbc.insets = new Insets(6, 6, 6, 6);
        reviewGbc.fill = GridBagConstraints.HORIZONTAL;
        reviewGbc.anchor = GridBagConstraints.WEST;

        JLabel ratingLabel = new JLabel("Your Rating (0.0 - 10.0):");
        ratingLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        ratingLabel.setForeground(TEXT_COLOR);
        reviewGbc.gridx = 0; reviewGbc.gridy = 0;
        reviewInputPanel.add(ratingLabel, reviewGbc);

        SpinnerNumberModel ratingModel = new SpinnerNumberModel(5.0, 0.0, 10.0, 0.5);
        ratingSpinner = new JSpinner(ratingModel);
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(ratingSpinner, "0.0");
        ratingSpinner.setEditor(editor);
        ratingSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        reviewGbc.gridx = 1;
        reviewInputPanel.add(ratingSpinner, reviewGbc);

        JLabel reviewTextLabel = new JLabel("Your Review:");
        reviewTextLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        reviewTextLabel.setForeground(TEXT_COLOR);
        reviewGbc.gridx = 0; reviewGbc.gridy = 1; reviewGbc.gridwidth = 2;
        reviewInputPanel.add(reviewTextLabel, reviewGbc);

        reviewTextArea = new JTextArea(4, 20);
        reviewTextArea.setLineWrap(true);
        reviewTextArea.setWrapStyleWord(true);
        reviewTextArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        reviewTextArea.setForeground(TEXT_COLOR);
        JScrollPane reviewScrollPane = new JScrollPane(reviewTextArea);
        reviewScrollPane.setBorder(null);
        reviewGbc.gridy = 2;
        reviewInputPanel.add(reviewScrollPane, reviewGbc);

        submitReviewButton = createStyledButton("Submit Review", BUTTON_COLOR, BUTTON_TEXT_COLOR);
        submitReviewButton.addActionListener(this);
        reviewGbc.gridy = 3; reviewGbc.gridwidth = 2; reviewGbc.anchor = GridBagConstraints.CENTER;
        reviewInputPanel.add(submitReviewButton, reviewGbc);

        reviewMessageLabel = new JLabel("", SwingConstants.CENTER);
        reviewMessageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        reviewGbc.gridy = 4;
        reviewInputPanel.add(reviewMessageLabel, reviewGbc);

        reviewCard.add(reviewInputPanel, BorderLayout.CENTER);

        centerPanel.add(synopsisCard);
        centerPanel.add(reviewCard);
        gradientPanel.add(centerPanel, BorderLayout.CENTER);

        // Reviews Card (South)
        JPanel reviewsCard = createCardPanel(new BorderLayout());
        reviewsCard.setBorder(new CompoundBorder(
                reviewsCard.getBorder(),
                new EmptyBorder(10, 10, 10, 10)
        ));
        JLabel reviewsLabel = new JLabel("Reviews");
        reviewsLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        reviewsLabel.setForeground(ACCENT_COLOR);
        reviewsCard.add(reviewsLabel, BorderLayout.NORTH);

        reviewsPanel = new JPanel();
        reviewsPanel.setLayout(new BoxLayout(reviewsPanel, BoxLayout.Y_AXIS));
        reviewsPanel.setOpaque(false);
        JScrollPane reviewsScrollPane = new JScrollPane(reviewsPanel);
        reviewsScrollPane.setBorder(null);
        reviewsCard.add(reviewsScrollPane, BorderLayout.CENTER);

        gradientPanel.add(reviewsCard, BorderLayout.SOUTH);

        setContentPane(gradientPanel);

        // Load data
        loadMovieDetails();
        loadReviews();
        calculateAndDisplayAverageRating();

        setVisible(true);
    }

    private JPanel createCardPanel(LayoutManager layout) {
        JPanel card = new JPanel(layout) {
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
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(18, 18, 18, 18));
        return card;
    }

    private JButton createStyledButton(String text, Color bgColor, Color fgColor) {
        JButton button = new JButton(text);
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
        if (e.getSource() == submitReviewButton) {
            submitReview();
        } else if (e.getSource() == addToWishlistButton) {
            addToWishlist();
        }
    }

    // --- The following methods are unchanged (backend logic) ---

    private void loadMovieDetails() {
        try {
            com.yourcompany.movietracker.model.Movie movie = movieDAO.getMovieById(movieId);

            if (movie != null) {
                titleLabel.setText("Title: " + movie.getTitle());
                genreYearLabel.setText("Genre: " + movie.getGenre() + " | Year: " + movie.getReleaseYear());
                durationLabel.setText("Duration: " + movie.getDuration());
                synopsisArea.setText(movie.getSynopsis());
            } else {
                titleLabel.setText("Error: Movie not found.");
                genreYearLabel.setText("");
                durationLabel.setText("");
                synopsisArea.setText("Could not load movie details.");
            }

        } catch (SQLException ex) {
            titleLabel.setText("Error loading movie details.");
            synopsisArea.setText("Database error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void submitReview() {
        double rating = (Double) ratingSpinner.getValue();
        String reviewText = reviewTextArea.getText().trim();

        if (reviewText.isEmpty()) {
            reviewMessageLabel.setText("Review text cannot be empty.");
            reviewMessageLabel.setForeground(Color.RED);
            return;
        }

        try {
            int existingReviewId = reviewDAO.getUserReviewIdForMovie(loggedInUserId, movieId);

            if (existingReviewId != -1) {
                boolean updated = reviewDAO.updateReview(existingReviewId, rating, reviewText);
                if (updated) {
                    reviewMessageLabel.setText("Your review has been updated.");
                    reviewMessageLabel.setForeground(Color.GREEN);
                } else {
                    reviewMessageLabel.setText("Failed to update your review.");
                    reviewMessageLabel.setForeground(Color.RED);
                }

            } else {
                int newReviewId = reviewDAO.insertReview(loggedInUserId, movieId, rating, reviewText);
                if (newReviewId != -1) {
                    reviewMessageLabel.setText("Your review has been submitted.");
                    reviewMessageLabel.setForeground(Color.GREEN);
                    reviewTextArea.setText("");
                } else {
                    reviewMessageLabel.setText("Failed to submit your review.");
                    reviewMessageLabel.setForeground(Color.RED);
                }
            }

            loadReviews();
            calculateAndDisplayAverageRating();

        } catch (SQLException ex) {
            reviewMessageLabel.setText("Database error: " + ex.getMessage());
            reviewMessageLabel.setForeground(Color.RED);
            ex.printStackTrace();
        }
    }

    private void loadReviews() {
        reviewsPanel.removeAll();
        reviewsPanel.revalidate();
        reviewsPanel.repaint();

        try {
            List<Review> reviews = reviewDAO.getReviewsForMovie(movieId);

            if (reviews.isEmpty()) {
                JLabel emptyLabel = new JLabel("No reviews yet. Be the first to review!", SwingConstants.CENTER);
                emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
                emptyLabel.setForeground(Color.GRAY);
                reviewsPanel.add(emptyLabel);
            } else {
                for (Review review : reviews) {
                    JPanel reviewEntryPanel = new JPanel(new BorderLayout()) {
                        @Override
                        protected void paintComponent(Graphics g) {
                            super.paintComponent(g);
                            Graphics2D g2 = (Graphics2D) g;
                            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                            g2.setColor(new Color(255, 255, 255, 220));
                            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                        }
                    };
                    reviewEntryPanel.setOpaque(false);
                    reviewEntryPanel.setBorder(new CompoundBorder(
                            new LineBorder(new Color(220, 220, 220), 1, true),
                            new EmptyBorder(8, 14, 8, 14)
                    ));

                    JLabel reviewerInfoLabel = new JLabel("By: " + review.getUsername() + " | Rating: " + String.format("%.1f/10.0", review.getRating()) + " | On: " + review.getCreatedAt());
                    reviewerInfoLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    reviewerInfoLabel.setForeground(TEXT_COLOR);
                    reviewEntryPanel.add(reviewerInfoLabel, BorderLayout.NORTH);

                    JTextArea reviewContentArea = new JTextArea(review.getReviewText());
                    reviewContentArea.setEditable(false);
                    reviewContentArea.setLineWrap(true);
                    reviewContentArea.setWrapStyleWord(true);
                    reviewContentArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    reviewContentArea.setForeground(TEXT_COLOR);
                    reviewContentArea.setBackground(new Color(255, 255, 255, 0));
                    reviewEntryPanel.add(reviewContentArea, BorderLayout.CENTER);

                    reviewsPanel.add(reviewEntryPanel);
                    reviewsPanel.add(Box.createRigidArea(new Dimension(0, 8)));
                }
            }

            reviewsPanel.revalidate();
            reviewsPanel.repaint();

        } catch (SQLException ex) {
            JLabel errorLabel = new JLabel("Error loading reviews: " + ex.getMessage(), SwingConstants.CENTER);
            errorLabel.setForeground(Color.RED);
            reviewsPanel.add(errorLabel);
            ex.printStackTrace();
        }
    }

    private void calculateAndDisplayAverageRating() {
        try {
            double averageRating = reviewDAO.getAverageRatingForMovie(movieId);
            List<Review> reviews = reviewDAO.getReviewsForMovie(movieId);

            if (reviews.isEmpty()) {
                averageRatingLabel.setText("Average Rating: N/A");
            } else {
                String formattedRating = String.format("%.1f", averageRating);
                averageRatingLabel.setText("Average Rating: " + formattedRating + "/10.0");
            }

        } catch (SQLException ex) {
            averageRatingLabel.setText("Error loading average rating");
            ex.printStackTrace();
        }
    }

    private void addToWishlist() {
        try {
            boolean isInWishlist = wishlistDAO.isInWishlist(loggedInUserId, movieId);

            if (isInWishlist) {
                JOptionPane.showMessageDialog(this, "This movie is already in your wishlist.", "Wishlist", JOptionPane.INFORMATION_MESSAGE);
            } else {
                boolean added = wishlistDAO.addToWishlist(loggedInUserId, movieId);

                if (added) {
                    JOptionPane.showMessageDialog(this, "Movie added to wishlist!", "Wishlist", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add movie to wishlist.", "Wishlist Error", JOptionPane.ERROR_MESSAGE);
                }
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Wishlist Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}