package com.ebill.dao;

import com.ebill.exception.CustomerNotFoundException;
import com.ebill.exception.EmailAlreadyExistException;
import com.ebill.model.Customer;
import com.ebill.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Customer operations.
 * Handles CRUD operations on the CUSTOMER table.
 */
public class CustomerDAO {

    /**
     * US001: Inserts a new customer into the CUSTOMER table.
     * Checks for duplicate email before insertion and throws EmailAlreadyExistException if found.
     * @param customer The Customer object to insert
     * @return true if insertion was successful
     * @throws EmailAlreadyExistException if email already exists in the system
     */
    public boolean insertCustomer(Customer customer) throws SQLException, EmailAlreadyExistException {
        // Check if email already exists (US001 - Custom Exception)
        if (isEmailRegistered(customer.getEmail())) {
            throw new EmailAlreadyExistException("Customer with the mentioned Email already registered.");
        }

        String sql = "INSERT INTO CUSTOMER (CONSUMER_ID, BILL_NUMBER, TITLE, CUSTOMER_NAME, EMAIL, MOBILE_NUMBER, USER_ID, PASSWORD) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setLong(1, customer.getConsumerId());
        pstmt.setInt(2, customer.getBillNumber());
        pstmt.setString(3, customer.getTitle());
        pstmt.setString(4, customer.getCustomerName());
        pstmt.setString(5, customer.getEmail());
        pstmt.setString(6, customer.getMobileNumber());
        pstmt.setString(7, customer.getUserId());
        pstmt.setString(8, customer.getPassword());
        int rows = pstmt.executeUpdate();
        pstmt.close();

        if (rows > 0) {
            System.out.println("Customer Registration is successful");
            return true;
        }
        return false;
    }

    /**
     * Checks whether an email is already registered in the CUSTOMER table.
     * @param email The email to check
     * @return true if the email exists
     */
    private boolean isEmailRegistered(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM CUSTOMER WHERE LOWER(EMAIL) = LOWER(?)";
        Connection conn = DBConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, email);
        ResultSet rs = pstmt.executeQuery();
        rs.next();
        int count = rs.getInt(1);
        rs.close();
        pstmt.close();
        return count > 0;
    }

    /**
     * US004: Searches for a customer by Consumer ID.
     * @param consumerId The 13-digit Consumer ID
     * @return Customer object if found, null otherwise
     */
    public Customer getCustomerById(long consumerId) throws SQLException {
        String sql = "SELECT * FROM CUSTOMER WHERE CONSUMER_ID = ?";
        Connection conn = DBConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setLong(1, consumerId);
        ResultSet rs = pstmt.executeQuery();

        Customer customer = null;
        if (rs.next()) {
            customer = extractCustomerFromResultSet(rs);
        } else {
            System.out.println("No Such Customer Exist with the Given Customer Id.");
        }

        rs.close();
        pstmt.close();
        return customer;
    }

    /**
     * US005: Returns list of customers whose email matches the given domain.
     * Results are sorted in ascending order by Consumer ID.
     * Throws CustomerNotFoundException if no customers found.
     * @param emailDomain The email domain (e.g., "gmail", "yahoo", "hotmail")
     * @return List of matching customers, ordered by Consumer ID
     * @throws CustomerNotFoundException if no customers found for the given domain
     */
    public List<Customer> getCustomersByEmailDomain(String emailDomain) throws SQLException, CustomerNotFoundException {
        String sql = "SELECT * FROM CUSTOMER WHERE LOWER(EMAIL) LIKE ? ORDER BY CONSUMER_ID ASC";
        Connection conn = DBConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, "%@" + emailDomain.toLowerCase() + ".%");
        ResultSet rs = pstmt.executeQuery();

        List<Customer> customers = new ArrayList<>();
        while (rs.next()) {
            customers.add(extractCustomerFromResultSet(rs));
        }

        rs.close();
        pstmt.close();

        if (customers.isEmpty()) {
            // US005 - Custom Exception: throw CustomerNotFoundException
            throw new CustomerNotFoundException(emailDomain);
        } else {
            // Print in required format: CustomerID CustomerName CustomerEmail
            System.out.println("CustomerID\tCustomerName\tCustomerEmail");
            for (Customer c : customers) {
                System.out.println(c.getConsumerId() + "\t" + c.getCustomerName() + "\t" + c.getEmail());
            }
        }

        return customers;
    }

    /**
     * Returns all customers from the CUSTOMER table.
     */
    public List<Customer> getAllCustomers() throws SQLException {
        String sql = "SELECT * FROM CUSTOMER ORDER BY CONSUMER_ID ASC";
        Connection conn = DBConnection.getConnection();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        List<Customer> customers = new ArrayList<>();
        while (rs.next()) {
            customers.add(extractCustomerFromResultSet(rs));
        }

        rs.close();
        stmt.close();
        return customers;
    }

    /**
     * Authenticates a customer by userId and password.
     * @return Customer if credentials match, null otherwise
     */
    public Customer authenticateCustomer(String userId, String password) throws SQLException {
        String sql = "SELECT * FROM CUSTOMER WHERE USER_ID = ? AND PASSWORD = ?";
        Connection conn = DBConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, userId);
        pstmt.setString(2, password);
        ResultSet rs = pstmt.executeQuery();
        Customer customer = null;
        if (rs.next()) {
            customer = extractCustomerFromResultSet(rs);
        }
        rs.close();
        pstmt.close();
        return customer;
    }

    /**
     * Helper method to extract a Customer object from a ResultSet row.
     */
    private Customer extractCustomerFromResultSet(ResultSet rs) throws SQLException {
        Customer customer = new Customer();
        customer.setConsumerId(rs.getLong("CONSUMER_ID"));
        customer.setBillNumber(rs.getInt("BILL_NUMBER"));
        customer.setTitle(rs.getString("TITLE"));
        customer.setCustomerName(rs.getString("CUSTOMER_NAME"));
        customer.setEmail(rs.getString("EMAIL"));
        customer.setMobileNumber(rs.getString("MOBILE_NUMBER"));
        customer.setUserId(rs.getString("USER_ID"));
        customer.setPassword(rs.getString("PASSWORD"));
        return customer;
    }
}
