package com.ebill.model;

/**
 * Base class representing a Consumer in the E-Bill Management system.
 * US003 - Inheritance: Complaint class extends this Consumer class (Single Inheritance).
 *
 * Contains common consumer-related fields shared between
 * Consumer and Complaint entities.
 */
public class Consumer {
    private long consumerNumber;
    private String customerName;
    private String address;
    private String mobileNumber;

    public Consumer() {}

    public Consumer(long consumerNumber, String customerName, String address, String mobileNumber) {
        this.consumerNumber = consumerNumber;
        this.customerName = customerName;
        this.address = address;
        this.mobileNumber = mobileNumber;
    }

    // Getters and Setters
    public long getConsumerNumber() { return consumerNumber; }
    public void setConsumerNumber(long consumerNumber) { this.consumerNumber = consumerNumber; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    @Override
    public String toString() {
        return "Consumer{" +
                "consumerNumber=" + consumerNumber +
                ", customerName='" + customerName + '\'' +
                ", address='" + address + '\'' +
                ", mobileNumber='" + mobileNumber + '\'' +
                '}';
    }
}
