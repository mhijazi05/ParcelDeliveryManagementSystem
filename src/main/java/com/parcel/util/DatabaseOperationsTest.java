
package com.parcel.util;

import com.parcel.model.Driver;
import com.parcel.model.Shipment;
import com.parcel.model.ShipmentStatus;
import com.parcel.repository.PersistentShipmentRepository;
import com.parcel.service.DriverService;
import com.parcel.service.ShipmentService;

import java.time.LocalDate;

public class DatabaseOperationsTest {

    public static void main(String[] args) {

        try {

            ShipmentService service = new ShipmentService(
                    new PersistentShipmentRepository());

            DriverService driverService = new DriverService();

            Driver driver =
                    driverService.registerDriverInDatabase(
                            2001,
                            "Khaled Ahmad",
                            "0797654321");

            Shipment shipment = service.createShipment(
                    2001,
                    "Mohammad Ali",
                    "Ahmad Omar",
                    "Amman Jordan",
                    "Irbid Jordan",
                    4.5, 20, 15, 10);

            String tracking = shipment.getTrackingNumber();

            System.out.println("Tracking: " + tracking);

            System.out.println("Assign Driver: "
                    + service.assignDriver(tracking, driver));

            System.out.println("Schedule Pickup: "
                    + service.schedulePickup(
                    tracking, LocalDate.now().plusDays(1)));

            System.out.println("Update Status: "
                    + service.updateShipmentStatus(
                    tracking,
                    ShipmentStatus.OUT_FOR_DELIVERY));

            System.out.println("Record Payment: "
                    + service.recordPayment(
                    tracking, shipment.getDeliveryFee()));

            System.out.println("Confirm Delivery: "
                    + service.confirmDelivery(tracking));

            ShipmentService newService = new ShipmentService(
                    new PersistentShipmentRepository());

            Shipment saved = newService.trackShipment(tracking);

            System.out.println("Saved Status: "
                    + saved.getStatus());

            System.out.println("Saved Payment: "
                    + saved.isPaid());

            System.out.println("Driver Available: "
                    + saved.getDriver().isAvailable());

            System.out.println(newService.generateDeliveryReport());

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}
