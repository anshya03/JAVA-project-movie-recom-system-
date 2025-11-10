package com.yourcompany.movietracker.dao;

import com.yourcompany.movietracker.database.DatabaseConnection;
import com.yourcompany.movietracker.model.Movie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class WishlistDAO {

    /**
     * Adds a movie to a user's wishlist.
     * @param userId The ID of the user.
     * @param movieId The ID of the movie to add.
     * @return True if the movie was added, false if it was already in the wishlist or failed.
     * @throws SQLException If a database error occurs.
     */
    public boolean addToWishlist(int userId, int movieId) throws SQLException {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        boolean added = false;

        try {
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false);

            // Check if the movie is already in the user's wishlist
            String checkSql = "SELECT COUNT(*) FROM adds WHERE user_id = ? AND movie_id = ?";
            preparedStatement = connection.prepareStatement(checkSql);
            preparedStatement.setInt(1, userId);
            preparedStatement.setInt(2, movieId);
            resultSet = preparedStatement.executeQuery();

            if (resultSet.next() && resultSet.getInt(1) > 0) {
                added = false;
            } else {
                // Count current wishlist size
                String countSql = "SELECT COUNT(*) FROM adds WHERE user_id = ?";
                preparedStatement.close();
                resultSet.close();
                preparedStatement = connection.prepareStatement(countSql);
                preparedStatement.setInt(1, userId);
                resultSet = preparedStatement.executeQuery();
                int currentCount = 0;
                if (resultSet.next()) {
                    currentCount = resultSet.getInt(1);
                }

                // Insert with no_of_movies = currentCount + 1
                String insertSql = "INSERT INTO adds (user_id, movie_id, no_of_movies) VALUES (?, ?, ?)";
                preparedStatement.close();
                resultSet.close();
                preparedStatement = connection.prepareStatement(insertSql);
                preparedStatement.setInt(1, userId);
                preparedStatement.setInt(2, movieId);
                preparedStatement.setInt(3, currentCount + 1);

                int rowsAffected = preparedStatement.executeUpdate();

                if (rowsAffected > 0) {
                    added = true;
                }

                // Update no_of_movies for all wishlist entries for this user
                String updateSql = "UPDATE adds SET no_of_movies = ? WHERE user_id = ?";
                preparedStatement.close();
                preparedStatement = connection.prepareStatement(updateSql);
                preparedStatement.setInt(1, currentCount + 1);
                preparedStatement.setInt(2, userId);
                preparedStatement.executeUpdate();
            }

            connection.commit();

        } catch (SQLException ex) {
            try {
                if (connection != null) connection.rollback();
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            throw ex;
        } finally {
            DatabaseConnection.closeResultSet(resultSet);
            DatabaseConnection.closeStatement(preparedStatement);
            DatabaseConnection.closeConnection(connection);
        }
        return added;
    }

    /**
     * Retrieves the list of movies in a user's wishlist.
     * @param userId The ID of the user.
     * @return A List of Movie objects in the user's wishlist.
     * @throws SQLException If a database error occurs.
     */
    public List<Movie> getUserWishlist(int userId) throws SQLException {
        List<Movie> wishlistMovies = new ArrayList<>();
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            connection = DatabaseConnection.getConnection();
            String sql = "SELECT m.movie_id, m.title, m.genre, m.release_year, m.duration, m.synopsis, AVG(r.rating) AS average_rating " +
                    "FROM adds a JOIN movies m ON a.movie_id = m.movie_id LEFT JOIN reviews r ON m.movie_id = r.movie_id " +
                    "WHERE a.user_id = ? GROUP BY m.movie_id ORDER BY m.title";
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, userId);

            resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                int movieId = resultSet.getInt("movie_id");
                String title = resultSet.getString("title");
                String genre = resultSet.getString("genre");
                int releaseYear = resultSet.getInt("release_year");
                String duration = resultSet.getString("duration");
                String synopsis = resultSet.getString("synopsis");
                double averageRating = resultSet.getDouble("average_rating");

                if (resultSet.wasNull()) {
                    averageRating = 0.0;
                }

                Movie movie = new Movie(movieId, title, genre, releaseYear, duration, synopsis, averageRating);
                wishlistMovies.add(movie);
            }

        } finally {
            DatabaseConnection.closeResultSet(resultSet);
            DatabaseConnection.closeStatement(preparedStatement);
            DatabaseConnection.closeConnection(connection);
        }

        return wishlistMovies;
    }

    /**
     * Removes a movie from a user's wishlist and updates no_of_movies.
     * @param userId The ID of the user.
     * @param movieIdToRemove The ID of the movie to remove.
     * @return True if the movie was removed, false otherwise.
     * @throws SQLException If a database error occurs.
     */
    public boolean removeFromWishlist(int userId, int movieIdToRemove) throws SQLException {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        boolean removed = false;

        try {
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false);

            // Remove the movie from wishlist
            String sql = "DELETE FROM adds WHERE user_id = ? AND movie_id = ?";
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, userId);
            preparedStatement.setInt(2, movieIdToRemove);

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                removed = true;

                // Update no_of_movies for all remaining wishlist entries
                String countSql = "SELECT COUNT(*) FROM adds WHERE user_id = ?";
                preparedStatement.close();
                preparedStatement = connection.prepareStatement(countSql);
                preparedStatement.setInt(1, userId);
                ResultSet rs = preparedStatement.executeQuery();
                int newCount = 0;
                if (rs.next()) {
                    newCount = rs.getInt(1);
                }
                rs.close();
                preparedStatement.close();

                String updateSql = "UPDATE adds SET no_of_movies = ? WHERE user_id = ?";
                preparedStatement = connection.prepareStatement(updateSql);
                preparedStatement.setInt(1, newCount);
                preparedStatement.setInt(2, userId);
                preparedStatement.executeUpdate();
            }

            connection.commit();

        } catch (SQLException ex) {
            try {
                if (connection != null) connection.rollback();
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            throw ex;
        } finally {
            DatabaseConnection.closeStatement(preparedStatement);
            DatabaseConnection.closeConnection(connection);
        }
        return removed;
    }

    /**
     * Checks if a movie is in a user's wishlist.
     * @param userId The ID of the user.
     * @param movieId The ID of the movie.
     * @return True if the movie is in the wishlist, false otherwise.
     * @throws SQLException If a database error occurs.
     */
    public boolean isInWishlist(int userId, int movieId) throws SQLException {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        boolean inWishlist = false;

        try {
            connection = DatabaseConnection.getConnection();
            String sql = "SELECT 1 FROM adds WHERE user_id = ? AND movie_id = ?";
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, userId);
            preparedStatement.setInt(2, movieId);

            resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                inWishlist = true;
            }

        } finally {
            DatabaseConnection.closeResultSet(resultSet);
            DatabaseConnection.closeStatement(preparedStatement);
            DatabaseConnection.closeConnection(connection);
        }
        return inWishlist;
    }
}