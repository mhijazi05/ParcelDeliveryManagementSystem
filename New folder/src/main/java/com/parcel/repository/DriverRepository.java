
package com.parcel.repository;

import com.parcel.model.Driver;
import com.parcel.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DriverRepository {

    public void save(Driver driver) throws SQLException {

        String sql = """
                INSERT INTO drivers
                (driver_id, name, phone_number, available)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, driver.getDriverId());
            statement.setString(2, driver.getName());
            statement.setString(3, driver.getPhoneNumber());
            statement.setBoolean(4, driver.isAvailable());

            statement.executeUpdate();
        }
    }

    public List<Driver> findAll() throws SQLException {

        List<Driver> drivers = new ArrayList<>();

        String sql = "SELECT * FROM drivers";

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Driver driver = new Driver(
                        result.getInt("driver_id"),
                        result.getString("name"),
                        result.getString("phone_number"),
                        result.getBoolean("available")
                );

                drivers.add(driver);
            }
        }

        return drivers;
    }

    public boolean update(Driver driver) throws SQLException {

        String sql = """
                UPDATE drivers
                SET name = ?, phone_number = ?, available = ?
                WHERE driver_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, driver.getName());
            statement.setString(2, driver.getPhoneNumber());
            statement.setBoolean(3, driver.isAvailable());
            statement.setInt(4, driver.getDriverId());

            return statement.executeUpdate() > 0;
        }
    }
}
