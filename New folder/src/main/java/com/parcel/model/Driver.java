
package com.parcel.model;

public class Driver {

    private int driverId;
    private String name;
    private String phoneNumber;
    private boolean available;

    public Driver(int driverId, String name,
                  String phoneNumber, boolean available) {
        this.driverId = driverId;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.available = available;
    }

    public int getDriverId() {
        return driverId;
    }

    public String getName() {
        return name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
