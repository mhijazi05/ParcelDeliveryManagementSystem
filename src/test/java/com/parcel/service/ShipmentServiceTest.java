
package com.parcel.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.parcel.model.Shipment;
import com.parcel.model.ShipmentStatus;
import java.util.List;
import com.parcel.model.Driver;
import java.time.LocalDate;
class ShipmentServiceTest {

    ShipmentService service = new ShipmentService();

    @Test
    void testValidName() {
        assertTrue(service.validateName("Ahmad"));
    }

    @Test
    void testNullName() {
        assertFalse(service.validateName(null));
    }

    @Test
    void testShortName() {
        assertFalse(service.validateName("A"));
    }

    @Test
    void testLongName() {
        assertFalse(service.validateName("A".repeat(51)));
    }

    @Test
    void testNameBoundaries() {
        assertTrue(service.validateName("AB"));
        assertTrue(service.validateName("A".repeat(50)));
    }

    @Test
    void testValidWeight() {
        assertTrue(service.validateWeight(10));
    }

    @Test
    void testLowWeight() {
        assertFalse(service.validateWeight(0.49));
    }

    @Test
    void testHighWeight() {
        assertFalse(service.validateWeight(50.01));
    }

    @Test
    void testWeightBoundaries() {
        assertTrue(service.validateWeight(0.5));
        assertTrue(service.validateWeight(50));
    }

    @Test
    void testSmallDeliveryFee() {
        assertEquals(3.0, service.calculateDeliveryFee(5));
    }

    @Test
    void testMediumDeliveryFee() {
        assertEquals(5.0, service.calculateDeliveryFee(20));
    }

    @Test
    void testLargeDeliveryFee() {
        assertEquals(10.0, service.calculateDeliveryFee(30));
    }

    @Test
    void testInvalidDeliveryFee() {
        assertThrows(IllegalArgumentException.class,
                () -> service.calculateDeliveryFee(0));
    }


    @Test
    void testValidAddress() {
        assertTrue(service.validateAddress("Amman Jordan"));
    }

    @Test
    void testNullAddress() {
        assertFalse(service.validateAddress(null));
    }

    @Test
    void testShortAddress() {
        assertFalse(service.validateAddress("ABCD"));
    }

    @Test
    void testLongAddress() {
        assertFalse(service.validateAddress("A".repeat(101)));
    }

    @Test
    void testAddressBoundaries() {
        assertTrue(service.validateAddress("ABCDE"));
        assertTrue(service.validateAddress("A".repeat(100)));
    }

    @Test
    void testValidDimensions() {
        assertTrue(service.validateDimensions(20, 30, 40));
    }

    @Test
    void testLowLength() {
        assertFalse(service.validateDimensions(0.99, 20, 20));
    }

    @Test
    void testHighLength() {
        assertFalse(service.validateDimensions(100.01, 20, 20));
    }

    @Test
    void testLowWidth() {
        assertFalse(service.validateDimensions(20, 0.99, 20));
    }

    @Test
    void testHighWidth() {
        assertFalse(service.validateDimensions(20, 100.01, 20));
    }

    @Test
    void testLowHeight() {
        assertFalse(service.validateDimensions(20, 20, 0.99));
    }

    @Test
    void testHighHeight() {
        assertFalse(service.validateDimensions(20, 20, 100.01));
    }

    @Test
    void testDimensionsBoundaries() {
        assertTrue(service.validateDimensions(1, 1, 1));
        assertTrue(service.validateDimensions(100, 100, 100));
    }

    @Test
    void testCreateValidShipment() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        assertNotNull(shipment);
        assertEquals(1, shipment.getShipmentId());
        assertEquals("Ahmad", shipment.getSenderName());
        assertEquals("Omar", shipment.getReceiverName());
        assertEquals("Amman Jordan", shipment.getSenderAddress());
        assertEquals("Irbid Jordan", shipment.getReceiverAddress());
        assertEquals(10.0, shipment.getWeight());
        assertEquals(20.0, shipment.getLength());
        assertEquals(30.0, shipment.getWidth());
        assertEquals(40.0, shipment.getHeight());
        assertEquals(5.0, shipment.getDeliveryFee());
        assertEquals(ShipmentStatus.CREATED, shipment.getStatus());
        assertTrue(shipment.getTrackingNumber().startsWith("TRK-"));
    }

    @Test
    void testCreateShipmentInvalidId() {
        assertThrows(IllegalArgumentException.class, () ->
                service.createShipment(
                        0, "Ahmad", "Omar",
                        "Amman Jordan", "Irbid Jordan",
                        10, 20, 30, 40));
    }

    @Test
    void testCreateShipmentInvalidSender() {
        assertThrows(IllegalArgumentException.class, () ->
                service.createShipment(
                        1, "A", "Omar",
                        "Amman Jordan", "Irbid Jordan",
                        10, 20, 30, 40));
    }

    @Test
    void testCreateShipmentInvalidReceiver() {
        assertThrows(IllegalArgumentException.class, () ->
                service.createShipment(
                        1, "Ahmad", "O",
                        "Amman Jordan", "Irbid Jordan",
                        10, 20, 30, 40));
    }

    @Test
    void testCreateShipmentInvalidSenderAddress() {
        assertThrows(IllegalArgumentException.class, () ->
                service.createShipment(
                        1, "Ahmad", "Omar",
                        "ABC", "Irbid Jordan",
                        10, 20, 30, 40));
    }

    @Test
    void testCreateShipmentInvalidReceiverAddress() {
        assertThrows(IllegalArgumentException.class, () ->
                service.createShipment(
                        1, "Ahmad", "Omar",
                        "Amman Jordan", "ABC",
                        10, 20, 30, 40));
    }

    @Test
    void testCreateShipmentInvalidWeight() {
        assertThrows(IllegalArgumentException.class, () ->
                service.createShipment(
                        1, "Ahmad", "Omar",
                        "Amman Jordan", "Irbid Jordan",
                        51, 20, 30, 40));
    }

    @Test
    void testCreateShipmentInvalidDimensions() {
        assertThrows(IllegalArgumentException.class, () ->
                service.createShipment(
                        1, "Ahmad", "Omar",
                        "Amman Jordan", "Irbid Jordan",
                        10, 101, 30, 40));
    }

    @Test
    void testTrackExistingShipment() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        Shipment result = service.trackShipment(
                shipment.getTrackingNumber());

        assertNotNull(result);
        assertEquals(shipment, result);
    }

    @Test
    void testTrackNonExistingShipment() {
        assertNull(service.trackShipment("TRK-INVALID"));
    }

    @Test
    void testTrackNullNumber() {
        assertNull(service.trackShipment(null));
    }

    @Test
    void testTrackEmptyNumber() {
        assertNull(service.trackShipment(""));
    }

    @Test
    void testTrackSecondShipment() {
        service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        Shipment second = service.createShipment(
                2, "Ali", "Khaled",
                "Amman Jordan", "Zarqa Jordan",
                15, 20, 30, 40);

        assertNull(service.trackShipment("TRK-INVALID"));
        assertEquals(second, service.trackShipment(
                second.getTrackingNumber()));
    }

    @Test
    void testUpdateValidStatus() {

        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        assertTrue(service.updateShipmentStatus(
                shipment.getTrackingNumber(),
                ShipmentStatus.PICKED_UP));

        assertTrue(service.updateShipmentStatus(
                shipment.getTrackingNumber(),
                ShipmentStatus.IN_TRANSIT));

        assertEquals(ShipmentStatus.IN_TRANSIT,
                shipment.getStatus());
    }


    @Test
    void testUpdateNonExistingShipment() {
        assertFalse(service.updateShipmentStatus(
                "INVALID", ShipmentStatus.DELIVERED));
    }

    @Test
    void testUpdateNullStatus() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        assertFalse(service.updateShipmentStatus(
                shipment.getTrackingNumber(), null));
    }
    @Test
    void testSearchBySender() {
        service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        assertEquals(1,
                service.searchShipments("ahmad").size());
    }

    @Test
    void testSearchByReceiver() {
        service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        assertEquals(1,
                service.searchShipments("Omar").size());
    }

    @Test
    void testSearchByTrackingNumber() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        assertEquals(1, service.searchShipments(
                shipment.getTrackingNumber()).size());
    }

    @Test
    void testSearchNoResults() {
        service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        assertTrue(service.searchShipments(
                "Unknown").isEmpty());
    }

    @Test
    void testSearchNull() {
        assertTrue(service.searchShipments(null).isEmpty());
    }

    @Test
    void testSearchEmpty() {
        assertTrue(service.searchShipments("").isEmpty());
    }

    @Test
    void testSearchBlank() {
        assertTrue(service.searchShipments("   ").isEmpty());
    }
    @Test
    void testFilterByStatus() {
        Shipment first = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        service.createShipment(
                2, "Ali", "Khaled",
                "Amman Jordan", "Zarqa Jordan",
                15, 20, 30, 40);


        assertTrue(service.updateShipmentStatus(
                first.getTrackingNumber(),
                ShipmentStatus.PICKED_UP));

        assertTrue(service.updateShipmentStatus(
                first.getTrackingNumber(),
                ShipmentStatus.IN_TRANSIT));

        assertTrue(service.updateShipmentStatus(
                first.getTrackingNumber(),
                ShipmentStatus.OUT_FOR_DELIVERY));

        assertTrue(service.recordPayment(
                first.getTrackingNumber(),
                first.getDeliveryFee()));

        assertTrue(service.confirmDelivery(
                first.getTrackingNumber()));


        List<Shipment> results =
                service.filterShipmentsByStatus(
                        ShipmentStatus.DELIVERED);

        assertEquals(1, results.size());
        assertEquals(first, results.get(0));
    }

    @Test
    void testFilterNoResults() {
        service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        assertTrue(service.filterShipmentsByStatus(
                ShipmentStatus.CANCELLED).isEmpty());
    }

    @Test
    void testFilterNullStatus() {
        assertTrue(service.filterShipmentsByStatus(
                null).isEmpty());
    }

    @Test
    void testAssignAvailableDriver() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        Driver driver = new Driver(
                1, "Ali", "0791234567", true);

        assertTrue(service.assignDriver(
                shipment.getTrackingNumber(), driver));

        assertEquals(driver, shipment.getDriver());
        assertFalse(driver.isAvailable());
    }

    @Test
    void testAssignUnavailableDriver() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        Driver driver = new Driver(
                1, "Ali", "0791234567", false);

        assertFalse(service.assignDriver(
                shipment.getTrackingNumber(), driver));
    }

    @Test
    void testAssignNullDriver() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        assertFalse(service.assignDriver(
                shipment.getTrackingNumber(), null));
    }

    @Test
    void testAssignDriverInvalidShipment() {
        Driver driver = new Driver(
                1, "Ali", "0791234567", true);

        assertFalse(service.assignDriver("INVALID", driver));
    }

    @Test
    void testAssignSecondDriver() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        Driver first = new Driver(
                1, "Ali", "0791234567", true);

        Driver second = new Driver(
                2, "Khaled", "0781234567", true);

        service.assignDriver(
                shipment.getTrackingNumber(), first);

        assertFalse(service.assignDriver(
                shipment.getTrackingNumber(), second));
    }

    @Test
    void testAssignDriverToCancelledShipment() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        shipment.setStatus(ShipmentStatus.CANCELLED);

        Driver driver = new Driver(
                1, "Ali", "0791234567", true);

        assertFalse(service.assignDriver(
                shipment.getTrackingNumber(), driver));
    }

    @Test
    void testAssignDriverToDeliveredShipment() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        shipment.setStatus(ShipmentStatus.DELIVERED);

        Driver driver = new Driver(
                1, "Ali", "0791234567", true);

        assertFalse(service.assignDriver(
                shipment.getTrackingNumber(), driver));
    }

    @Test
    void testSchedulePickupToday() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        LocalDate date = LocalDate.now();

        assertTrue(service.schedulePickup(
                shipment.getTrackingNumber(), date));

        assertEquals(date, shipment.getPickupDate());
    }

    @Test
    void testScheduleFuturePickup() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        assertTrue(service.schedulePickup(
                shipment.getTrackingNumber(),
                LocalDate.now().plusDays(1)));
    }

    @Test
    void testSchedulePastPickup() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        assertFalse(service.schedulePickup(
                shipment.getTrackingNumber(),
                LocalDate.now().minusDays(1)));
    }

    @Test
    void testScheduleNullDate() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        assertFalse(service.schedulePickup(
                shipment.getTrackingNumber(), null));
    }

    @Test
    void testScheduleInvalidShipment() {
        assertFalse(service.schedulePickup(
                "INVALID", LocalDate.now()));
    }

    @Test
    void testScheduleCancelledShipment() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        shipment.setStatus(ShipmentStatus.CANCELLED);

        assertFalse(service.schedulePickup(
                shipment.getTrackingNumber(),
                LocalDate.now()));
    }

    @Test
    void testCancelCreatedShipment() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        assertTrue(service.cancelShipment(
                shipment.getTrackingNumber()));

        assertEquals(ShipmentStatus.CANCELLED,
                shipment.getStatus());
    }

    @Test
    void testCancelInvalidShipment() {
        assertFalse(service.cancelShipment("INVALID"));
    }

    @Test
    void testCancelInTransitShipment() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        shipment.setStatus(ShipmentStatus.IN_TRANSIT);

        assertFalse(service.cancelShipment(
                shipment.getTrackingNumber()));
    }

    @Test
    void testCancelShipmentWithDriver() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        Driver driver = new Driver(
                1, "Ali", "0791234567", true);

        service.assignDriver(
                shipment.getTrackingNumber(), driver);

        assertTrue(service.cancelShipment(
                shipment.getTrackingNumber()));

        assertTrue(driver.isAvailable());
        assertNull(shipment.getDriver());
    }

    @Test
    void testRecordDeliveryAttempt() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        shipment.setStatus(ShipmentStatus.OUT_FOR_DELIVERY);

        assertTrue(service.recordDeliveryAttempt(
                shipment.getTrackingNumber()));

        assertEquals(1, shipment.getDeliveryAttempts());
        assertEquals(ShipmentStatus.FAILED_DELIVERY,
                shipment.getStatus());
    }

    @Test
    void testMaximumDeliveryAttempts() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        shipment.setStatus(ShipmentStatus.OUT_FOR_DELIVERY);

        String tracking = shipment.getTrackingNumber();

        assertTrue(service.recordDeliveryAttempt(tracking));
        assertTrue(service.recordDeliveryAttempt(tracking));
        assertTrue(service.recordDeliveryAttempt(tracking));
        assertFalse(service.recordDeliveryAttempt(tracking));

        assertEquals(3, shipment.getDeliveryAttempts());
    }

    @Test
    void testAttemptInvalidShipment() {
        assertFalse(service.recordDeliveryAttempt("INVALID"));
    }

    @Test
    void testAttemptInvalidStatus() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        assertFalse(service.recordDeliveryAttempt(
                shipment.getTrackingNumber()));
    }

    @Test
    void testConfirmSuccessfulDelivery() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        shipment.setStatus(ShipmentStatus.OUT_FOR_DELIVERY);
        shipment.setPaid(true);

        assertTrue(service.confirmDelivery(
                shipment.getTrackingNumber()));

        assertEquals(ShipmentStatus.DELIVERED,
                shipment.getStatus());
    }

    @Test
    void testConfirmUnpaidShipment() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        shipment.setStatus(ShipmentStatus.OUT_FOR_DELIVERY);

        assertFalse(service.confirmDelivery(
                shipment.getTrackingNumber()));
    }

    @Test
    void testConfirmInvalidShipment() {
        assertFalse(service.confirmDelivery("INVALID"));
    }

    @Test
    void testConfirmInvalidStatus() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        assertFalse(service.confirmDelivery(
                shipment.getTrackingNumber()));
    }

    @Test
    void testConfirmDeliveryWithDriver() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        Driver driver = new Driver(
                1, "Ali", "0791234567", true);

        service.assignDriver(
                shipment.getTrackingNumber(), driver);

        shipment.setStatus(ShipmentStatus.OUT_FOR_DELIVERY);
        shipment.setPaid(true);

        assertTrue(service.confirmDelivery(
                shipment.getTrackingNumber()));

        assertTrue(driver.isAvailable());
    }

    @Test
    void testValidPayment() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        assertTrue(service.recordPayment(
                shipment.getTrackingNumber(), 5.0));

        assertTrue(shipment.isPaid());
    }

    @Test
    void testInvalidPaymentAmount() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        assertFalse(service.recordPayment(
                shipment.getTrackingNumber(), 4.99));

        assertFalse(service.recordPayment(
                shipment.getTrackingNumber(), 5.01));

        assertFalse(shipment.isPaid());
    }

    @Test
    void testDuplicatePayment() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        assertTrue(service.recordPayment(
                shipment.getTrackingNumber(), 5.0));

        assertFalse(service.recordPayment(
                shipment.getTrackingNumber(), 5.0));
    }

    @Test
    void testPaymentInvalidShipment() {
        assertFalse(service.recordPayment("INVALID", 5.0));
    }

    @Test
    void testPaymentCancelledShipment() {
        Shipment shipment = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        service.cancelShipment(shipment.getTrackingNumber());

        assertFalse(service.recordPayment(
                shipment.getTrackingNumber(), 5.0));
    }

    @Test
    void testEmptyReport() {
        String report = service.generateDeliveryReport();

        assertTrue(report.contains("Total Shipments: 0"));
        assertTrue(report.contains("Delivered: 0"));
        assertTrue(report.contains("Cancelled: 0"));
        assertTrue(report.contains("Total Revenue: 0.0 JOD"));
    }

    @Test
    void testReportWithShipments() {
        Shipment first = service.createShipment(
                1, "Ahmad", "Omar",
                "Amman Jordan", "Irbid Jordan",
                10, 20, 30, 40);

        Shipment second = service.createShipment(
                2, "Ali", "Khaled",
                "Amman Jordan", "Zarqa Jordan",
                15, 20, 30, 40);

        first.setStatus(ShipmentStatus.DELIVERED);
        first.setPaid(true);

        second.setStatus(ShipmentStatus.CANCELLED);

        String report = service.generateDeliveryReport();

        assertTrue(report.contains("Total Shipments: 2"));
        assertTrue(report.contains("Delivered: 1"));
        assertTrue(report.contains("Cancelled: 1"));
        assertTrue(report.contains("Total Revenue: 5.0 JOD"));
    }

}
