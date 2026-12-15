
package com.parcel.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/parcel_delivery_db";

    private static final String USER = "parcel_user";

    public static Connection getConnection()
            throws SQLException {

        String url = System.getProperty(
                "db.url", DEFAULT_URL);

        String password = System.getenv("DB_PASSWORD");

        return DriverManager.getConnection(
                url, USER, password);
    }

    public static void main(String[] args) {

        try (Connection connection = getConnection()) {

            System.out.println(
                    "Database connected successfully!");

        } catch (SQLException e) {

            System.out.println(
                    "Connection failed: " + e.getMessage());
        }
    }
}
