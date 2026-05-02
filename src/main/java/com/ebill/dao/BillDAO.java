package com.ebill.dao;

import com.ebill.model.Bill;
import com.ebill.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Bill operations.
 * Handles CRUD operations on the BILL table.
 *
 * US002 - Polymorphism: Overloaded searchBills() methods demonstrate
 * compile-time polymorphism (Method Overloading).
 * - searchBills(String email) — search by customer email
 * - searchBills(int billNumber) — search by bill number
 */
public class BillDAO {

    /**
     * US002: Inserts a new bill into the BILL table.
     * @param bill The Bill object to insert
     * @return true if insertion was successful
     */
    public boolean insertBill(Bill bill) throws SQLException {
        String sql = "INSERT INTO BILL (CONSUMER_ID, BILL_NUMBER, BILL_DATE, DUE_DATE, UNITS_CONSUMED, DUE_AMOUNT, PAYABLE_AMOUNT, STATUS) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setLong(1, bill.getConsumerId());
        pstmt.setInt(2, bill.getBillNumber());
        pstmt.setDate(3, bill.getBillDate());
        pstmt.setDate(4, bill.getDueDate());
        pstmt.setInt(5, bill.getUnitsConsumed());
        pstmt.setBigDecimal(6, bill.getDueAmount());
        pstmt.setBigDecimal(7, bill.getPayableAmount());
        pstmt.setString(8, bill.getStatus());
        int rows = pstmt.executeUpdate();
        pstmt.close();
        return rows > 0;
    }

    /**
     * US002 - Polymorphism (Method Overloading):
     * Search bills by customer Email.
     * Joins BILL and CUSTOMER tables to find bills by email.
     * @param email The customer email to search bills for
     * @return List of Bill objects matching the email
     */
    public List<Bill> searchBills(String email) throws SQLException {
        String sql = "SELECT B.* FROM BILL B " +
                     "INNER JOIN CUSTOMER C ON B.CONSUMER_ID = C.CONSUMER_ID " +
                     "WHERE LOWER(C.EMAIL) = LOWER(?) " +
                     "ORDER BY B.BILL_DATE DESC";
        Connection conn = DBConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, email);
        ResultSet rs = pstmt.executeQuery();

        List<Bill> bills = new ArrayList<>();
        while (rs.next()) {
            bills.add(extractBillFromResultSet(rs));
        }

        rs.close();
        pstmt.close();

        System.out.println("searchBills(String email) called — Polymorphism: Search by Email [" + email + "], Found: " + bills.size() + " bill(s)");
        return bills;
    }

    /**
     * US002 - Polymorphism (Method Overloading):
     * Search bills by Bill Number.
     * @param billNumber The bill number to search for
     * @return List of Bill objects matching the bill number
     */
    public List<Bill> searchBills(int billNumber) throws SQLException {
        String sql = "SELECT * FROM BILL WHERE BILL_NUMBER = ? ORDER BY BILL_DATE DESC";
        Connection conn = DBConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, billNumber);
        ResultSet rs = pstmt.executeQuery();

        List<Bill> bills = new ArrayList<>();
        while (rs.next()) {
            bills.add(extractBillFromResultSet(rs));
        }

        rs.close();
        pstmt.close();

        System.out.println("searchBills(int billNumber) called — Polymorphism: Search by BillNo [" + billNumber + "], Found: " + bills.size() + " bill(s)");
        return bills;
    }

    /**
     * Retrieves all bills for a given Consumer ID.
     * @param consumerId The Consumer ID to search bills for
     * @return List of Bill objects
     */
    public List<Bill> getBillsByConsumerId(long consumerId) throws SQLException {
        String sql = "SELECT * FROM BILL WHERE CONSUMER_ID = ? ORDER BY BILL_DATE DESC";
        Connection conn = DBConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setLong(1, consumerId);
        ResultSet rs = pstmt.executeQuery();

        List<Bill> bills = new ArrayList<>();
        while (rs.next()) {
            bills.add(extractBillFromResultSet(rs));
        }

        rs.close();
        pstmt.close();
        return bills;
    }

    /**
     * Retrieves all bills from the BILL table.
     */
    public List<Bill> getAllBills() throws SQLException {
        String sql = "SELECT * FROM BILL ORDER BY BILL_DATE DESC";
        Connection conn = DBConnection.getConnection();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        List<Bill> bills = new ArrayList<>();
        while (rs.next()) {
            bills.add(extractBillFromResultSet(rs));
        }

        rs.close();
        stmt.close();
        return bills;
    }

    /**
     * Helper method to extract a Bill object from a ResultSet row.
     */
    private Bill extractBillFromResultSet(ResultSet rs) throws SQLException {
        Bill bill = new Bill();
        bill.setBillId(rs.getInt("BILL_ID"));
        bill.setConsumerId(rs.getLong("CONSUMER_ID"));
        bill.setBillNumber(rs.getInt("BILL_NUMBER"));
        bill.setBillDate(rs.getDate("BILL_DATE"));
        bill.setDueDate(rs.getDate("DUE_DATE"));
        bill.setUnitsConsumed(rs.getInt("UNITS_CONSUMED"));
        bill.setDueAmount(rs.getBigDecimal("DUE_AMOUNT"));
        bill.setPayableAmount(rs.getBigDecimal("PAYABLE_AMOUNT"));
        bill.setStatus(rs.getString("STATUS"));
        return bill;
    }

    /**
     * Marks selected bills as PAID.
     */
    public void markBillsAsPaid(java.util.List<Integer> billIds) throws SQLException {
        String sql = "UPDATE BILL SET STATUS = 'PAID' WHERE BILL_ID = ?";
        Connection conn = DBConnection.getConnection();
        PreparedStatement p = conn.prepareStatement(sql);
        for (int id : billIds) {
            p.setInt(1, id);
            p.executeUpdate();
        }
        p.close();
    }

    /**
     * Gets bill history for last N months for a consumer.
     */
    public java.util.List<Bill> getBillHistory(long consumerId, int months) throws SQLException {
        String sql = "SELECT * FROM BILL WHERE CONSUMER_ID = ? AND BILL_DATE >= ? ORDER BY BILL_DATE DESC";
        Connection conn = DBConnection.getConnection();
        PreparedStatement p = conn.prepareStatement(sql);
        p.setLong(1, consumerId);
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.add(java.util.Calendar.MONTH, -months);
        p.setDate(2, new java.sql.Date(cal.getTimeInMillis()));
        ResultSet rs = p.executeQuery();
        java.util.List<Bill> bills = new java.util.ArrayList<>();
        while (rs.next()) bills.add(extractBillFromResultSet(rs));
        rs.close(); p.close();
        return bills;
    }

    /**
     * Gets unpaid bills for a consumer.
     */
    public java.util.List<Bill> getUnpaidBills(long consumerId) throws SQLException {
        String sql = "SELECT * FROM BILL WHERE CONSUMER_ID = ? AND STATUS = 'UNPAID' ORDER BY BILL_DATE DESC";
        Connection conn = DBConnection.getConnection();
        PreparedStatement p = conn.prepareStatement(sql);
        p.setLong(1, consumerId);
        ResultSet rs = p.executeQuery();
        java.util.List<Bill> bills = new java.util.ArrayList<>();
        while (rs.next()) bills.add(extractBillFromResultSet(rs));
        rs.close(); p.close();
        return bills;
    }

    /**
     * Gets bills by their IDs.
     */
    public java.util.List<Bill> getBillsByIds(java.util.List<Integer> billIds) throws SQLException {
        if (billIds.isEmpty()) return new java.util.ArrayList<>();
        StringBuilder sb = new StringBuilder("SELECT * FROM BILL WHERE BILL_ID IN (");
        for (int i = 0; i < billIds.size(); i++) { if (i > 0) sb.append(","); sb.append("?"); }
        sb.append(")");
        Connection conn = DBConnection.getConnection();
        PreparedStatement p = conn.prepareStatement(sb.toString());
        for (int i = 0; i < billIds.size(); i++) p.setInt(i + 1, billIds.get(i));
        ResultSet rs = p.executeQuery();
        java.util.List<Bill> bills = new java.util.ArrayList<>();
        while (rs.next()) bills.add(extractBillFromResultSet(rs));
        rs.close(); p.close();
        return bills;
    }

    // --- POLYMORPHISM US002: Overloaded methods for searching bills ---
    
    /**
     * Search bill details using Bill No (Polymorphism US002)
     */
    public Bill searchBill(int billNo) throws SQLException {
        String sql = "SELECT * FROM BILL WHERE BILL_NUMBER = ?";
        Connection conn = DBConnection.getConnection();
        PreparedStatement p = conn.prepareStatement(sql);
        p.setInt(1, billNo);
        ResultSet rs = p.executeQuery();
        Bill bill = null;
        if (rs.next()) bill = extractBillFromResultSet(rs);
        rs.close(); p.close();
        return bill;
    }

    /**
     * Search bill details using Customer Email (Polymorphism US002)
     */
    public java.util.List<Bill> searchBill(String email) throws SQLException {
        String sql = "SELECT B.* FROM BILL B JOIN CUSTOMER C ON B.CONSUMER_ID = C.CONSUMER_ID WHERE C.EMAIL = ?";
        Connection conn = DBConnection.getConnection();
        PreparedStatement p = conn.prepareStatement(sql);
        p.setString(1, email);
        ResultSet rs = p.executeQuery();
        java.util.List<Bill> bills = new java.util.ArrayList<>();
        while (rs.next()) bills.add(extractBillFromResultSet(rs));
        rs.close(); p.close();
        return bills;
    }
}
