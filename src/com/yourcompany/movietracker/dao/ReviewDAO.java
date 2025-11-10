package com.yourcompany.movietracker.dao;

import com.yourcompany.movietracker.database.DatabaseConnection; // Import DatabaseConnection
import com.yourcompany.movietracker.model.Review; // Import the Review model

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    /**
     * Retrieves all reviews for a specific movie, including the reviewer's username.
     * @param movieId The ID of the movie to get reviews for.
     * @return A List of Review objects.
     * @throws SQLException If a database error occurs.
     */
    public List<Review> getReviewsForMovie(int movieId) throws SQLException {
        List<Review> reviews = new ArrayList<>();
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            connection = DatabaseConnection.getConnection();
            // SQL to join reviews and users to get the username, ordered by creation date
            String sql = "SELECT r.review_id, r.user_id, r.movie_id, r.rating, r.review_text, r.created_at, u.username " +
                    "FROM reviews r JOIN users u ON r.user_id = u.user_id WHERE r.movie_id = ? " +
                    "ORDER BY r.created_at DESC"; // Order by most recent first
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, movieId); // Set the movie ID parameter

            resultSet = preparedStatement.executeQuery(); // Execute the query

            while (resultSet.next()) {
                // Create a Review object for each row in the result set
                int reviewId = resultSet.getInt("review_id");
                int userId = resultSet.getInt("user_id");
                int movieDbId = resultSet.getInt("movie_id"); // Use a different name to avoid conflict
                double rating = resultSet.getDouble("rating");
                String reviewText = resultSet.getString("review_text");
                Timestamp createdAt = resultSet.getTimestamp("created_at");
                String username = resultSet.getString("username");

                Review review = new Review(reviewId, userId, movieDbId, rating, reviewText, createdAt, username);
                reviews.add(review); // Add the Review object to the list
            }

        } finally {
            // Close resources
            DatabaseConnection.closeResultSet(resultSet);
            DatabaseConnection.closeStatement(preparedStatement);
            DatabaseConnection.closeConnection(connection);
        }

        return reviews; // Return the list of reviews
    }

    /**
     * Checks if a user has already submitted a review for a specific movie.
     * @param userId The ID of the user.
     * @param movieId The ID of the movie.
     * @return The review_id if a review exists, or -1 if not found.
     * @throws SQLException If a database error occurs.
     */
    public int getUserReviewIdForMovie(int userId, int movieId) throws SQLException {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        int reviewId = -1; // Default to -1

        try {
            connection = DatabaseConnection.getConnection();
            String sql = "SELECT review_id FROM reviews WHERE user_id = ? AND movie_id = ?";
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, userId);
            preparedStatement.setInt(2, movieId);

            resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                reviewId = resultSet.getInt("review_id"); // Review found, get its ID
            }

        } finally {
            DatabaseConnection.closeResultSet(resultSet);
            DatabaseConnection.closeStatement(preparedStatement);
            DatabaseConnection.closeConnection(connection);
        }
        return reviewId; // Return the review ID or -1
    }

    /**
     * Inserts a new review and rating for a movie.
     * @param userId The ID of the reviewing user.
     * @param movieId The ID of the movie being reviewed.
     * @param rating The rating given.
     * @param reviewText The review text.
     * @return The review_id of the newly inserted review, or -1 if insertion fails.
     * @throws SQLException If a database error occurs.
     */
    public int insertReview(int userId, int movieId, double rating, String reviewText) throws SQLException {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet generatedKeys = null;
        int generatedReviewId = -1;

        try {
            connection = DatabaseConnection.getConnection();
            String sql = "INSERT INTO reviews (user_id, movie_id, rating, review_text, created_at) VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)";
            preparedStatement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            preparedStatement.setInt(1, userId);
            preparedStatement.setInt(2, movieId);
            preparedStatement.setDouble(3, rating);
            preparedStatement.setString(4, reviewText);
            // created_at is set by CURRENT_TIMESTAMP in the SQL

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                generatedKeys = preparedStatement.getGeneratedKeys();
                if (generatedKeys.next()) {
                    generatedReviewId = generatedKeys.getInt(1);
                }
            }

        } finally {
            DatabaseConnection.closeResultSet(generatedKeys);
            DatabaseConnection.closeStatement(preparedStatement);
            DatabaseConnection.closeConnection(connection);
        }
        return generatedReviewId;
    }

    /**
     * Updates an existing review and rating.
     * @param reviewId The ID of the review to update.
     * @param rating The new rating.
     * @param reviewText The new review text.
     * @return True if the update was successful, false otherwise.
     * @throws SQLException If a database error occurs.
     */
    public boolean updateReview(int reviewId, double rating, String reviewText) throws SQLException {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        boolean success = false;

        try {
            connection = DatabaseConnection.getConnection();
            String sql = "UPDATE reviews SET rating = ?, review_text = ?, created_at = CURRENT_TIMESTAMP WHERE review_id = ?";
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setDouble(1, rating);
            preparedStatement.setString(2, reviewText);
            preparedStatement.setInt(3, reviewId);

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                success = true; // Update successful
            }

        } finally {
            DatabaseConnection.closeStatement(preparedStatement);
            DatabaseConnection.closeConnection(connection);
        }
        return success;
    }

    /**
     * Calculates the average rating for a specific movie.
     * @param movieId The ID of the movie.
     * @return The average rating, or 0.0 if no reviews exist.
     * @throws SQLException If a database error occurs.
     */
    public double getAverageRatingForMovie(int movieId) throws SQLException {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        double averageRating = 0.0;

        try {
            connection = DatabaseConnection.getConnection();
            String sql = "SELECT AVG(rating) AS average_rating FROM reviews WHERE movie_id = ?";
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, movieId);

            resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                averageRating = resultSet.getDouble("average_rating");
                // resultSet.wasNull() is important here to check if AVG returned NULL (no reviews)
                if (resultSet.wasNull()) {
                    averageRating = 0.0; // Indicate no reviews
                }
            }

        } finally {
            DatabaseConnection.closeResultSet(resultSet);
            DatabaseConnection.closeStatement(preparedStatement);
            DatabaseConnection.closeConnection(connection);
        }
        return averageRating;
    }

    // Optional: Add method to delete a review
    // public boolean deleteReview(int reviewId) throws SQLException { ... }
}