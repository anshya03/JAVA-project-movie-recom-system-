package com.yourcompany.movietracker.dao;

import com.yourcompany.movietracker.database.DatabaseConnection;
import com.yourcompany.movietracker.model.Movie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MovieDAO {

    /**
     * Retrieves a list of movies based on search criteria, genre filter, and sorting.
     * @param searchTerm Optional search term for movie titles.
     * @param genreFilter Optional genre to filter by ("All Genres" for no filter).
     * @param sortOption The sorting criteria (e.g., "Title A-Z", "Rating High-Low").
     * @return A List of Movie objects.
     * @throws SQLException If a database error occurs.
     */
    public List<Movie> getMovies(String searchTerm, String genreFilter, String sortOption) throws SQLException {
        List<Movie> movies = new ArrayList<>();
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            connection = DatabaseConnection.getConnection();

            StringBuilder sql = new StringBuilder("SELECT m.movie_id, m.title, m.genre, m.release_year, m.duration, m.synopsis, AVG(r.rating) AS average_rating ");
            sql.append("FROM movies m LEFT JOIN reviews r ON m.movie_id = r.movie_id");

            boolean whereAdded = false;

            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                sql.append(" WHERE m.title LIKE ?");
                whereAdded = true;
            }

            if (genreFilter != null && !genreFilter.equals("All Genres")) {
                if (whereAdded) {
                    sql.append(" AND m.genre = ?");
                } else {
                    sql.append(" WHERE m.genre = ?");
                    whereAdded = true;
                }
            }

            sql.append(" GROUP BY m.movie_id");

            // Add ORDER BY clause based on sortOption
            switch (sortOption) {
                case "Title A-Z":
                    sql.append(" ORDER BY m.title ASC");
                    break;
                case "Title Z-A":
                    sql.append(" ORDER BY m.title DESC");
                    break;
                case "Release Year Asc":
                    sql.append(" ORDER BY m.release_year ASC");
                    break;
                case "Release Year Desc":
                    sql.append(" ORDER BY m.release_year DESC");
                    break;
                case "Rating High-Low":
                    // NULLs last: false (0) first, true (1) last
                    sql.append(" ORDER BY average_rating IS NULL, average_rating DESC, m.title ASC");
                    break;
                case "Rating Low-High":
                    // NULLs first: true (1) first, false (0) last
                    sql.append(" ORDER BY average_rating IS NOT NULL, average_rating ASC, m.title ASC");
                    break;
                default:
                    sql.append(" ORDER BY m.title ASC");
                    break;
            }

            preparedStatement = connection.prepareStatement(sql.toString());

            int paramIndex = 1;
            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                preparedStatement.setString(paramIndex++, "%" + searchTerm.trim() + "%");
            }
            if (genreFilter != null && !genreFilter.equals("All Genres")) {
                preparedStatement.setString(paramIndex++, genreFilter);
            }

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
                movies.add(movie);
            }

        } finally {
            DatabaseConnection.closeResultSet(resultSet);
            DatabaseConnection.closeStatement(preparedStatement);
            DatabaseConnection.closeConnection(connection);
        }

        return movies;
    }

    /**
     * Retrieves details for a specific movie by its ID.
     * @param movieId The ID of the movie to retrieve.
     * @return A Movie object, or null if the movie is not found.
     * @throws SQLException If a database error occurs.
     */
    public Movie getMovieById(int movieId) throws SQLException {
        Movie movie = null;
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            connection = DatabaseConnection.getConnection();
            String sql = "SELECT m.movie_id, m.title, m.genre, m.release_year, m.duration, m.synopsis, AVG(r.rating) AS average_rating " +
                    "FROM movies m LEFT JOIN reviews r ON m.movie_id = r.movie_id WHERE m.movie_id = ? " +
                    "GROUP BY m.movie_id";

            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, movieId);

            resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                String title = resultSet.getString("title");
                String genre = resultSet.getString("genre");
                int releaseYear = resultSet.getInt("release_year");
                String duration = resultSet.getString("duration");
                String synopsis = resultSet.getString("synopsis");
                double averageRating = resultSet.getDouble("average_rating");

                if (resultSet.wasNull()) {
                    averageRating = 0.0;
                }

                movie = new Movie(movieId, title, genre, releaseYear, duration, synopsis, averageRating);
            }

        } finally {
            DatabaseConnection.closeResultSet(resultSet);
            DatabaseConnection.closeStatement(preparedStatement);
            DatabaseConnection.closeConnection(connection);
        }

        return movie;
    }

    /**
     * Checks if a movie has any reviews.
     * @param movieId The ID of the movie.
     * @return True if the movie has at least one review, false otherwise.
     * @throws SQLException If a database error occurs.
     */
    public boolean hasReviews(int movieId) throws SQLException {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        boolean hasReviews = false;

        try {
            connection = DatabaseConnection.getConnection();
            String sql = "SELECT COUNT(*) FROM reviews WHERE movie_id = ?";
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, movieId);

            resultSet = preparedStatement.executeQuery();

            if (resultSet.next() && resultSet.getInt(1) > 0) {
                hasReviews = true;
            }

        } finally {
            DatabaseConnection.closeResultSet(resultSet);
            DatabaseConnection.closeStatement(preparedStatement);
            DatabaseConnection.closeConnection(connection);
        }
        return hasReviews;
    }
}