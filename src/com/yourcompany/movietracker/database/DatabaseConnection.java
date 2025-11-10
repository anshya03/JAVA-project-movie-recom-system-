package com.yourcompany.movietracker.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // Update these with your database details
    private static final String URL = "jdbc:mysql://localhost:3306/movie_clone";
    private static final String USER = "root"; // Your MySQL username
    private static final String PASSWORD = "test1234"; // YOUR MySQL password

    /**
     * Establishes a connection to the database.
     * @return A valid Connection object.
     * @throws SQLException If a database access error occurs.
     */
    public static Connection getConnection() throws SQLException {
        // You might need to register the driver class in older Java versions,
        // but for modern Java and JDBC 4.0+, it's usually not required.
        // try {
        //     Class.forName("com.mysql.cj.jdbc.Driver");
        // } catch (ClassNotFoundException e) {
        //     e.printStackTrace();
        //     throw new SQLException("MySQL JDBC Driver not found.", e);
        // }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Closes the database connection.
     * @param connection The Connection object to close.
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // You can add methods here for closing PreparedStatement and ResultSet too
    public static void closeStatement(java.sql.Statement statement) {
        if (statement != null) {
            try {
                statement.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void closeResultSet(java.sql.ResultSet resultSet) {
        if (resultSet != null) {
            try {
                resultSet.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}