
package com.parcel.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ShipmentStatusTest {

    @Test
    void testShipmentStatusValues() {
        assertEquals(7, ShipmentStatus.values().length);
    }

    @Test
    void testDeliveredStatusExists() {
        assertEquals(ShipmentStatus.DELIVERED,
                ShipmentStatus.valueOf("DELIVERED"));
    }

    @Test
    void testCancelledStatusExists() {
        assertEquals(ShipmentStatus.CANCELLED,
                ShipmentStatus.valueOf("CANCELLED"));
    }
}
