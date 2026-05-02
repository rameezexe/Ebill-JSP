package com.ebill.dao;

import com.ebill.model.Payment;
import com.ebill.util.DBConnection;
import java.sql.*;

public class PaymentDAO {

    public int insertPayment(Payment payment) throws SQLException {
        String sql = "INSERT INTO PAYMENT (CONSUMER_ID, BILL_IDS, BILL_AMOUNT, PG_CHARGE, TOTAL_PAYABLE, PAYMENT_MODE, CARD_LAST_FOUR, CARD_HOLDER) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        PreparedStatement p = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        p.setLong(1, payment.getConsumerId());
        p.setString(2, payment.getBillIds());
        p.setBigDecimal(3, payment.getBillAmount());
        p.setBigDecimal(4, payment.getPgCharge());
        p.setBigDecimal(5, payment.getTotalPayable());
        p.setString(6, payment.getPaymentMode());
        p.setString(7, payment.getCardLastFour());
        p.setString(8, payment.getCardHolder());
        p.executeUpdate();
        ResultSet keys = p.getGeneratedKeys();
        int id = 0;
        if (keys.next()) id = keys.getInt(1);
        keys.close(); p.close();
        return id;
    }

    public Payment getPaymentById(int transactionId) throws SQLException {
        String sql = "SELECT * FROM PAYMENT WHERE TRANSACTION_ID = ?";
        Connection conn = DBConnection.getConnection();
        PreparedStatement p = conn.prepareStatement(sql);
        p.setInt(1, transactionId);
        ResultSet rs = p.executeQuery();
        Payment payment = null;
        if (rs.next()) {
            payment = new Payment();
            payment.setTransactionId(rs.getInt("TRANSACTION_ID"));
            payment.setConsumerId(rs.getLong("CONSUMER_ID"));
            payment.setBillIds(rs.getString("BILL_IDS"));
            payment.setBillAmount(rs.getBigDecimal("BILL_AMOUNT"));
            payment.setPgCharge(rs.getBigDecimal("PG_CHARGE"));
            payment.setTotalPayable(rs.getBigDecimal("TOTAL_PAYABLE"));
            payment.setPaymentMode(rs.getString("PAYMENT_MODE"));
            payment.setCardLastFour(rs.getString("CARD_LAST_FOUR"));
            payment.setCardHolder(rs.getString("CARD_HOLDER"));
            payment.setPaymentDate(rs.getTimestamp("PAYMENT_DATE"));
        }
        rs.close(); p.close();
        return payment;
    }
}
