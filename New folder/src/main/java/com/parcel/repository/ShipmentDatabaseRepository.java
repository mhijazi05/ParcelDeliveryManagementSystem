
package com.parcel.repository;

import com.parcel.model.Shipment;
import com.parcel.util.DatabaseConnection;

import java.sql.*;
import com.parcel.model.Driver;
import com.parcel.model.ShipmentStatus;
import java.util.ArrayList;
import java.util.List;
public class ShipmentDatabaseRepository {

    public void save(Shipment shipment)
            throws SQLException {

        String sql = """
                INSERT INTO shipments (
                    shipment_id,
                    tracking_number,
                    sender_name,
                    receiver_name,
                    sender_address,
                    receiver_address,
                    weight,
                    length,
                    width,
                    height,
                    status,
                    delivery_fee,
                    driver_id,
                    pickup_date,
                    delivery_attempts,
                    paid
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?,
                        ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, shipment.getShipmentId());
            statement.setString(2, shipment.getTrackingNumber());
            statement.setString(3, shipment.getSenderName());
            statement.setString(4, shipment.getReceiverName());
            statement.setString(5, shipment.getSenderAddress());
            statement.setString(6, shipment.getReceiverAddress());
            statement.setDouble(7, shipment.getWeight());
            statement.setDouble(8, shipment.getLength());
            statement.setDouble(9, shipment.getWidth());
            statement.setDouble(10, shipment.getHeight());
            statement.setString(11, shipment.getStatus().name());
            statement.setDouble(12, shipment.getDeliveryFee());

            if (shipment.getDriver() == null) {
                statement.setNull(13, Types.INTEGER);
            } else {
                statement.setInt(13,
                        shipment.getDriver().getDriverId());
            }

            if (shipment.getPickupDate() == null) {
                statement.setNull(14, Types.DATE);
            } else {
                statement.setDate(14,
                        Date.valueOf(shipment.getPickupDate()));
            }

            statement.setInt(15,
                    shipment.getDeliveryAttempts());

            statement.setBoolean(16, shipment.isPaid());

            statement.executeUpdate();
        }
    }

    public List<Shipment> findAll() throws SQLException {

        List<Shipment> shipments = new ArrayList<>();

        String sql = """
                SELECT s.*, d.name AS driver_name,
                       d.phone_number, d.available
                FROM shipments s
                LEFT JOIN drivers d
                ON s.driver_id = d.driver_id
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Shipment shipment = new Shipment(
                        result.getInt("shipment_id"),
                        result.getString("tracking_number"),
                        result.getString("sender_name"),
                        result.getString("receiver_name"),
                        result.getString("sender_address"),
                        result.getString("receiver_address"),
                        result.getDouble("weight"),
                        result.getDouble("length"),
                        result.getDouble("width"),
                        result.getDouble("height"),
                        ShipmentStatus.valueOf(
                                result.getString("status")),
                        result.getDouble("delivery_fee")
                );

                int driverId = result.getInt("driver_id");

                if (!result.wasNull()) {

                    Driver driver = new Driver(
                            driverId,
                            result.getString("driver_name"),
                            result.getString("phone_number"),
                            result.getBoolean("available")
                    );

                    shipment.setDriver(driver);
                }

                Date pickupDate = result.getDate("pickup_date");

                if (pickupDate != null) {
                    shipment.setPickupDate(
                            pickupDate.toLocalDate());
                }

                for (int i = 0;
                     i < result.getInt("delivery_attempts"); i++) {

                    shipment.incrementDeliveryAttempts();
                }

                shipment.setPaid(result.getBoolean("paid"));

                shipments.add(shipment);
            }
        }

        return shipments;
    }

    public boolean update(Shipment shipment)
            throws SQLException {

        String sql = """
                UPDATE shipments
                SET status = ?,
                    delivery_fee = ?,
                    driver_id = ?,
                    pickup_date = ?,
                    delivery_attempts = ?,
                    paid = ?
                WHERE shipment_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1,
                    shipment.getStatus().name());

            statement.setDouble(2,
                    shipment.getDeliveryFee());

            if (shipment.getDriver() == null) {
                statement.setNull(3, Types.INTEGER);
            } else {
                statement.setInt(3,
                        shipment.getDriver().getDriverId());
            }

            if (shipment.getPickupDate() == null) {
                statement.setNull(4, Types.DATE);
            } else {
                statement.setDate(4,
                        Date.valueOf(shipment.getPickupDate()));
            }

            statement.setInt(5,
                    shipment.getDeliveryAttempts());

            statement.setBoolean(6, shipment.isPaid());

            statement.setInt(7, shipment.getShipmentId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateWithDriver(
            Shipment shipment, Driver driver)
            throws SQLException {

        String shipmentSql = """
            UPDATE shipments
            SET status = ?, driver_id = ?
            WHERE shipment_id = ?
            """;

        String driverSql = """
           UPDATE drivers SET available=? WHERE driver_id=? AND available=?
            """;

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try (PreparedStatement shipmentStatement =
                         connection.prepareStatement(shipmentSql);

                 PreparedStatement driverStatement =
                         connection.prepareStatement(driverSql)) {

                shipmentStatement.setString(
                        1, shipment.getStatus().name());

                if (shipment.getDriver() == null) {
                    shipmentStatement.setNull(
                            2, Types.INTEGER);
                } else {
                    shipmentStatement.setInt(
                            2, shipment.getDriver().getDriverId());
                }

                shipmentStatement.setInt(
                        3, shipment.getShipmentId());

                if (shipmentStatement.executeUpdate() != 1) {
                    connection.rollback();
                    return false;
                }

                if (driver != null) {

                    driverStatement.setBoolean(
                            1, driver.isAvailable());

                    driverStatement.setInt(
                            2, driver.getDriverId());
                    driverStatement.setBoolean(3, !driver.isAvailable());
                    if (driverStatement.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                connection.commit();

                return true;

            } catch (SQLException e) {

                connection.rollback();
                throw e;
            }
        }
    }

}
