
package com.parcel.service;

import com.parcel.model.Driver;
import com.parcel.model.Shipment;
import com.parcel.model.ShipmentStatus;
import com.parcel.repository.ShipmentRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdditionalShipmentServiceTest {

    private final ShipmentService service =
            new ShipmentService();

    private Shipment createShipment() {
        return service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);
    }

    @Test
    void testRejectSkippingStatus() {
        Shipment shipment = createShipment();

        assertFalse(service.updateShipmentStatus(
                shipment.getTrackingNumber(),
                ShipmentStatus.IN_TRANSIT));

        assertEquals(ShipmentStatus.CREATED,
                shipment.getStatus());
    }

    @Test
    void testInvalidPickedUpTransition() {
        Shipment shipment = createShipment();

        shipment.setStatus(ShipmentStatus.PICKED_UP);

        assertFalse(service.updateShipmentStatus(
                shipment.getTrackingNumber(),
                ShipmentStatus.DELIVERED));
    }

    @Test
    void testInvalidInTransitTransition() {
        Shipment shipment = createShipment();

        shipment.setStatus(ShipmentStatus.IN_TRANSIT);

        assertFalse(service.updateShipmentStatus(
                shipment.getTrackingNumber(),
                ShipmentStatus.CREATED));
    }

    @Test
    void testValidOutForDeliveryTransition() {
        Shipment shipment = createShipment();

        shipment.setStatus(ShipmentStatus.IN_TRANSIT);

        assertTrue(service.updateShipmentStatus(
                shipment.getTrackingNumber(),
                ShipmentStatus.OUT_FOR_DELIVERY));
    }

    @Test
    void testRetryFailedDelivery() {
        Shipment shipment = createShipment();

        shipment.setStatus(ShipmentStatus.FAILED_DELIVERY);
        shipment.incrementDeliveryAttempts();

        assertTrue(service.updateShipmentStatus(
                shipment.getTrackingNumber(),
                ShipmentStatus.OUT_FOR_DELIVERY));
    }

    @Test
    void testRejectRetryAfterThreeAttempts() {
        Shipment shipment = createShipment();

        shipment.setStatus(ShipmentStatus.FAILED_DELIVERY);

        for (int i = 0; i < 3; i++) {
            shipment.incrementDeliveryAttempts();
        }

        assertFalse(service.updateShipmentStatus(
                shipment.getTrackingNumber(),
                ShipmentStatus.OUT_FOR_DELIVERY));
    }

    @Test
    void testInvalidFailedDeliveryTransition() {
        Shipment shipment = createShipment();

        shipment.setStatus(ShipmentStatus.FAILED_DELIVERY);

        assertFalse(service.updateShipmentStatus(
                shipment.getTrackingNumber(),
                ShipmentStatus.CREATED));
    }

    @Test
    void testCannotUpdateDeliveredShipment() {
        Shipment shipment = createShipment();

        shipment.setStatus(ShipmentStatus.DELIVERED);

        assertFalse(service.updateShipmentStatus(
                shipment.getTrackingNumber(),
                ShipmentStatus.PICKED_UP));
    }

    @Test
    void testCannotCancelPaidShipment() {
        Shipment shipment = createShipment();

        assertTrue(service.recordPayment(
                shipment.getTrackingNumber(),
                shipment.getDeliveryFee()));

        assertFalse(service.cancelShipment(
                shipment.getTrackingNumber()));

        assertEquals(ShipmentStatus.CREATED,
                shipment.getStatus());
    }

    @Test
    void testCancelShipmentWithDriver() {
        Shipment shipment = createShipment();

        Driver driver = new Driver(
                1, "Ahmad Ali", "0791234567", true);

        assertTrue(service.assignDriver(
                shipment.getTrackingNumber(), driver));

        assertTrue(service.cancelShipment(
                shipment.getTrackingNumber()));

        assertTrue(driver.isAvailable());
        assertNull(shipment.getDriver());
    }

    @Test
    void testStatusRepositoryUpdateFailure() {
        ShipmentRepository repository =
                new ShipmentRepository() {

                    @Override
                    public boolean update(Shipment shipment) {
                        return false;
                    }
                };

        ShipmentService failingService =
                new ShipmentService(repository);

        Shipment shipment = failingService.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        assertFalse(failingService.updateShipmentStatus(
                shipment.getTrackingNumber(),
                ShipmentStatus.PICKED_UP));

        assertEquals(ShipmentStatus.CREATED,
                shipment.getStatus());
    }

    @Test
    void testAssignDriverRepositoryFailure() {
        ShipmentRepository repository =
                new ShipmentRepository() {

                    @Override
                    public boolean updateWithDriver(
                            Shipment shipment, Driver driver) {
                        return false;
                    }
                };

        ShipmentService failingService =
                new ShipmentService(repository);

        Shipment shipment = failingService.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        Driver driver = new Driver(
                1, "Ahmad Ali", "0791234567", true);

        assertFalse(failingService.assignDriver(
                shipment.getTrackingNumber(), driver));

        assertTrue(driver.isAvailable());
        assertNull(shipment.getDriver());
    }
}
