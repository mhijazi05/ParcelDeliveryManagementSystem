
package com.parcel.repository;

import com.parcel.model.Driver;
import com.parcel.model.Shipment;
import com.parcel.model.ShipmentStatus;
import com.parcel.service.DriverService;
import com.parcel.service.ShipmentService;
import com.parcel.util.DatabaseConnection;

import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseIntegrationTest {

    private ShipmentService shipmentService;
    private DriverService driverService;

    @BeforeAll
    static void configureDatabase() {

        System.setProperty("db.url",
                "jdbc:mysql://localhost:3306/parcel_delivery_test_db");
    }

    @BeforeEach
    void setUp() throws Exception {

        try (Connection connection =
                     DatabaseConnection.getConnection();
             Statement statement =
                     connection.createStatement()) {

            assertEquals("parcel_delivery_test_db",
                    connection.getCatalog());

            statement.executeUpdate("DELETE FROM shipments");
            statement.executeUpdate("DELETE FROM drivers");
        }

        shipmentService = new ShipmentService(
                new PersistentShipmentRepository());

        driverService = new DriverService();
    }

    @AfterAll
    static void restoreDatabase() {

        System.clearProperty("db.url");
    }

    private Shipment createShipment() {

        return shipmentService.createShipment(
                1, "Ahmad Ali", "Omar Khaled",
                "Amman Jordan", "Irbid Jordan",
                4.5, 20, 15, 10);
    }

    @Test
    void testDatabaseConnection() throws Exception {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            assertFalse(connection.isClosed());
        }
    }

    @Test
    void testSaveAndRetrieveShipment() {

        Shipment shipment = createShipment();

        Shipment saved = shipmentService.trackShipment(
                shipment.getTrackingNumber());

        assertNotNull(saved);
        assertEquals("Ahmad Ali", saved.getSenderName());
        assertEquals(3.0, saved.getDeliveryFee(), 0.001);
    }

    @Test
    void testRegisterDriver() throws Exception {

        driverService.registerDriverInDatabase(
                1, "Ahmad Ali", "0791234567");

        assertEquals(1,
                driverService.getAllDrivers().size());
    }

    @Test
    void testUpdateDriver() throws Exception {

        Driver driver =
                driverService.registerDriverInDatabase(
                        1, "Ahmad Ali", "0791234567");

        assertTrue(driverService.updateDriverInDatabase(
                driver, "Omar Ali", "0781234567"));

        Driver saved = driverService.getAllDrivers().get(0);

        assertEquals("Omar Ali", saved.getName());
        assertEquals("0781234567", saved.getPhoneNumber());
    }

    @Test
    void testAssignDriver() throws Exception {

        Shipment shipment = createShipment();

        Driver driver =
                driverService.registerDriverInDatabase(
                        1, "Ahmad Ali", "0791234567");

        assertTrue(shipmentService.assignDriver(
                shipment.getTrackingNumber(), driver));

        Shipment saved = shipmentService.trackShipment(
                shipment.getTrackingNumber());

        assertNotNull(saved.getDriver());
        assertFalse(saved.getDriver().isAvailable());
    }

    @Test
    void testSchedulePickup() {

        Shipment shipment = createShipment();

        LocalDate date = LocalDate.now().plusDays(1);

        assertTrue(shipmentService.schedulePickup(
                shipment.getTrackingNumber(), date));

        Shipment saved = shipmentService.trackShipment(
                shipment.getTrackingNumber());

        assertEquals(date, saved.getPickupDate());
    }

    @Test
    void testCancelShipment() {

        Shipment shipment = createShipment();

        assertTrue(shipmentService.cancelShipment(
                shipment.getTrackingNumber()));

        Shipment saved = shipmentService.trackShipment(
                shipment.getTrackingNumber());

        assertEquals(ShipmentStatus.CANCELLED,
                saved.getStatus());
    }

    @Test
    void testRecordPayment() {

        Shipment shipment = createShipment();

        assertTrue(shipmentService.recordPayment(
                shipment.getTrackingNumber(),
                shipment.getDeliveryFee()));

        Shipment saved = shipmentService.trackShipment(
                shipment.getTrackingNumber());

        assertTrue(saved.isPaid());
    }

    @Test
    void testCompleteDelivery() throws Exception {

        Shipment shipment = createShipment();

        String tracking = shipment.getTrackingNumber();

        Driver driver =
                driverService.registerDriverInDatabase(
                        1, "Ahmad Ali", "0791234567");

        assertTrue(shipmentService.assignDriver(
                tracking, driver));

        assertTrue(shipmentService.updateShipmentStatus(
                tracking, ShipmentStatus.PICKED_UP));

        assertTrue(shipmentService.updateShipmentStatus(
                tracking, ShipmentStatus.IN_TRANSIT));

        assertTrue(shipmentService.updateShipmentStatus(
                tracking, ShipmentStatus.OUT_FOR_DELIVERY));

        assertTrue(shipmentService.recordPayment(
                tracking, shipment.getDeliveryFee()));

        assertTrue(shipmentService.confirmDelivery(tracking));

        Shipment saved =
                shipmentService.trackShipment(tracking);

        assertEquals(ShipmentStatus.DELIVERED,
                saved.getStatus());

        assertTrue(saved.isPaid());
        assertTrue(saved.getDriver().isAvailable());
    }

    @Test
    void testMissingShipment() {

        assertNull(shipmentService.trackShipment(
                "INVALID-TRACKING"));
    }

    @Test
    void testDeliveryReport() {

        createShipment();

        String report =
                shipmentService.generateDeliveryReport();

        assertTrue(report.contains("Total Shipments: 1"));
    }

    @Test
    void testCreateShipmentInDatabase() throws Exception {

        ShipmentService service = new ShipmentService();

        Shipment shipment = service.createShipmentInDatabase(
                10, "Ahmad Ali", "Omar Khaled",
                "Amman Jordan", "Irbid Jordan",
                4.5, 20, 15, 10);

        assertNotNull(shipment);

        assertEquals(1,
                service.getAllShipmentsFromDatabase().size());
    }

    @Test
    void testTrackShipmentInDatabase() throws Exception {

        Shipment shipment = createShipment();

        Shipment saved = shipmentService.trackShipmentInDatabase(
                shipment.getTrackingNumber());

        assertNotNull(saved);

        assertEquals(shipment.getTrackingNumber(),
                saved.getTrackingNumber());
    }

    @Test
    void testTrackMissingShipmentInDatabase() throws Exception {

        assertNull(shipmentService.trackShipmentInDatabase(
                "INVALID-TRACKING"));
    }

    @Test
    void testUpdateShipmentInDatabase() throws Exception {

        Shipment shipment = createShipment();

        shipment.setStatus(ShipmentStatus.PICKED_UP);

        assertTrue(shipmentService.updateShipmentInDatabase(
                shipment));

        Shipment saved = shipmentService.trackShipment(
                shipment.getTrackingNumber());

        assertEquals(ShipmentStatus.PICKED_UP,
                saved.getStatus());
    }

    @Test
    void testUpdateNullShipmentInDatabase() throws Exception {

        assertFalse(shipmentService.updateShipmentInDatabase(
                null));
    }

    @Test
    void testInvalidDriverUpdateInDatabase() throws Exception {

        Driver driver =
                driverService.registerDriverInDatabase(
                        1, "Ahmad Ali", "0791234567");

        assertFalse(driverService.updateDriverInDatabase(
                driver, "", "123"));

        Driver saved = driverService.getAllDrivers().get(0);

        assertEquals("Ahmad Ali", saved.getName());
        assertEquals("0791234567", saved.getPhoneNumber());
    }

}
