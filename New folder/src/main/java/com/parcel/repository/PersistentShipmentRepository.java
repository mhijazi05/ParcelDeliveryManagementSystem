
package com.parcel.repository;

import com.parcel.model.Shipment;

import java.sql.SQLException;
import java.util.List;
import com.parcel.model.Driver;

public class PersistentShipmentRepository
        extends ShipmentRepository {

    private final ShipmentDatabaseRepository database =
            new ShipmentDatabaseRepository();

    @Override
    public void save(Shipment shipment) {

        try {
            database.save(shipment);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to save shipment", e);
        }
    }

    @Override
    public List<Shipment> findAll() {

        try {
            return database.findAll();
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to load shipments", e);
        }
    }

    @Override
    public Shipment findByTrackingNumber(
            String trackingNumber) {

        if (trackingNumber == null) {
            return null;
        }

        for (Shipment shipment : findAll()) {

            if (shipment.getTrackingNumber()
                    .equals(trackingNumber)) {

                return shipment;
            }
        }

        return null;
    }

    @Override
    public boolean update(Shipment shipment) {

        if (shipment == null) {
            return false;
        }

        try {
            return database.update(shipment);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to update shipment", e);
        }
    }

    @Override
    public boolean updateWithDriver(
            Shipment shipment, Driver driver) {

        try {

            return database.updateWithDriver(
                    shipment, driver);

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Failed to update shipment and driver", e);
        }
    }

}
