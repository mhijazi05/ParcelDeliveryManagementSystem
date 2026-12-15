
package com.parcel.repository;

import com.parcel.model.Shipment;
import java.util.ArrayList;
import java.util.List;
import com.parcel.model.Driver;

public class ShipmentRepository {

    private final List<Shipment> shipments =
            new ArrayList<>();

    public void save(Shipment shipment) {
        shipments.add(shipment);
    }

    public Shipment findByTrackingNumber(String trackingNumber) {

        if (trackingNumber == null) {
            return null;
        }

        for (Shipment shipment : shipments) {
            if (shipment.getTrackingNumber()
                    .equals(trackingNumber)) {
                return shipment;
            }
        }

        return null;
    }

    public List<Shipment> findAll() {
        return new ArrayList<>(shipments);
    }
    public boolean update(Shipment shipment) {

        if (shipment == null) {
            return false;
        }

        for (int i = 0; i < shipments.size(); i++) {

            if (shipments.get(i).getShipmentId()
                    == shipment.getShipmentId()) {

                shipments.set(i, shipment);
                return true;
            }
        }

        return false;
    }
    public boolean updateWithDriver(
            Shipment shipment, Driver driver) {

        return update(shipment);
    }
}
