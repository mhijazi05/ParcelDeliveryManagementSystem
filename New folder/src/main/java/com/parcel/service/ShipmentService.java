
package com.parcel.service;
import com.parcel.model.Shipment;
import com.parcel.model.ShipmentStatus;
import com.parcel.util.TrackingNumberGenerator;
import com.parcel.repository.ShipmentRepository;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;
import com.parcel.model.Driver;
import java.time.LocalDate;
import com.parcel.repository.ShipmentDatabaseRepository;
import java.sql.SQLException;
public class ShipmentService {
    private final ShipmentRepository repository;

    public ShipmentService() {
        this(new ShipmentRepository());
    }

    public ShipmentService(ShipmentRepository repository) {
        this.repository = repository;
    }
    private final ShipmentDatabaseRepository databaseRepository =
            new ShipmentDatabaseRepository();
    public boolean validateName(String name) {
        return name != null
                && name.trim().length() >= 2
                && name.trim().length() <= 50;
    }

    public boolean validateWeight(double weight) {
        return weight >= 0.5 && weight <= 50;
    }

    public double calculateDeliveryFee(double weight) {
        if (!validateWeight(weight)) {
            throw new IllegalArgumentException("Invalid weight");
        }

        if (weight <= 5) {
            return 3.0;
        } else if (weight <= 20) {
            return 5.0;
        } else {
            return 10.0;
        }
    }


public boolean validateAddress(String address) {
    return address != null
            && address.trim().length() >= 5
            && address.trim().length() <= 100;
}

public boolean validateDimensions(double length,
                                  double width,
                                  double height) {

    return length >= 1 && length <= 100
            && width >= 1 && width <= 100
            && height >= 1 && height <= 100;
}

    public Shipment createShipment(
            int id,
            String senderName,
            String receiverName,
            String senderAddress,
            String receiverAddress,
            double weight,
            double length,
            double width,
            double height) {

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid ID");
        }

        if (!validateName(senderName)) {
            throw new IllegalArgumentException("Invalid sender name");
        }

        if (!validateName(receiverName)) {
            throw new IllegalArgumentException("Invalid receiver name");
        }

        if (!validateAddress(senderAddress)) {
            throw new IllegalArgumentException("Invalid sender address");
        }

        if (!validateAddress(receiverAddress)) {
            throw new IllegalArgumentException("Invalid receiver address");
        }

        if (!validateWeight(weight)) {
            throw new IllegalArgumentException("Invalid weight");
        }

        if (!validateDimensions(length, width, height)) {
            throw new IllegalArgumentException("Invalid dimensions");
        }

        TrackingNumberGenerator generator =
                new TrackingNumberGenerator();

        String trackingNumber =
                generator.generateTrackingNumber();

        double fee = calculateDeliveryFee(weight);


        Shipment shipment = new Shipment(
                id,
                trackingNumber,
                senderName,
                receiverName,
                senderAddress,
                receiverAddress,
                weight,
                length,
                width,
                height,
                ShipmentStatus.CREATED,
                fee
        );

        repository.save(shipment);

        return shipment;
    }
    public Shipment trackShipment(String trackingNumber) {
        return repository.findByTrackingNumber(trackingNumber);
    }


    public boolean updateShipmentStatus(
            String trackingNumber, ShipmentStatus status) {

        Shipment shipment = trackShipment(trackingNumber);

        if (shipment == null || status == null) {
            return false;
        }

        ShipmentStatus current = shipment.getStatus();

        boolean allowed = switch (current) {

            case CREATED ->
                    status == ShipmentStatus.PICKED_UP;

            case PICKED_UP ->
                    status == ShipmentStatus.IN_TRANSIT;

            case IN_TRANSIT ->
                    status == ShipmentStatus.OUT_FOR_DELIVERY;

            case FAILED_DELIVERY ->
                    status == ShipmentStatus.OUT_FOR_DELIVERY
                            && shipment.getDeliveryAttempts() < 3;

            default -> false;
        };

        if (!allowed) {
            return false;
        }

        shipment.setStatus(status);

        if (!repository.update(shipment)) {
            shipment.setStatus(current);
            return false;
        }

        return true;
    }



    public List<Shipment> searchShipments(String keyword) {

        List<Shipment> results = new ArrayList<>();

        if (keyword == null || keyword.isBlank()) {
            return results;
        }

        keyword = keyword.trim().toLowerCase(Locale.ROOT);

        for (Shipment shipment : repository.findAll()) {

            if (shipment.getSenderName()
                    .toLowerCase(Locale.ROOT).contains(keyword)
                    || shipment.getReceiverName()
                    .toLowerCase(Locale.ROOT).contains(keyword)
                    || shipment.getTrackingNumber()
                    .toLowerCase(Locale.ROOT).contains(keyword)) {

                results.add(shipment);
            }
        }

        return results;
    }

    public List<Shipment> filterShipmentsByStatus(
            ShipmentStatus status) {

        List<Shipment> results = new ArrayList<>();

        if (status == null) {
            return results;
        }

        for (Shipment shipment : repository.findAll()) {

            if (shipment.getStatus() == status) {
                results.add(shipment);
            }
        }

        return results;
    }


    public boolean assignDriver(
            String trackingNumber, Driver driver) {

        Shipment shipment = trackShipment(trackingNumber);

        if (shipment == null || driver == null) {
            return false;
        }

        if (!driver.isAvailable()) {
            return false;
        }

        if (shipment.getDriver() != null) {
            return false;
        }

        if (shipment.getStatus() == ShipmentStatus.CANCELLED
                || shipment.getStatus() == ShipmentStatus.DELIVERED) {
            return false;
        }

        shipment.setDriver(driver);
        driver.setAvailable(false);

        if (!repository.updateWithDriver(shipment, driver)) {
            shipment.setDriver(null);
            driver.setAvailable(true);
            return false;
        }

        return true;
    }





    public boolean schedulePickup(
            String trackingNumber, LocalDate date) {

        Shipment shipment = trackShipment(trackingNumber);

        if (shipment == null || date == null) {
            return false;
        }

        if (date.isBefore(LocalDate.now())) {
            return false;
        }

        if (shipment.getStatus() != ShipmentStatus.CREATED) {
            return false;
        }

        shipment.setPickupDate(date);

        return repository.update(shipment);
    }


    public boolean cancelShipment(String trackingNumber) {

        Shipment shipment = trackShipment(trackingNumber);

        if (shipment == null
                || shipment.getStatus() != ShipmentStatus.CREATED
                || shipment.isPaid()) {

            return false;
        }

        if (shipment.getStatus() != ShipmentStatus.CREATED) {
            return false;
        }

        Driver driver = shipment.getDriver();

        shipment.setStatus(ShipmentStatus.CANCELLED);

        if (driver != null) {
            driver.setAvailable(true);
            shipment.setDriver(null);
        }

        return repository.updateWithDriver(shipment, driver);
    }






    public boolean recordDeliveryAttempt(
            String trackingNumber) {

        Shipment shipment = trackShipment(trackingNumber);

        if (shipment == null) {
            return false;
        }

        if (shipment.getStatus() != ShipmentStatus.OUT_FOR_DELIVERY
                && shipment.getStatus() != ShipmentStatus.FAILED_DELIVERY) {
            return false;
        }

        if (shipment.getDeliveryAttempts() >= 3) {
            return false;
        }

        shipment.incrementDeliveryAttempts();

        shipment.setStatus(ShipmentStatus.FAILED_DELIVERY);

        return repository.update(shipment);
    }






    public boolean confirmDelivery(String trackingNumber) {

        Shipment shipment = trackShipment(trackingNumber);

        if (shipment == null) {
            return false;
        }

        if (shipment.getStatus()
                != ShipmentStatus.OUT_FOR_DELIVERY) {
            return false;
        }

        if (!shipment.isPaid()) {
            return false;
        }

        shipment.setStatus(ShipmentStatus.DELIVERED);

        Driver driver = shipment.getDriver();

        if (driver != null) {
            driver.setAvailable(true);
        }

        return repository.updateWithDriver(shipment, driver);
    }




    public boolean recordPayment(
            String trackingNumber, double amount) {

        Shipment shipment = trackShipment(trackingNumber);

        if (shipment == null || shipment.isPaid()) {
            return false;
        }

        if (shipment.getStatus() == ShipmentStatus.CANCELLED) {
            return false;
        }

        if (Double.compare(amount, shipment.getDeliveryFee()) != 0) {
            return false;
        }

        shipment.setPaid(true);

        return repository.update(shipment);
    }

    public String generateDeliveryReport() {

        int total = 0;
        int delivered = 0;
        int cancelled = 0;
        double revenue = 0;

        for (Shipment shipment : repository.findAll()) {

            total++;

            if (shipment.getStatus() == ShipmentStatus.DELIVERED) {
                delivered++;
            }

            if (shipment.getStatus() == ShipmentStatus.CANCELLED) {
                cancelled++;
            }

            if (shipment.isPaid()) {
                revenue += shipment.getDeliveryFee();
            }
        }

        return "Total Shipments: " + total
                + "\nDelivered: " + delivered
                + "\nCancelled: " + cancelled
                + "\nTotal Revenue: " + revenue + " JOD";
    }

    public Shipment createShipmentInDatabase(
            int id,
            String senderName,
            String receiverName,
            String senderAddress,
            String receiverAddress,
            double weight,
            double length,
            double width,
            double height) throws SQLException {

        Shipment shipment = createShipment(
                id,
                senderName,
                receiverName,
                senderAddress,
                receiverAddress,
                weight,
                length,
                width,
                height);

        databaseRepository.save(shipment);

        return shipment;
    }

    public List<Shipment> getAllShipmentsFromDatabase()
            throws SQLException {

        return databaseRepository.findAll();
    }

    public Shipment trackShipmentInDatabase(
            String trackingNumber) throws SQLException {

        if (trackingNumber == null) {
            return null;
        }

        for (Shipment shipment : databaseRepository.findAll()) {

            if (shipment.getTrackingNumber()
                    .equals(trackingNumber)) {

                return shipment;
            }
        }

        return null;
    }

    public boolean updateShipmentInDatabase(
            Shipment shipment) throws SQLException {

        if (shipment == null) {
            return false;
        }

        return databaseRepository.update(shipment);
    }

}

