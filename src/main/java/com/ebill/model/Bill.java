package com.ebill.model;

import java.math.BigDecimal;
import java.sql.Date;

/**
 * Model class representing a Bill in the E-Bill Management system.
 */
public class Bill {
    private int billId;
    private long consumerId;
    private int billNumber;
    private Date billDate;
    private Date dueDate;
    private int unitsConsumed;
    private BigDecimal dueAmount;
    private BigDecimal payableAmount;
    private String status;  // PAID / UNPAID

    public Bill() {}

    public Bill(long consumerId, int billNumber, Date billDate, Date dueDate,
                int unitsConsumed, BigDecimal dueAmount, BigDecimal payableAmount, String status) {
        this.consumerId = consumerId;
        this.billNumber = billNumber;
        this.billDate = billDate;
        this.dueDate = dueDate;
        this.unitsConsumed = unitsConsumed;
        this.dueAmount = dueAmount;
        this.payableAmount = payableAmount;
        this.status = status;
    }

    // Getters and Setters
    public int getBillId() { return billId; }
    public void setBillId(int billId) { this.billId = billId; }

    public long getConsumerId() { return consumerId; }
    public void setConsumerId(long consumerId) { this.consumerId = consumerId; }

    public int getBillNumber() { return billNumber; }
    public void setBillNumber(int billNumber) { this.billNumber = billNumber; }

    public Date getBillDate() { return billDate; }
    public void setBillDate(Date billDate) { this.billDate = billDate; }

    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }

    public int getUnitsConsumed() { return unitsConsumed; }
    public void setUnitsConsumed(int unitsConsumed) { this.unitsConsumed = unitsConsumed; }

    public BigDecimal getDueAmount() { return dueAmount; }
    public void setDueAmount(BigDecimal dueAmount) { this.dueAmount = dueAmount; }

    public BigDecimal getPayableAmount() { return payableAmount; }
    public void setPayableAmount(BigDecimal payableAmount) { this.payableAmount = payableAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "Bill{" +
                "billId=" + billId +
                ", consumerId=" + consumerId +
                ", billNumber=" + billNumber +
                ", billDate=" + billDate +
                ", dueDate=" + dueDate +
                ", unitsConsumed=" + unitsConsumed +
                ", dueAmount=" + dueAmount +
                ", payableAmount=" + payableAmount +
                ", status='" + status + '\'' +
                '}';
    }
}
