package com.yourcompany.movietracker.dao;

import com.yourcompany.movietracker.database.DatabaseConnection; // Import your com.yourcompany.movietracker.database.DatabaseConnection class

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    /**
     * Authenticates a user by checking their username and password against the database.
     * @param username The username provided by the user.
     * @param password The password provided by the user (plain text for now, HASH THIS IN PRODUCTION).
     * @return The user_id of the authenticated user, or -1 if authentication fails.
     * @throws SQLException If a database error occurs.
     */
    public int authenticateUser(String username, String password) throws SQLException {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        int userId = -1; // Default to -1 if authentication fails

        try {
            connection = DatabaseConnection.getConnection();
            String sql = "SELECT user_id, password FROM users WHERE username = ?";
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setString(1, username);

            resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                String hashedPasswordFromDB = resultSet.getString("password");

                // INSECURE COMPARISON FOR DEMONSTRATION. USE A SECURE HASHING LIBRARY HERE.
                if (password.equals(hashedPasswordFromDB)) {
                    userId = resultSet.getInt("user_id"); // Authentication successful
                }
            }

        } finally {
            DatabaseConnection.closeResultSet(resultSet);
            DatabaseConnection.closeStatement(preparedStatement);
            DatabaseConnection.closeConnection(connection);
        }

        return userId;
    }

    /**
     * Checks if a username or email already exists in the database.
     * @param username The username to check.
     * @param email The email to check.
     * @return True if the username or email exists, false otherwise.
     * @throws SQLException If a database error occurs.
     */
    public boolean userExists(String username, String email) throws SQLException {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        boolean exists = false;

        try {
            connection = DatabaseConnection.getConnection();
            String sql = "SELECT 1 FROM users WHERE username = ? OR email = ?";
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setString(1, username);
            preparedStatement.setString(2, email);

            resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                exists = true;
            }
        } finally {
            DatabaseConnection.closeResultSet(resultSet);
            DatabaseConnection.closeStatement(preparedStatement);
            DatabaseConnection.closeConnection(connection);
        }
        return exists;
    }

    /**
     * Registers a new user in the database.
     * @param username The username for the new user.
     * @param email The email for the new user.
     * @param password The password for the new user (HASH THIS BEFORE PASSING IN PRODUCTION).
     * @return The user_id of the newly registered user, or -1 if registration fails.
     * @throws SQLException If a database error occurs.
     */
    public int registerUser(String username, String email, String password) throws SQLException {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet generatedKeys = null;
        int generatedUserId = -1;

        try {
            connection = DatabaseConnection.getConnection();
            // Use RETURN_GENERATED_KEYS to get the auto-incremented user_id
            String sql = "INSERT INTO users (username, email, password) VALUES (?, ?, ?)";
            preparedStatement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            preparedStatement.setString(1, username);
            preparedStatement.setString(2, email);
            preparedStatement.setString(3, password); // HASH THIS BEFORE PASSING IN PRODUCTION

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                // Retrieve the generated user_id
                generatedKeys = preparedStatement.getGeneratedKeys();
                if (generatedKeys.next()) {
                    generatedUserId = generatedKeys.getInt(1);
                }
            }

        } finally {
            DatabaseConnection.closeResultSet(generatedKeys);
            DatabaseConnection.closeStatement(preparedStatement);
            DatabaseConnection.closeConnection(connection);
        }
        return generatedUserId;
    }


    // Add methods for profile interactions here later, or create a ProfileDAO
    // Example: public Profile getUserProfile(int userId) throws SQLException { ... }
    // Example: public void saveUserProfile(int userId, String bio, String location) throws SQLException { ... }
}