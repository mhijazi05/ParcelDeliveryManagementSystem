
package com.parcel.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TrackingNumberGeneratorTest {

    TrackingNumberGenerator generator =
            new TrackingNumberGenerator();

    @Test
    void testTrackingNumberNotNull() {
        assertNotNull(generator.generateTrackingNumber());
    }

    @Test
    void testTrackingNumberPrefix() {
        String number = generator.generateTrackingNumber();
        assertTrue(number.startsWith("TRK-"));
    }

    @Test
    void testTrackingNumberLength() {
        String number = generator.generateTrackingNumber();
        assertEquals(40, number.length());
    }

    @Test
    void testTrackingNumberFormat() {
        String number = generator.generateTrackingNumber();

        assertTrue(number.matches(
                "TRK-[0-9A-F]{8}-[0-9A-F]{4}-[0-9A-F]{4}-[0-9A-F]{4}-[0-9A-F]{12}"));
    }

    @Test
    void testUniqueTrackingNumbers() {
        String first = generator.generateTrackingNumber();
        String second = generator.generateTrackingNumber();

        assertNotEquals(first, second);
    }
}


