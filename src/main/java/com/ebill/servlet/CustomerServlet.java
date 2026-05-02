package com.ebill.servlet;

import com.ebill.dao.CustomerDAO;
import com.ebill.exception.CustomerNotFoundException;
import com.ebill.exception.EmailAlreadyExistException;
import com.ebill.model.Customer;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

/**
 * Servlet handling Customer operations:
 * - POST /api/customer/register — Register new customer with EmailAlreadyExist check (US001)
 * - GET /api/customer/search?consumerId=... — Search by ID (US004)
 * - GET /api/customer/searchByEmail?domain=... — Search by email domain with CustomerNotFound (US005)
 */
@WebServlet(urlPatterns = {"/api/customer/register", "/api/customer/search", "/api/customer/searchByEmail", "/api/customer/all"})
public class CustomerServlet extends HttpServlet {

    private CustomerDAO customerDAO = new CustomerDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        String path = request.getServletPath();

        if ("/api/customer/register".equals(path)) {
            handleRegister(request, response, out);
        } else {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print("{\"error\": \"Endpoint not found\"}");
        }
        out.flush();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        String path = request.getServletPath();

        try {
            switch (path) {
                case "/api/customer/search":
                    handleSearchById(request, response, out);
                    break;
                case "/api/customer/searchByEmail":
                    handleSearchByEmail(request, response, out);
                    break;
                case "/api/customer/all":
                    handleGetAll(response, out);
                    break;
                default:
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print("{\"error\": \"Endpoint not found\"}");
            }
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\": \"Database error: " + escapeJson(e.getMessage()) + "\"}");
        }
        out.flush();
    }

    /**
     * US001: Register a new customer with EmailAlreadyExist custom exception check
     */
    private void handleRegister(HttpServletRequest request, HttpServletResponse response, PrintWriter out) {
        try {
            long consumerId = Long.parseLong(request.getParameter("consumerId"));
            int billNumber = Integer.parseInt(request.getParameter("billNumber"));
            String title = request.getParameter("title");
            String customerName = request.getParameter("customerName");
            String email = request.getParameter("email");
            String mobileNumber = request.getParameter("mobileNumber");
            String userId = request.getParameter("userId");
            String password = request.getParameter("password");

            Customer customer = new Customer(consumerId, billNumber, title, customerName, email, mobileNumber, userId, password);
            boolean success = customerDAO.insertCustomer(customer);

            if (success) {
                response.setStatus(HttpServletResponse.SC_CREATED);
                out.print("{\"success\": true, \"message\": \"Customer Registration is successful\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print("{\"success\": false, \"message\": \"Failed to register customer\"}");
            }
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\": \"Invalid number format: " + escapeJson(e.getMessage()) + "\"}");
        } catch (EmailAlreadyExistException e) {
            // US001 - Custom Exception: Email already registered
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            out.print("{\"error\": \"" + escapeJson(e.getMessage()) + "\"}");
            System.out.println("EmailAlreadyExistException: " + e.getMessage());
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            String msg = e.getMessage();
            if (msg != null && msg.contains("duplicate")) {
                out.print("{\"error\": \"Customer with this Consumer ID or User ID already exists.\"}");
            } else {
                out.print("{\"error\": \"Database error: " + escapeJson(msg) + "\"}");
            }
        }
    }

    /**
     * US004: Search customer by Consumer ID
     */
    private void handleSearchById(HttpServletRequest request, HttpServletResponse response, PrintWriter out) throws SQLException {
        String idParam = request.getParameter("consumerId");
        if (idParam == null || idParam.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\": \"Consumer ID is required\"}");
            return;
        }

        try {
            long consumerId = Long.parseLong(idParam.trim());
            Customer customer = customerDAO.getCustomerById(consumerId);

            if (customer != null) {
                out.print(customerToJson(customer));
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print("{\"error\": \"No Such Customer Exist with the Given Customer Id.\"}");
            }
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\": \"Invalid Consumer ID format\"}");
        }
    }

    /**
     * US005: Search customers by email domain with CustomerNotFoundException
     */
    private void handleSearchByEmail(HttpServletRequest request, HttpServletResponse response, PrintWriter out) throws SQLException {
        String domain = request.getParameter("domain");
        if (domain == null || domain.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\": \"Email domain is required\"}");
            return;
        }

        try {
            List<Customer> customers = customerDAO.getCustomersByEmailDomain(domain.trim());
            out.print(customerListToJson(customers));
        } catch (CustomerNotFoundException e) {
            // US005 - Custom Exception: No customer found for the domain
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print("{\"error\": \"" + escapeJson(e.getMessage()) + "\"}");
            System.out.println("CustomerNotFoundException: " + e.getMessage());
        }
    }

    /**
     * Get all customers
     */
    private void handleGetAll(HttpServletResponse response, PrintWriter out) throws SQLException {
        List<Customer> customers = customerDAO.getAllCustomers();
        out.print(customerListToJson(customers));
    }

    /**
     * Converts a Customer object to JSON string.
     */
    private String customerToJson(Customer c) {
        return "{" +
                "\"consumerId\": " + c.getConsumerId() + ", " +
                "\"billNumber\": " + c.getBillNumber() + ", " +
                "\"title\": \"" + escapeJson(c.getTitle()) + "\", " +
                "\"customerName\": \"" + escapeJson(c.getCustomerName()) + "\", " +
                "\"email\": \"" + escapeJson(c.getEmail()) + "\", " +
                "\"mobileNumber\": \"" + escapeJson(c.getMobileNumber()) + "\", " +
                "\"userId\": \"" + escapeJson(c.getUserId()) + "\"" +
                "}";
    }

    /**
     * Converts a list of Customer objects to JSON array string.
     */
    private String customerListToJson(List<Customer> customers) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < customers.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(customerToJson(customers.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Escapes special characters for JSON strings.
     */
    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
}
