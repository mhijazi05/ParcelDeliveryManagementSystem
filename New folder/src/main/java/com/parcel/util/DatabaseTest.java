
package com.parcel.util;

import com.parcel.model.Driver;
import com.parcel.model.Shipment;
import com.parcel.service.DriverService;
import com.parcel.service.ShipmentService;

public class DatabaseTest {

    public static void main(String[] args) {

        DriverService driverService = new DriverService();
        ShipmentService shipmentService = new ShipmentService();

        try {

            Driver driver =
                    driverService.registerDriverInDatabase(
                            1001,
                            "Ahmad Ali",
                            "0791234567");

            System.out.println("Driver saved successfully!");

            Shipment shipment =
                    shipmentService.createShipmentInDatabase(
                            1001,
                            "Ahmad Ali",
                            "Omar Khaled",
                            "Amman Jordan",
                            "Irbid Jordan",
                            4.5,
                            20,
                            15,
                            10);

            System.out.println("Shipment saved successfully!");

            System.out.println("Tracking Number: "
                    + shipment.getTrackingNumber());

            System.out.println("Delivery Fee: "
                    + shipment.getDeliveryFee() + " JOD");

            System.out.println("Total Drivers: "
                    + driverService.getAllDrivers().size());

            System.out.println("Total Shipments: "
                    + shipmentService
                    .getAllShipmentsFromDatabase().size());

            Shipment found =
                    shipmentService.trackShipmentInDatabase(
                            shipment.getTrackingNumber());

            System.out.println("Tracking successful: "
                    + (found != null));

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
