package com.parcel.service;

import com.parcel.model.Driver;
import com.parcel.model.Shipment;
import com.parcel.model.ShipmentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class FinalRequirementTest {

    private ShipmentService service;
    private DriverService driverService;

    @BeforeEach
    void setUp() {
        service = new ShipmentService();
        driverService = new DriverService();
    }

    private Shipment create(int id) {
        return service.createShipment(
                id, "Ahmad Ali", "Omar Khaled",
                "Amman Jordan", "Irbid Jordan",
                4.5, 20, 15, 10);
    }

    private Driver driver() {
        return new Driver(
                1, "Ahmad Ali", "0791234567", true);
    }

    // R1: Shipment ID

    @Test
    void shipmentIdBoundary() {
        assertThrows(IllegalArgumentException.class,
                () -> create(0));

        assertNotNull(create(1));
    }

    // R2 and R3: Names and addresses

    @Test
    void validNameAndAddress() {
        assertTrue(service.validateName("Ahmad Ali"));
        assertTrue(service.validateAddress("Amman Jordan"));
    }

    @Test
    void nullNameAndAddress() {
        assertFalse(service.validateName(null));
        assertFalse(service.validateAddress(null));
    }

    @Test
    void nameLowerBoundary() {
        assertFalse(service.validateName("A"));
        assertTrue(service.validateName("AB"));
    }

    @Test
    void nameUpperBoundary() {
        assertTrue(service.validateName("A".repeat(50)));
        assertFalse(service.validateName("A".repeat(51)));
    }

    @Test
    void addressLowerBoundary() {
        assertFalse(service.validateAddress("ABCD"));
        assertTrue(service.validateAddress("ABCDE"));
    }

    @Test
    void addressUpperBoundary() {
        assertTrue(service.validateAddress("A".repeat(100)));
        assertFalse(service.validateAddress("A".repeat(101)));
    }

    @Test
    void invalidNameAndAddress() {
        assertFalse(service.validateName("A"));
        assertFalse(service.validateAddress("ABC"));
    }

    @Test
    void validDefaultShipment() {
        assertNotNull(create(1));
    }

    @Test
    void invalidSenderInformation() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createShipment(
                        1, "A", "Omar Khaled",
                        "Amman Jordan", "Irbid Jordan",
                        4.5, 20, 15, 10));

        assertThrows(IllegalArgumentException.class,
                () -> service.createShipment(
                        1, "Ahmad Ali", "Omar Khaled",
                        "ABC", "Irbid Jordan",
                        4.5, 20, 15, 10));
    }

    @Test
    void invalidReceiverInformation() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createShipment(
                        1, "Ahmad Ali", "A",
                        "Amman Jordan", "Irbid Jordan",
                        4.5, 20, 15, 10));

        assertThrows(IllegalArgumentException.class,
                () -> service.createShipment(
                        1, "Ahmad Ali", "Omar Khaled",
                        "Amman Jordan", "ABC",
                        4.5, 20, 15, 10));
    }

    // R4: Weight

    @Test
    void weightLowerBoundary() {
        assertFalse(service.validateWeight(0.4));
        assertTrue(service.validateWeight(0.5));
    }

    @Test
    void weightUpperBoundary() {
        assertTrue(service.validateWeight(50));
        assertFalse(service.validateWeight(50.1));
    }

    // R5: Dimensions

    @Test
    void dimensionsLowerBoundary() {
        assertFalse(service.validateDimensions(0, 20, 20));
        assertTrue(service.validateDimensions(1, 20, 20));

        assertFalse(service.validateDimensions(20, 0, 20));
        assertTrue(service.validateDimensions(20, 1, 20));

        assertFalse(service.validateDimensions(20, 20, 0));
        assertTrue(service.validateDimensions(20, 20, 1));
    }

    @Test
    void dimensionsUpperBoundary() {
        assertTrue(service.validateDimensions(100, 20, 20));
        assertFalse(service.validateDimensions(101, 20, 20));

        assertTrue(service.validateDimensions(20, 100, 20));
        assertFalse(service.validateDimensions(20, 101, 20));

        assertTrue(service.validateDimensions(20, 20, 100));
        assertFalse(service.validateDimensions(20, 20, 101));
    }

    // R6: Delivery fees

    @Test
    void feeMinimumBoundary() {
        assertThrows(IllegalArgumentException.class,
                () -> service.calculateDeliveryFee(0.4));

        assertEquals(3.0,
                service.calculateDeliveryFee(0.5));
    }

    @Test
    void feeFirstTierBoundary() {
        assertEquals(3.0,
                service.calculateDeliveryFee(5));

        assertEquals(5.0,
                service.calculateDeliveryFee(5.1));
    }

    @Test
    void feeSecondTierBoundary() {
        assertEquals(5.0,
                service.calculateDeliveryFee(20));

        assertEquals(10.0,
                service.calculateDeliveryFee(20.1));
    }

    @Test
    void feeMaximumBoundary() {
        assertEquals(10.0,
                service.calculateDeliveryFee(50));

        assertThrows(IllegalArgumentException.class,
                () -> service.calculateDeliveryFee(50.1));
    }

    // R8: Tracking

    @Test
    void trackingEmptyAndValid() {
        Shipment shipment = create(1);

        assertNull(service.trackShipment(""));

        assertNotNull(service.trackShipment(
                shipment.getTrackingNumber()));
    }

    // R9: Status transitions

    @Test
    void retryAttemptsBoundary() {
        Shipment first = create(1);
        first.setStatus(ShipmentStatus.FAILED_DELIVERY);

        first.incrementDeliveryAttempts();
        first.incrementDeliveryAttempts();

        assertTrue(service.updateShipmentStatus(
                first.getTrackingNumber(),
                ShipmentStatus.OUT_FOR_DELIVERY));

        Shipment second = create(2);
        second.setStatus(ShipmentStatus.FAILED_DELIVERY);

        second.incrementDeliveryAttempts();
        second.incrementDeliveryAttempts();
        second.incrementDeliveryAttempts();

        assertFalse(service.updateShipmentStatus(
                second.getTrackingNumber(),
                ShipmentStatus.OUT_FOR_DELIVERY));
    }

    @Test
    void invalidStatusTransitions() {
        Shipment shipment = create(1);

        shipment.setStatus(ShipmentStatus.PICKED_UP);

        assertFalse(service.updateShipmentStatus(
                shipment.getTrackingNumber(),
                ShipmentStatus.DELIVERED));

        shipment.setStatus(ShipmentStatus.IN_TRANSIT);

        assertFalse(service.updateShipmentStatus(
                shipment.getTrackingNumber(),
                ShipmentStatus.CREATED));
    }

    // R10: Driver assignment

    @Test
    void driverAvailability() {
        Shipment first = create(1);
        Shipment second = create(2);

        Driver available = driver();

        Driver unavailable = new Driver(
                2, "Omar Ali", "0781234567", false);

        assertTrue(service.assignDriver(
                first.getTrackingNumber(), available));

        assertFalse(service.assignDriver(
                second.getTrackingNumber(), unavailable));
    }

    @Test
    void terminalShipmentDriverAssignment() {
        Shipment first = create(1);
        first.setStatus(ShipmentStatus.CANCELLED);

        assertFalse(service.assignDriver(
                first.getTrackingNumber(), driver()));

        Shipment second = create(2);
        second.setStatus(ShipmentStatus.DELIVERED);

        assertFalse(service.assignDriver(
                second.getTrackingNumber(), driver()));
    }

    // R11: Driver registration

    @Test
    void driverIdBoundary() {
        assertThrows(IllegalArgumentException.class,
                () -> driverService.registerDriver(
                        0, "Ahmad Ali", "0791234567"));

        assertNotNull(driverService.registerDriver(
                1, "Ahmad Ali", "0791234567"));
    }

    @Test
    void driverNameLowerBoundary() {
        assertThrows(IllegalArgumentException.class,
                () -> driverService.registerDriver(
                        1, "A", "0791234567"));

        assertNotNull(driverService.registerDriver(
                1, "AB", "0791234567"));
    }

    @Test
    void driverNameUpperBoundary() {
        assertNotNull(driverService.registerDriver(
                1, "A".repeat(50), "0791234567"));

        assertThrows(IllegalArgumentException.class,
                () -> driverService.registerDriver(
                        1, "A".repeat(51), "0791234567"));
    }

    @Test
    void driverPhoneLowerBoundary() {
        assertThrows(IllegalArgumentException.class,
                () -> driverService.registerDriver(
                        1, "Ahmad Ali", "079123456"));

        assertNotNull(driverService.registerDriver(
                1, "Ahmad Ali", "0791234567"));
    }

    @Test
    void driverPhoneUpperBoundary() {
        assertNotNull(driverService.registerDriver(
                1, "Ahmad Ali", "0791234567"));

        assertThrows(IllegalArgumentException.class,
                () -> driverService.registerDriver(
                        1, "Ahmad Ali", "07912345678"));
    }

    // R12: Driver update

    @Test
    void updateNameLowerBoundary() {
        Driver d = driver();

        assertFalse(driverService.updateDriver(
                d, "A", "0791234567"));

        assertTrue(driverService.updateDriver(
                d, "AB", "0791234567"));
    }

    @Test
    void updateNameUpperBoundary() {
        Driver d = driver();

        assertTrue(driverService.updateDriver(
                d, "A".repeat(50), "0791234567"));

        assertFalse(driverService.updateDriver(
                d, "A".repeat(51), "0791234567"));
    }

    @Test
    void updatePhoneLowerBoundary() {
        Driver d = driver();

        assertFalse(driverService.updateDriver(
                d, "Ahmad Ali", "079123456"));

        assertTrue(driverService.updateDriver(
                d, "Ahmad Ali", "0791234567"));
    }

    @Test
    void updatePhoneUpperBoundary() {
        Driver d = driver();

        assertTrue(driverService.updateDriver(
                d, "Ahmad Ali", "0791234567"));

        assertFalse(driverService.updateDriver(
                d, "Ahmad Ali", "07912345678"));
    }

    @Test
    void invalidDriverUpdate() {
        Driver d = driver();

        assertFalse(driverService.updateDriver(
                d, "", "123"));

        assertFalse(driverService.updateDriver(
                d, "Ahmad Ali", "123"));
    }

    // R13: Search

    @Test
    void searchKeywordBoundary() {
        create(1);

        assertTrue(service.searchShipments("").isEmpty());

        assertEquals(1,
                service.searchShipments("A").size());
    }

    // R15: Pickup date

    @Test
    void pickupDateBoundary() {
        Shipment shipment = create(1);

        assertFalse(service.schedulePickup(
                shipment.getTrackingNumber(),
                LocalDate.now().minusDays(1)));

        assertTrue(service.schedulePickup(
                shipment.getTrackingNumber(),
                LocalDate.now()));
    }

    // R16: Cancellation

    @Test
    void cancelPaidAndUnpaid() {
        Shipment first = create(1);
        Shipment second = create(2);

        assertTrue(service.cancelShipment(
                first.getTrackingNumber()));

        assertTrue(service.recordPayment(
                second.getTrackingNumber(), 3.0));

        assertFalse(service.cancelShipment(
                second.getTrackingNumber()));
    }

    // R18: Confirm delivery

    @Test
    void confirmPaidAndUnpaid() {
        Shipment shipment = create(1);

        shipment.setStatus(
                ShipmentStatus.OUT_FOR_DELIVERY);

        assertFalse(service.confirmDelivery(
                shipment.getTrackingNumber()));

        assertTrue(service.recordPayment(
                shipment.getTrackingNumber(), 3.0));

        assertTrue(service.confirmDelivery(
                shipment.getTrackingNumber()));

        assertEquals(ShipmentStatus.DELIVERED,
                shipment.getStatus());
    }

    // R19: Payment boundaries

    @Test
    void paymentLowerBoundary() {
        Shipment shipment = create(1);

        assertFalse(service.recordPayment(
                shipment.getTrackingNumber(), 2.99));

        assertTrue(service.recordPayment(
                shipment.getTrackingNumber(), 3.00));
    }

    @Test
    void paymentUpperBoundary() {
        Shipment first = create(1);
        Shipment second = create(2);

        assertTrue(service.recordPayment(
                first.getTrackingNumber(), 3.00));

        assertFalse(service.recordPayment(
                second.getTrackingNumber(), 3.01));
    }

    // R20: Delivery report

    @Test
    void reportPaidDeliveredShipment() {
        Shipment shipment = create(1);

        shipment.setStatus(
                ShipmentStatus.OUT_FOR_DELIVERY);

        assertTrue(service.recordPayment(
                shipment.getTrackingNumber(), 3.0));

        assertTrue(service.confirmDelivery(
                shipment.getTrackingNumber()));

        String report = service.generateDeliveryReport();

        assertTrue(report.contains("Total Shipments: 1"));
        assertTrue(report.contains("Delivered: 1"));
        assertTrue(report.contains("Total Revenue: 3.0 JOD"));
    }

    @Test
    void reportCancelledShipment() {
        Shipment shipment = create(1);

        assertTrue(service.cancelShipment(
                shipment.getTrackingNumber()));

        String report = service.generateDeliveryReport();

        assertTrue(report.contains("Total Shipments: 1"));
        assertTrue(report.contains("Cancelled: 1"));
        assertTrue(report.contains("Total Revenue: 0.0 JOD"));
    }

    @Test
    void reportRecordCountBoundary() {
        assertTrue(service.generateDeliveryReport()
                .contains("Total Shipments: 0"));

        create(1);

        assertTrue(service.generateDeliveryReport()
                .contains("Total Shipments: 1"));
    }

    @Test
    void reportCreatedUnpaidShipment() {
        create(1);

        String report = service.generateDeliveryReport();

        assertTrue(report.contains("Total Shipments: 1"));
        assertTrue(report.contains("Delivered: 0"));
        assertTrue(report.contains("Cancelled: 0"));
        assertTrue(report.contains("Total Revenue: 0.0 JOD"));
    }
}