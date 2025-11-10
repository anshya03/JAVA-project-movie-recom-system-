package com.yourcompany.movietracker.dao;

import com.yourcompany.movietracker.database.DatabaseConnection; // Import DatabaseConnection
import com.yourcompany.movietracker.model.Profile; // Import the Profile model

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProfileDAO {

    /**
     * Retrieves a user's profile data.
     * @param userId The ID of the user.
     * @return The Profile object, or null if no profile exists for the user.
     * @throws SQLException If a database error occurs.
     */
    public Profile getUserProfile(int userId) throws SQLException {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        Profile profile = null; // Default to null if no profile found

        try {
            connection = DatabaseConnection.getConnection();
            String sql = "SELECT profile_id, bio, location FROM profile WHERE user_id = ?";
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, userId); // Set the user ID parameter

            resultSet = preparedStatement.executeQuery(); // Execute the query

            if (resultSet.next()) {
                // If a row is found, create a Profile object
                int profileId = resultSet.getInt("profile_id");
                String bio = resultSet.getString("bio");
                String location = resultSet.getString("location");

                profile = new Profile(profileId, userId, bio, location);
            }

        } finally {
            // Close resources
            DatabaseConnection.closeResultSet(resultSet);
            DatabaseConnection.closeStatement(preparedStatement);
            DatabaseConnection.closeConnection(connection);
        }

        return profile; // Return the Profile object or null
    }

    /**
     * Saves a user's profile data (inserts if not exists, updates if exists).
     * This method handles the logic of checking for an existing profile.
     * @param userId The ID of the user.
     * @param bio The user's bio.
     * @param location The user's location.
     * @throws SQLException If a database error occurs.
     */
    public void saveUserProfile(int userId, String bio, String location) throws SQLException {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null; // To check for existing profile

        try {
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false); // Start transaction

            // Check if a profile already exists for this user
            String checkSql = "SELECT profile_id FROM profile WHERE user_id = ?";
            preparedStatement = connection.prepareStatement(checkSql);
            preparedStatement.setInt(1, userId);
            resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                // Profile exists, update it
                int profileId = resultSet.getInt("profile_id");
                String updateSql = "UPDATE profile SET bio = ?, location = ? WHERE profile_id = ?";
                preparedStatement.close(); // Close the check statement
                preparedStatement = connection.prepareStatement(updateSql);
                preparedStatement.setString(1, bio);
                preparedStatement.setString(2, location);
                preparedStatement.setInt(3, profileId);
                preparedStatement.executeUpdate(); // Execute the update statement

            } else {
                // Profile does not exist, insert a new one
                String insertSql = "INSERT INTO profile (user_id, bio, location) VALUES (?, ?, ?)";
                preparedStatement.close(); // Close the check statement
                preparedStatement = connection.prepareStatement(insertSql);
                preparedStatement.setInt(1, userId);
                preparedStatement.setString(2, bio);
                preparedStatement.setString(3, location);
                preparedStatement.executeUpdate(); // Execute the insert statement
            }

            connection.commit(); // Commit the transaction

        } catch (SQLException ex) {
            try {
                if (connection != null) connection.rollback(); // Rollback on error
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            throw ex; // Re-throw the exception for the calling code to handle
        } finally {
            // Close resources
            DatabaseConnection.closeResultSet(resultSet);
            DatabaseConnection.closeStatement(preparedStatement);
            DatabaseConnection.closeConnection(connection);
        }
    }

    // Optional: Add method to delete a user's profile
    // public boolean deleteUserProfile(int userId) throws SQLException { ... }
}