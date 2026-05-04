package com.ebill.dao;

import com.ebill.model.Complaint;
import com.ebill.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ComplaintDAO {

    public int insertComplaint(Complaint complaint) throws SQLException {
        String sql = "INSERT INTO COMPLAINT (COMPLAINT_TYPE, CATEGORY, LANDMARK, CUSTOMER_NAME, PROBLEM, CONSUMER_NUMBER, ADDRESS, MOBILE_NUMBER) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        PreparedStatement p = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        p.setString(1, complaint.getComplaintType());
        p.setString(2, complaint.getCategory());
        p.setString(3, complaint.getLandmark());
        p.setString(4, complaint.getCustomerName());
        p.setString(5, complaint.getProblem());
        p.setLong(6, complaint.getConsumerNumber());
        p.setString(7, complaint.getAddress());
        p.setString(8, complaint.getMobileNumber());
        p.executeUpdate();
        ResultSet keys = p.getGeneratedKeys();
        int id = 0;
        if (keys.next()) id = keys.getInt(1);
        keys.close(); p.close();
        System.out.println("Successfully registered Complaint");
        return id;
    }

    public Complaint getComplaintById(int complaintId) throws SQLException {
        String sql = "SELECT * FROM COMPLAINT WHERE COMPLAINT_ID = ?";
        Connection conn = DBConnection.getConnection();
        PreparedStatement p = conn.prepareStatement(sql);
        p.setInt(1, complaintId);
        ResultSet rs = p.executeQuery();
        Complaint c = null;
        if (rs.next()) c = extract(rs);
        rs.close(); p.close();
        return c;
    }

    public List<Complaint> getComplaintsByConsumerId(long consumerId) throws SQLException {
        String sql = "SELECT * FROM COMPLAINT WHERE CONSUMER_NUMBER = ? ORDER BY COMPLAINT_ID DESC";
        Connection conn = DBConnection.getConnection();
        PreparedStatement p = conn.prepareStatement(sql);
        p.setLong(1, consumerId);
        ResultSet rs = p.executeQuery();
        List<Complaint> list = new ArrayList<>();
        while (rs.next()) list.add(extract(rs));
        rs.close(); p.close();
        return list;
    }

    public List<Complaint> getAllComplaints() throws SQLException {
        String sql = "SELECT * FROM COMPLAINT ORDER BY COMPLAINT_ID DESC";
        Connection conn = DBConnection.getConnection();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        List<Complaint> list = new ArrayList<>();
        while (rs.next()) list.add(extract(rs));
        rs.close(); stmt.close();
        return list;
    }

    public List<Complaint> getOpenComplaints() throws SQLException {
        String sql = "SELECT * FROM COMPLAINT WHERE STATUS = 'OPEN' ORDER BY COMPLAINT_ID DESC";
        Connection conn = DBConnection.getConnection();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        List<Complaint> list = new ArrayList<>();
        while (rs.next()) list.add(extract(rs));
        rs.close(); stmt.close();
        return list;
    }

    public List<Complaint> searchComplaints(String keyword) throws SQLException {
        String sql = "SELECT * FROM COMPLAINT WHERE LOWER(CUSTOMER_NAME) LIKE ? " +
                     "OR TRIM(CHAR(COMPLAINT_ID)) = ? " +
                     "OR TRIM(CHAR(CONSUMER_NUMBER)) = ? " +
                     "ORDER BY COMPLAINT_ID DESC";
        Connection conn = DBConnection.getConnection();
        PreparedStatement p = conn.prepareStatement(sql);
        p.setString(1, "%" + keyword.toLowerCase() + "%");
        p.setString(2, keyword.trim());
        p.setString(3, keyword.trim());
        ResultSet rs = p.executeQuery();
        List<Complaint> list = new ArrayList<>();
        while (rs.next()) list.add(extract(rs));
        rs.close(); p.close();
        return list;
    }

    public void updateComplaintStatus(int complaintId, String status, String team) throws SQLException {
        String sql = "UPDATE COMPLAINT SET STATUS = ?, ASSIGNED_TEAM = ? WHERE COMPLAINT_ID = ?";
        Connection conn = DBConnection.getConnection();
        PreparedStatement p = conn.prepareStatement(sql);
        p.setString(1, status);
        p.setString(2, team);
        p.setInt(3, complaintId);
        p.executeUpdate();
        p.close();
    }

    public int getComplaintCountByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM COMPLAINT WHERE STATUS = ?";
        Connection conn = DBConnection.getConnection();
        PreparedStatement p = conn.prepareStatement(sql);
        p.setString(1, status);
        ResultSet rs = p.executeQuery();
        rs.next();
        int count = rs.getInt(1);
        rs.close(); p.close();
        return count;
    }

    private Complaint extract(ResultSet rs) throws SQLException {
        Complaint c = new Complaint();
        c.setComplaintId(rs.getInt("COMPLAINT_ID"));
        c.setComplaintType(rs.getString("COMPLAINT_TYPE"));
        c.setCategory(rs.getString("CATEGORY"));
        c.setLandmark(rs.getString("LANDMARK"));
        c.setCustomerName(rs.getString("CUSTOMER_NAME"));
        c.setProblem(rs.getString("PROBLEM"));
        c.setConsumerNumber(rs.getLong("CONSUMER_NUMBER"));
        c.setAddress(rs.getString("ADDRESS"));
        c.setMobileNumber(rs.getString("MOBILE_NUMBER"));
        c.setStatus(rs.getString("STATUS"));
        c.setAssignedTeam(rs.getString("ASSIGNED_TEAM"));
        c.setCreatedDate(rs.getTimestamp("CREATED_DATE"));
        return c;
    }
}
