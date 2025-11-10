
        package com.yourcompany.movietracker.ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;
import com.yourcompany.movietracker.dao.MovieDAO;
import com.yourcompany.movietracker.dao.WishlistDAO;
import com.yourcompany.movietracker.model.Movie;

public class HomePage extends JFrame implements ActionListener {

    private int loggedInUserId;
    private JTextField searchField;
    private JButton searchButton;
    private JComboBox<String> genreFilter;
    private JComboBox<String> sortComboBox;
    private JButton profileButton;
    private JButton wishlistButton;
    private JButton backButton;
    private JPanel moviesPanel;

    private MovieDAO movieDAO;
    private WishlistDAO wishlistDAO;

    // Soft harmonious color palette
    private final Color PRIMARY_COLOR = new Color(120, 144, 255);    // Soft blue
    private final Color SECONDARY_COLOR = new Color(186, 104, 200);  // Soft purple
    private final Color CARD_COLOR = new Color(255, 255, 255, 240);  // Soft white
    private final Color TEXT_COLOR = new Color(44, 47, 57);
    private final Color ACCENT_COLOR = new Color(255, 213, 79);      // Soft gold
    private final Color BUTTON_COLOR = new Color(103, 114, 229);     // Soft indigo
    private final Color BUTTON_TEXT_COLOR = Color.WHITE;

    public HomePage(int userId) {
        this.loggedInUserId = userId;
        setTitle("MOVIEVERSE");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 700);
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
        headerPanel.setBorder(new EmptyBorder(25, 0, 10, 0));

        JLabel logoLabel = new JLabel("🎬");
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 70));
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("MovieVerse");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 40));
        titleLabel.setForeground(ACCENT_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Find your next favorite film. 🍿");
        subtitleLabel.setFont(new Font("Segoe UI", Font.ITALIC, 18));
        subtitleLabel.setForeground(Color.WHITE);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel quoteLabel = new JLabel("\"Movies touch our hearts and awaken our vision.\"");
        quoteLabel.setFont(new Font("Georgia", Font.ITALIC, 15));
        quoteLabel.setForeground(ACCENT_COLOR);
        quoteLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(logoLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        headerPanel.add(quoteLabel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Top Controls
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 18));
        topPanel.setOpaque(false);

        // Back button
        backButton = createStyledButton("Back", SECONDARY_COLOR, BUTTON_TEXT_COLOR);
        backButton.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(LoginPage::new);
        });
        topPanel.add(backButton);

        searchField = createStyledTextField();
        searchButton = createStyledButton("Search", ACCENT_COLOR, BUTTON_TEXT_COLOR);
        searchButton.addActionListener(this);

        String[] genres = {"All Genres", "Action", "Comedy", "Drama", "Sci-Fi", "Horror", "Thriller"};
        genreFilter = createStyledComboBox(genres);
        genreFilter.addActionListener(this);

        String[] sortOptions = {"Title A-Z", "Title Z-A", "Release Year Asc", "Release Year Desc", "Rating High-Low", "Rating Low-High"};
        sortComboBox = createStyledComboBox(sortOptions);
        sortComboBox.addActionListener(this);

        profileButton = createStyledButton("Profile", SECONDARY_COLOR, BUTTON_TEXT_COLOR);
        profileButton.addActionListener(e -> openProfilePage());

        wishlistButton = createStyledButton("Wishlist", ACCENT_COLOR, TEXT_COLOR);
        wishlistButton.addActionListener(this);

        topPanel.add(new JLabel("🔎"));
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(new JLabel("🎞 Genre:"));
        topPanel.add(genreFilter);
        topPanel.add(new JLabel("⬇ Sort By:"));
        topPanel.add(sortComboBox);
        topPanel.add(Box.createHorizontalStrut(30));
        topPanel.add(profileButton);
        topPanel.add(wishlistButton);

        mainPanel.add(topPanel, BorderLayout.BEFORE_FIRST_LINE);

        // Center Panel (Movies)
        moviesPanel = new JPanel();
        moviesPanel.setLayout(new BoxLayout(moviesPanel, BoxLayout.Y_AXIS));
        moviesPanel.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(moviesPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        setContentPane(mainPanel);

        movieDAO = new MovieDAO();
        wishlistDAO = new WishlistDAO();

        setVisible(true);

        loadMovies();
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(20);
        field.setPreferredSize(new Dimension(220, 38));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(200, 200, 200), 1, true),
                new EmptyBorder(7, 12, 7, 12)
        ));
        field.setBackground(new Color(255, 255, 255, 245));
        field.setForeground(TEXT_COLOR);
        return field;
    }

    private JButton createStyledButton(String text, Color bgColor, Color fgColor) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(120, 40));
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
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

    private JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.setPreferredSize(new Dimension(150, 38));
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comboBox.setBackground(new Color(255, 255, 255, 245));
        comboBox.setForeground(TEXT_COLOR);
        comboBox.setBorder(new LineBorder(new Color(200, 200, 200), 1, true));
        return comboBox;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == searchButton || e.getSource() == genreFilter || e.getSource() == sortComboBox) {
            loadMovies();
        } else if (e.getSource() == wishlistButton) {
            openWishlistPage();
        }
    }

    private void openProfilePage() {
        SwingUtilities.invokeLater(() -> new ProfilePage(loggedInUserId));
    }

    private void openWishlistPage() {
        SwingUtilities.invokeLater(() -> new WishlistPage(loggedInUserId));
    }

    private void loadMovies() {
        moviesPanel.removeAll();
        moviesPanel.revalidate();
        moviesPanel.repaint();

        String searchTerm = searchField.getText();
        String selectedGenre = (String) genreFilter.getSelectedItem();
        String selectedSortOption = (String) sortComboBox.getSelectedItem();

        try {
            List<Movie> movies = movieDAO.getMovies(searchTerm, selectedGenre, selectedSortOption);

            if (movies.isEmpty()) {
                JLabel noMoviesLabel = new JLabel("No movies found matching your criteria.", SwingConstants.CENTER);
                noMoviesLabel.setFont(new Font("Segoe UI", Font.ITALIC, 18));
                noMoviesLabel.setForeground(Color.WHITE);
                moviesPanel.add(noMoviesLabel);
            } else {
                for (Movie movie : movies) {
                    JPanel movieEntryPanel = new JPanel(new BorderLayout(10, 0)) {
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
                    movieEntryPanel.setOpaque(false);
                    movieEntryPanel.setBorder(new EmptyBorder(20, 28, 20, 28));

                    // Movie info with star rating
                    StringBuilder stars = new StringBuilder();
                    int fullStars = (int) Math.round(movie.getAverageRating() / 2.0);
                    for (int i = 0; i < 5; i++) {
                        stars.append(i < fullStars ? "★" : "☆");
                    }
                    JLabel movieInfoLabel = new JLabel(
                            "<html><div style='font-size:18px;'><b>" + movie.getTitle() + "</b> (" + movie.getReleaseYear() + ")</div>"
                                    + "<div style='color:#888;font-size:14px;'>" + movie.getGenre() + "</div></html>"
                    );
                    movieInfoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
                    movieInfoLabel.setForeground(TEXT_COLOR);

                    JLabel ratingLabel = new JLabel(stars.toString() + "  " +
                            ((movie.getAverageRating() <= 0.0) ? "N/A" : String.format("%.1f/10", movie.getAverageRating())));
                    ratingLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
                    ratingLabel.setForeground(ACCENT_COLOR);
                    ratingLabel.setHorizontalAlignment(SwingConstants.RIGHT);

                    JPanel topMoviePanel = new JPanel(new BorderLayout());
                    topMoviePanel.setOpaque(false);
                    topMoviePanel.add(movieInfoLabel, BorderLayout.CENTER);
                    topMoviePanel.add(ratingLabel, BorderLayout.EAST);

                    movieEntryPanel.add(topMoviePanel, BorderLayout.NORTH);
                    movieEntryPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    final int currentMovieId = movie.getMovieId();
                    movieEntryPanel.addMouseListener(new java.awt.event.MouseAdapter() {
                        public void mouseClicked(java.awt.event.MouseEvent evt) {
                            openMovieDetails(currentMovieId);
                        }
                        @Override
                        public void mouseEntered(java.awt.event.MouseEvent e) {
                            movieEntryPanel.setBorder(new CompoundBorder(
                                    new LineBorder(ACCENT_COLOR, 2, true),
                                    new EmptyBorder(20, 28, 20, 28)
                            ));
                        }
                        @Override
                        public void mouseExited(java.awt.event.MouseEvent e) {
                            movieEntryPanel.setBorder(new EmptyBorder(20, 28, 20, 28));
                        }
                    });

                    moviesPanel.add(movieEntryPanel);
                    moviesPanel.add(Box.createRigidArea(new Dimension(0, 16)));
                }
            }

            moviesPanel.revalidate();
            moviesPanel.repaint();

        } catch (SQLException ex) {
            JLabel errorLabel = new JLabel("Error loading movies: " + ex.getMessage(), SwingConstants.CENTER);
            errorLabel.setForeground(Color.RED);
            moviesPanel.add(errorLabel);
            ex.printStackTrace();
        }
    }

    private void openMovieDetails(int movieId) {
        SwingUtilities.invokeLater(() -> new MovieDetailsPage(loggedInUserId, movieId));
    }
}