
package com.parcel.service;

import com.parcel.model.Driver;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DriverServiceTest {

    DriverService service = new DriverService();

    @Test
    void testValidName() {
        assertTrue(service.validateDriverName("Ahmad"));
    }

    @Test
    void testNullName() {
        assertFalse(service.validateDriverName(null));
    }

    @Test
    void testShortName() {
        assertFalse(service.validateDriverName("A"));
    }

    @Test
    void testLongName() {
        assertFalse(service.validateDriverName("A".repeat(51)));
    }

    @Test
    void testNameBoundaries() {
        assertTrue(service.validateDriverName("AB"));
        assertTrue(service.validateDriverName("A".repeat(50)));
    }

    @Test
    void testValidPhone() {
        assertTrue(service.validatePhoneNumber("0791234567"));
    }

    @Test
    void testNullPhone() {
        assertFalse(service.validatePhoneNumber(null));
    }

    @Test
    void testInvalidPhone() {
        assertFalse(service.validatePhoneNumber("1234567890"));
        assertFalse(service.validatePhoneNumber("079123456"));
        assertFalse(service.validatePhoneNumber("07912345678"));
    }

    @Test
    void testRegisterDriver() {
        Driver driver = service.registerDriver(
                1, "Ahmad", "0791234567");

        assertEquals(1, driver.getDriverId());
        assertEquals("Ahmad", driver.getName());
        assertEquals("0791234567", driver.getPhoneNumber());
        assertTrue(driver.isAvailable());
    }

    @Test
    void testRegisterInvalidId() {
        assertThrows(IllegalArgumentException.class,
                () -> service.registerDriver(
                        0, "Ahmad", "0791234567"));
    }

    @Test
    void testRegisterInvalidName() {
        assertThrows(IllegalArgumentException.class,
                () -> service.registerDriver(
                        1, "A", "0791234567"));
    }

    @Test
    void testRegisterInvalidPhone() {
        assertThrows(IllegalArgumentException.class,
                () -> service.registerDriver(
                        1, "Ahmad", "123"));
    }

    @Test
    void testUpdateDriver() {
        Driver driver = new Driver(
                1, "Ahmad", "0791234567", true);

        assertTrue(service.updateDriver(
                driver, "Omar", "0781234567"));

        assertEquals("Omar", driver.getName());
        assertEquals("0781234567", driver.getPhoneNumber());
    }

    @Test
    void testUpdateNullDriver() {
        assertFalse(service.updateDriver(
                null, "Omar", "0781234567"));
    }

    @Test
    void testUpdateInvalidName() {
        Driver driver = new Driver(
                1, "Ahmad", "0791234567", true);

        assertFalse(service.updateDriver(
                driver, "A", "0781234567"));
    }

    @Test
    void testUpdateInvalidPhone() {
        Driver driver = new Driver(
                1, "Ahmad", "0791234567", true);

        assertFalse(service.updateDriver(
                driver, "Omar", "123"));
    }
}
