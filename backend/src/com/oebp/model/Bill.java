package com.oebp.model;

import java.sql.Date;

public class Bill {
    private int billId;
    private int consumerId;
    private String month;
    private double unitsConsumed;
    private double billAmount;
    private Date dueDate;
    private String status;

    public Bill() {}

    public Bill(int billId, int consumerId, String month, double unitsConsumed, double billAmount, Date dueDate, String status) {
        this.billId = billId;
        this.consumerId = consumerId;
        this.month = month;
        this.unitsConsumed = unitsConsumed;
        this.billAmount = billAmount;
        this.dueDate = dueDate;
        this.status = status;
    }

    // Getters and Setters
    public int getBillId() { return billId; }
    public void setBillId(int billId) { this.billId = billId; }
    public int getConsumerId() { return consumerId; }
    public void setConsumerId(int consumerId) { this.consumerId = consumerId; }
    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }
    public double getUnitsConsumed() { return unitsConsumed; }
    public void setUnitsConsumed(double unitsConsumed) { this.unitsConsumed = unitsConsumed; }
    public double getBillAmount() { return billAmount; }
    public void setBillAmount(double billAmount) { this.billAmount = billAmount; }
    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
