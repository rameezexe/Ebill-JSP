package com.ebill.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Model class representing a Payment/Transaction in the E-Bill Management system.
 */
public class Payment {
    private int transactionId;
    private long consumerId;
    private String billIds;          // comma-separated bill IDs
    private BigDecimal billAmount;
    private BigDecimal pgCharge;
    private BigDecimal totalPayable;
    private String paymentMode;      // DEBIT / CREDIT
    private String cardLastFour;
    private String cardHolder;
    private Timestamp paymentDate;

    public Payment() {}

    public int getTransactionId() { return transactionId; }
    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }
    public long getConsumerId() { return consumerId; }
    public void setConsumerId(long consumerId) { this.consumerId = consumerId; }
    public String getBillIds() { return billIds; }
    public void setBillIds(String billIds) { this.billIds = billIds; }
    public BigDecimal getBillAmount() { return billAmount; }
    public void setBillAmount(BigDecimal billAmount) { this.billAmount = billAmount; }
    public BigDecimal getPgCharge() { return pgCharge; }
    public void setPgCharge(BigDecimal pgCharge) { this.pgCharge = pgCharge; }
    public BigDecimal getTotalPayable() { return totalPayable; }
    public void setTotalPayable(BigDecimal totalPayable) { this.totalPayable = totalPayable; }
    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }
    public String getCardLastFour() { return cardLastFour; }
    public void setCardLastFour(String cardLastFour) { this.cardLastFour = cardLastFour; }
    public String getCardHolder() { return cardHolder; }
    public void setCardHolder(String cardHolder) { this.cardHolder = cardHolder; }
    public Timestamp getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Timestamp paymentDate) { this.paymentDate = paymentDate; }
}
