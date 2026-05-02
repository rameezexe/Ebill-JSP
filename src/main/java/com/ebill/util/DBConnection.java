package com.ebill.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton utility class for managing JDBC connections to Apache Derby embedded database.
 */
public class DBConnection {

    private static final String DB_URL = "jdbc:derby:ebillDB;create=true";
    private static Connection connection = null;

    private DBConnection() {
        // Private constructor to prevent instantiation
    }

    /**
     * Returns a connection to the embedded Derby database.
     * Creates the database if it doesn't already exist.
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("org.apache.derby.jdbc.EmbeddedDriver");
                connection = DriverManager.getConnection(DB_URL);
                System.out.println("Database connection established successfully.");
            } catch (ClassNotFoundException e) {
                System.err.println("Derby JDBC Driver not found.");
                e.printStackTrace();
                throw new SQLException("Driver not found", e);
            }
        }
        return connection;
    }

    /**
     * Closes the database connection and shuts down Derby.
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
            // Shutdown Derby embedded database
            try {
                DriverManager.getConnection("jdbc:derby:;shutdown=true");
            } catch (SQLException e) {
                // Derby always throws an exception on successful shutdown
                if ("XJ015".equals(e.getSQLState())) {
                    System.out.println("Derby shut down successfully.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
