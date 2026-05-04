package com.ebill.util;

import java.sql.*;

/**
 * Initializes database tables and inserts sample data.
 * Called on application startup to ensure schema exists.
 */
public class DatabaseSetup {

    public static void initialize() {
        try {
            Connection conn = DBConnection.getConnection();
            createCustomerTable(conn);
            createBillTable(conn);
            createComplaintTable(conn);
            createPaymentTable(conn);
            createServiceRepTable(conn);
            migrateComplaintTable(conn);
            insertSampleCustomers(conn);
            insertSampleBills(conn);
            insertAdditionalUnpaidBills(conn);
            insertSampleReps(conn);
            System.out.println("Database setup completed successfully.");
        } catch (SQLException e) {
            System.err.println("Error during database setup: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void createCustomerTable(Connection conn) throws SQLException {
        if (!tableExists(conn, "CUSTOMER")) {
            String sql = "CREATE TABLE CUSTOMER (" +
                    "CONSUMER_ID BIGINT PRIMARY KEY, " +
                    "BILL_NUMBER INT NOT NULL, " +
                    "TITLE VARCHAR(10) NOT NULL, " +
                    "CUSTOMER_NAME VARCHAR(50) NOT NULL, " +
                    "EMAIL VARCHAR(100) NOT NULL, " +
                    "COUNTRY_CODE VARCHAR(5) DEFAULT '+91', " +
                    "MOBILE_NUMBER VARCHAR(15) NOT NULL, " +
                    "USER_ID VARCHAR(20) UNIQUE NOT NULL, " +
                    "PASSWORD VARCHAR(30) NOT NULL" +
                    ")";
            Statement stmt = conn.createStatement();
            stmt.executeUpdate(sql);
            stmt.close();
            System.out.println("CUSTOMER table created.");
        }
    }

    private static void createBillTable(Connection conn) throws SQLException {
        if (!tableExists(conn, "BILL")) {
            String sql = "CREATE TABLE BILL (" +
                    "BILL_ID INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, " +
                    "CONSUMER_ID BIGINT NOT NULL, " +
                    "BILL_NUMBER INT NOT NULL, " +
                    "BILL_DATE DATE NOT NULL, " +
                    "DUE_DATE DATE NOT NULL, " +
                    "UNITS_CONSUMED INT NOT NULL, " +
                    "DUE_AMOUNT DECIMAL(10,2) NOT NULL, " +
                    "PAYABLE_AMOUNT DECIMAL(10,2) NOT NULL, " +
                    "STATUS VARCHAR(20) DEFAULT 'UNPAID', " +
                    "FOREIGN KEY (CONSUMER_ID) REFERENCES CUSTOMER(CONSUMER_ID)" +
                    ")";
            Statement stmt = conn.createStatement();
            stmt.executeUpdate(sql);
            stmt.close();
            System.out.println("BILL table created.");
        }
    }

    private static void createComplaintTable(Connection conn) throws SQLException {
        if (!tableExists(conn, "COMPLAINT")) {
            String sql = "CREATE TABLE COMPLAINT (" +
                    "COMPLAINT_ID INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, " +
                    "COMPLAINT_TYPE VARCHAR(50) NOT NULL, " +
                    "CATEGORY VARCHAR(50) NOT NULL, " +
                    "LANDMARK VARCHAR(100), " +
                    "CUSTOMER_NAME VARCHAR(50) NOT NULL, " +
                    "PROBLEM VARCHAR(500) NOT NULL, " +
                    "CONSUMER_NUMBER BIGINT NOT NULL, " +
                    "ADDRESS VARCHAR(200) NOT NULL, " +
                    "MOBILE_NUMBER VARCHAR(15) NOT NULL, " +
                    "STATUS VARCHAR(20) DEFAULT 'OPEN', " +
                    "ASSIGNED_TEAM VARCHAR(50) DEFAULT 'Unassigned', " +
                    "CREATED_DATE TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            Statement stmt = conn.createStatement();
            stmt.executeUpdate(sql);
            stmt.close();
            System.out.println("COMPLAINT table created.");
        }
    }

    private static void createPaymentTable(Connection conn) throws SQLException {
        if (!tableExists(conn, "PAYMENT")) {
            String sql = "CREATE TABLE PAYMENT (" +
                    "TRANSACTION_ID INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, " +
                    "CONSUMER_ID BIGINT NOT NULL, " +
                    "BILL_IDS VARCHAR(200) NOT NULL, " +
                    "BILL_AMOUNT DECIMAL(10,2) NOT NULL, " +
                    "PG_CHARGE DECIMAL(10,2) NOT NULL, " +
                    "TOTAL_PAYABLE DECIMAL(10,2) NOT NULL, " +
                    "PAYMENT_MODE VARCHAR(20) NOT NULL, " +
                    "CARD_LAST_FOUR VARCHAR(4), " +
                    "CARD_HOLDER VARCHAR(50), " +
                    "PAYMENT_DATE TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY (CONSUMER_ID) REFERENCES CUSTOMER(CONSUMER_ID)" +
                    ")";
            Statement stmt = conn.createStatement();
            stmt.executeUpdate(sql);
            stmt.close();
            System.out.println("PAYMENT table created.");
        }
    }

    private static void createServiceRepTable(Connection conn) throws SQLException {
        if (!tableExists(conn, "SERVICE_REP")) {
            String sql = "CREATE TABLE SERVICE_REP (" +
                    "REP_ID INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, " +
                    "REP_NAME VARCHAR(50) NOT NULL, " +
                    "USER_ID VARCHAR(20) UNIQUE NOT NULL, " +
                    "PASSWORD VARCHAR(30) NOT NULL" +
                    ")";
            Statement stmt = conn.createStatement();
            stmt.executeUpdate(sql);
            stmt.close();
            System.out.println("SERVICE_REP table created.");
        }
    }

    private static void insertSampleCustomers(Connection conn) throws SQLException {
        Statement check = conn.createStatement();
        ResultSet rs = check.executeQuery("SELECT COUNT(*) FROM CUSTOMER");
        rs.next();
        if (rs.getInt(1) > 0) { rs.close(); check.close(); return; }
        rs.close(); check.close();

        String sql = "INSERT INTO CUSTOMER (CONSUMER_ID, BILL_NUMBER, TITLE, CUSTOMER_NAME, EMAIL, COUNTRY_CODE, MOBILE_NUMBER, USER_ID, PASSWORD) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement p = conn.prepareStatement(sql);
        insertCust(p, 1234567890001L, 90001, "Mr", "Rameez Ahmed", "rameez.ahmed@gmail.com", "+91", "9876543210", "rameez01", "Pass@123");
        insertCust(p, 1234567890002L, 90002, "Mrs", "Priya Sharma", "priya.sharma@yahoo.com", "+91", "9876543211", "priya02", "Priya@456");
        insertCust(p, 1234567890003L, 90003, "Mr", "Arjun Patel", "arjun.patel@gmail.com", "+91", "9876543212", "arjun03", "Arjun@789");
        insertCust(p, 1234567890004L, 90004, "Ms", "Sneha Reddy", "sneha.reddy@hotmail.com", "+91", "9876543213", "sneha04", "Sneha@321");
        insertCust(p, 1234567890005L, 90005, "Dr", "Vikram Singh", "vikram.singh@gmail.com", "+91", "9876543214", "vikram05", "Vikram@654");
        p.close();
        System.out.println("5 sample customers inserted. Customer Registration is successful");
    }

    private static void insertCust(PreparedStatement p, long id, int bill, String title, String name, String email, String cc, String mob, String uid, String pwd) throws SQLException {
        p.setLong(1, id); p.setInt(2, bill); p.setString(3, title); p.setString(4, name);
        p.setString(5, email); p.setString(6, cc); p.setString(7, mob); p.setString(8, uid); p.setString(9, pwd);
        p.executeUpdate();
    }

    private static void insertSampleBills(Connection conn) throws SQLException {
        Statement check = conn.createStatement();
        ResultSet rs = check.executeQuery("SELECT COUNT(*) FROM BILL");
        rs.next();
        if (rs.getInt(1) > 0) { rs.close(); check.close(); return; }
        rs.close(); check.close();

        String sql = "INSERT INTO BILL (CONSUMER_ID, BILL_NUMBER, BILL_DATE, DUE_DATE, UNITS_CONSUMED, DUE_AMOUNT, PAYABLE_AMOUNT, STATUS) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement p = conn.prepareStatement(sql);
        insertBill(p, 1234567890001L, 90001, "2025-01-15", "2025-02-15", 250, 1250.00, 1312.50, "PAID");
        insertBill(p, 1234567890001L, 90001, "2025-02-15", "2025-03-15", 310, 1550.00, 1627.50, "PAID");
        insertBill(p, 1234567890001L, 90001, "2025-03-15", "2025-04-15", 280, 1400.00, 1470.00, "UNPAID");
        insertBill(p, 1234567890002L, 90002, "2025-01-20", "2025-02-20", 180, 900.00, 945.00, "PAID");
        insertBill(p, 1234567890002L, 90002, "2025-02-20", "2025-03-20", 200, 1000.00, 1050.00, "UNPAID");
        insertBill(p, 1234567890002L, 90002, "2025-03-20", "2025-04-20", 220, 1100.00, 1155.00, "UNPAID");
        insertBill(p, 1234567890003L, 90003, "2025-01-10", "2025-02-10", 350, 1750.00, 1837.50, "PAID");
        insertBill(p, 1234567890003L, 90003, "2025-02-10", "2025-03-10", 400, 2000.00, 2100.00, "UNPAID");
        insertBill(p, 1234567890004L, 90004, "2025-01-05", "2025-02-05", 150, 750.00, 787.50, "PAID");
        insertBill(p, 1234567890004L, 90004, "2025-02-05", "2025-03-05", 170, 850.00, 892.50, "UNPAID");
        p.close();
        System.out.println("Sample bills inserted.");
    }

    private static void insertBill(PreparedStatement p, long cid, int bn, String bd, String dd, int u, double da, double pa, String s) throws SQLException {
        p.setLong(1, cid); p.setInt(2, bn); p.setDate(3, Date.valueOf(bd)); p.setDate(4, Date.valueOf(dd));
        p.setInt(5, u); p.setDouble(6, da); p.setDouble(7, pa); p.setString(8, s);
        p.executeUpdate();
    }

    /**
     * Inserts additional unpaid bills for all customers.
     * Safe to run on existing databases — checks if extra bills already exist.
     */
    private static void insertAdditionalUnpaidBills(Connection conn) throws SQLException {
        Statement check = conn.createStatement();
        ResultSet rs = check.executeQuery("SELECT COUNT(*) FROM BILL WHERE STATUS = 'UNPAID'");
        rs.next();
        int unpaidCount = rs.getInt(1);
        rs.close(); check.close();
        // Only add if we have fewer than 8 unpaid bills (i.e. extras haven't been added yet)
        if (unpaidCount >= 8) return;

        String sql = "INSERT INTO BILL (CONSUMER_ID, BILL_NUMBER, BILL_DATE, DUE_DATE, UNITS_CONSUMED, DUE_AMOUNT, PAYABLE_AMOUNT, STATUS) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement p = conn.prepareStatement(sql);
        // Additional unpaid bills for Customer 1 (Rameez)
        insertBill(p, 1234567890001L, 90001, "2025-04-15", "2025-05-15", 320, 1600.00, 1680.00, "UNPAID");
        insertBill(p, 1234567890001L, 90001, "2025-05-15", "2025-06-15", 290, 1450.00, 1522.50, "UNPAID");
        // Additional unpaid bills for Customer 2 (Priya)
        insertBill(p, 1234567890002L, 90002, "2025-04-20", "2025-05-20", 240, 1200.00, 1260.00, "UNPAID");
        // Additional unpaid bills for Customer 3 (Arjun)
        insertBill(p, 1234567890003L, 90003, "2025-03-10", "2025-04-10", 370, 1850.00, 1942.50, "UNPAID");
        insertBill(p, 1234567890003L, 90003, "2025-04-10", "2025-05-10", 420, 2100.00, 2205.00, "UNPAID");
        // Additional unpaid bills for Customer 4 (Sneha)
        insertBill(p, 1234567890004L, 90004, "2025-03-05", "2025-04-05", 190, 950.00, 997.50, "UNPAID");
        insertBill(p, 1234567890004L, 90004, "2025-04-05", "2025-05-05", 210, 1050.00, 1102.50, "UNPAID");
        // Additional unpaid bills for Customer 5 (Vikram)
        insertBill(p, 1234567890005L, 90005, "2025-01-25", "2025-02-25", 300, 1500.00, 1575.00, "UNPAID");
        insertBill(p, 1234567890005L, 90005, "2025-02-25", "2025-03-25", 280, 1400.00, 1470.00, "UNPAID");
        insertBill(p, 1234567890005L, 90005, "2025-03-25", "2025-04-25", 330, 1650.00, 1732.50, "UNPAID");
        p.close();
        System.out.println("10 additional unpaid bills inserted.");
    }

    private static void insertSampleReps(Connection conn) throws SQLException {
        Statement check = conn.createStatement();
        ResultSet rs = check.executeQuery("SELECT COUNT(*) FROM SERVICE_REP");
        rs.next();
        if (rs.getInt(1) > 0) { rs.close(); check.close(); return; }
        rs.close(); check.close();

        String sql = "INSERT INTO SERVICE_REP (REP_NAME, USER_ID, PASSWORD) VALUES (?, ?, ?)";
        PreparedStatement p = conn.prepareStatement(sql);
        p.setString(1, "Admin Rep"); p.setString(2, "rep01"); p.setString(3, "Rep@123");
        p.executeUpdate();
        p.setString(1, "Support Rep"); p.setString(2, "rep02"); p.setString(3, "Rep@456");
        p.executeUpdate();
        p.close();
        System.out.println("2 sample service reps inserted.");
    }

    private static boolean tableExists(Connection conn, String tableName) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        ResultSet rs = meta.getTables(null, null, tableName.toUpperCase(), new String[]{"TABLE"});
        boolean exists = rs.next();
        rs.close();
        return exists;
    }

    /**
     * Adds missing columns to the COMPLAINT table for databases created
     * before STATUS, ASSIGNED_TEAM, and CREATED_DATE were part of the schema.
     */
    private static void migrateComplaintTable(Connection conn) throws SQLException {
        if (!columnExists(conn, "COMPLAINT", "STATUS")) {
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("ALTER TABLE COMPLAINT ADD COLUMN STATUS VARCHAR(20) DEFAULT 'OPEN'");
            stmt.close();
            System.out.println("Added STATUS column to COMPLAINT table.");
        }
        if (!columnExists(conn, "COMPLAINT", "ASSIGNED_TEAM")) {
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("ALTER TABLE COMPLAINT ADD COLUMN ASSIGNED_TEAM VARCHAR(50) DEFAULT 'Unassigned'");
            stmt.close();
            System.out.println("Added ASSIGNED_TEAM column to COMPLAINT table.");
        }
        if (!columnExists(conn, "COMPLAINT", "CREATED_DATE")) {
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("ALTER TABLE COMPLAINT ADD COLUMN CREATED_DATE TIMESTAMP DEFAULT CURRENT_TIMESTAMP");
            stmt.close();
            System.out.println("Added CREATED_DATE column to COMPLAINT table.");
        }
    }

    private static boolean columnExists(Connection conn, String tableName, String columnName) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        ResultSet rs = meta.getColumns(null, null, tableName.toUpperCase(), columnName.toUpperCase());
        boolean exists = rs.next();
        rs.close();
        return exists;
    }
}
