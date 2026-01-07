package com.oebp.model;

public class Consumer {
    private int consumerId;
    private int userId;
    private String meterNumber;
    private String address;
    private String tariffType;
    private String consumerName; // From Users table

    public Consumer() {
    }

    public Consumer(int consumerId, int userId, String meterNumber, String address, String tariffType) {
        this.consumerId = consumerId;
        this.userId = userId;
        this.meterNumber = meterNumber;
        this.address = address;
        this.tariffType = tariffType;
    }

    // Getters and Setters
    public int getConsumerId() {
        return consumerId;
    }

    public void setConsumerId(int consumerId) {
        this.consumerId = consumerId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getMeterNumber() {
        return meterNumber;
    }

    public void setMeterNumber(String meterNumber) {
        this.meterNumber = meterNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getTariffType() {
        return tariffType;
    }

    public void setTariffType(String tariffType) {
        this.tariffType = tariffType;
    }

    public String getConsumerName() {
        return consumerName;
    }

    public void setConsumerName(String consumerName) {
        this.consumerName = consumerName;
    }
}
