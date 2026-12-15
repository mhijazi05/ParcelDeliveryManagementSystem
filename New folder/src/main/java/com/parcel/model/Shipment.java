
package com.parcel.model;
import java.time.LocalDate;

public class Shipment {

    private int shipmentId;
    private String trackingNumber;
    private String senderName;
    private String receiverName;
    private String senderAddress;
    private String receiverAddress;
    private double weight;
    private double length;
    private double width;
    private double height;
    private ShipmentStatus status;
    private double deliveryFee;
    private Driver driver;
    private LocalDate pickupDate;
    private int deliveryAttempts;
    private boolean paid;
    public Shipment(int shipmentId, String trackingNumber,
                    String senderName, String receiverName,
                    String senderAddress, String receiverAddress,
                    double weight, double length,
                    double width, double height,
                    ShipmentStatus status, double deliveryFee) {

        this.shipmentId = shipmentId;
        this.trackingNumber = trackingNumber;
        this.senderName = senderName;
        this.receiverName = receiverName;
        this.senderAddress = senderAddress;
        this.receiverAddress = receiverAddress;
        this.weight = weight;
        this.length = length;
        this.width = width;
        this.height = height;
        this.status = status;
        this.deliveryFee = deliveryFee;
    }

    public int getShipmentId() {
        return shipmentId;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public String getSenderAddress() {
        return senderAddress;
    }

    public String getReceiverAddress() {
        return receiverAddress;
    }

    public double getWeight() {
        return weight;
    }

    public double getLength() {
        return length;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryFee(double deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public Driver getDriver() {
        return driver;
    }

    public void setDriver(Driver driver) {
        this.driver = driver;
    }

    public LocalDate getPickupDate() {
        return pickupDate;
    }

    public void setPickupDate(LocalDate pickupDate) {
        this.pickupDate = pickupDate;
    }

    public int getDeliveryAttempts() {
        return deliveryAttempts;
    }

    public void incrementDeliveryAttempts() {
        deliveryAttempts++;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

}
