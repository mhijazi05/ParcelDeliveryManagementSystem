
package com.parcel.util;

import java.util.UUID;

public class TrackingNumberGenerator {

    public String generateTrackingNumber() {

        return "TRK-" + UUID.randomUUID()
                .toString()
                .toUpperCase();
    }
}
