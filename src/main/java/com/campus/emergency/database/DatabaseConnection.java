package com.campus.emergency.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:campus_emergency.db";


    public static Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(URL);

        try (java.sql.Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            return connection;
        } catch (SQLException e) {
            connection.close();
            throw e;
        }
    }



    public static void main(String[] args) {

        try (Connection connection = getConnection();
             java.sql.Statement statement = connection.createStatement();
             java.sql.ResultSet result =
                     statement.executeQuery("PRAGMA foreign_keys")) {

            if (result.next()) {
                int foreignKeysEnabled = result.getInt(1);

                System.out.println("Database connected successfully!");
                System.out.println(
                        "Foreign key enforcement: " +
                                (foreignKeysEnabled == 1 ? "ENABLED" : "DISABLED")
                );
            }

        } catch (SQLException e) {
            System.err.println("Database connection failed!");
            e.printStackTrace();
        }
    }

}

