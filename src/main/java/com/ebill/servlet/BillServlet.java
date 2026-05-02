package com.ebill.servlet;

import com.ebill.dao.BillDAO;
import com.ebill.model.Bill;
import com.ebill.thread.BillGeneratorThread;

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
 * Servlet handling Bill operations:
 * - GET /api/bill?consumerId=... — Get bills using BillGeneratorThread (US004 - Threading)
 * - GET /api/bill/all — Get all bills
 * - GET /api/bill/search?type=email&value=... — Search by email (US002 - Polymorphism)
 * - GET /api/bill/search?type=billno&value=... — Search by bill number (US002 - Polymorphism)
 */
@WebServlet(urlPatterns = {"/api/bill", "/api/bill/all", "/api/bill/search"})
public class BillServlet extends HttpServlet {

    private BillDAO billDAO = new BillDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        String path = request.getServletPath();

        try {
            if ("/api/bill/all".equals(path)) {
                List<Bill> bills = billDAO.getAllBills();
                out.print(billListToJson(bills));

            } else if ("/api/bill/search".equals(path)) {
                // US002 - Polymorphism: search by email or billNo
                handlePolymorphicSearch(request, response, out);

            } else {
                // /api/bill?consumerId=... — US004: Uses Thread for bill generation
                handleBillGeneration(request, response, out);
            }
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\": \"Invalid number format\"}");
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\": \"Database error: " + escapeJson(e.getMessage()) + "\"}");
        }

        out.flush();
    }

    /**
     * US004 - Thread: Generate bills using BillGeneratorThread.
     * Each bill generation runs in a separate thread.
     */
    private void handleBillGeneration(HttpServletRequest request, HttpServletResponse response, PrintWriter out) throws SQLException {
        String idParam = request.getParameter("consumerId");
        if (idParam == null || idParam.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\": \"Consumer ID is required\"}");
            return;
        }

        long consumerId = Long.parseLong(idParam.trim());

        // US004: Create a separate thread for bill generation
        BillGeneratorThread billThread = new BillGeneratorThread(consumerId);
        billThread.start();

        try {
            // Wait for the thread to complete before sending response
            billThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\": \"Bill generation was interrupted\"}");
            return;
        }

        if (billThread.isSuccess()) {
            List<Bill> bills = billThread.getGeneratedBills();
            out.print(billListToJson(bills));
        } else {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print("{\"error\": \"" + escapeJson(billThread.getResultMessage()) + "\"}");
        }
    }

    /**
     * US002 - Polymorphism: Demonstrates method overloading.
     * Calls searchBills(String email) or searchBills(int billNumber) based on type parameter.
     */
    private void handlePolymorphicSearch(HttpServletRequest request, HttpServletResponse response, PrintWriter out) throws SQLException {
        String type = request.getParameter("type");
        String value = request.getParameter("value");

        if (type == null || value == null || value.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\": \"Both 'type' (email/billno) and 'value' parameters are required\"}");
            return;
        }

        List<Bill> bills;

        if ("email".equalsIgnoreCase(type)) {
            // Polymorphism: calls searchBills(String email)
            bills = billDAO.searchBills(value.trim());
        } else if ("billno".equalsIgnoreCase(type)) {
            // Polymorphism: calls searchBills(int billNumber)
            int billNumber = Integer.parseInt(value.trim());
            bills = billDAO.searchBills(billNumber);
        } else {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\": \"Invalid search type. Use 'email' or 'billno'\"}");
            return;
        }

        if (bills.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print("{\"error\": \"No bills found for the given " + type + ": " + escapeJson(value) + "\"}");
        } else {
            out.print(billListToJson(bills));
        }
    }

    /**
     * Converts a Bill object to JSON string.
     */
    private String billToJson(Bill b) {
        return "{" +
                "\"billId\": " + b.getBillId() + ", " +
                "\"consumerId\": " + b.getConsumerId() + ", " +
                "\"billNumber\": " + b.getBillNumber() + ", " +
                "\"billDate\": \"" + b.getBillDate() + "\", " +
                "\"dueDate\": \"" + b.getDueDate() + "\", " +
                "\"unitsConsumed\": " + b.getUnitsConsumed() + ", " +
                "\"dueAmount\": " + b.getDueAmount() + ", " +
                "\"payableAmount\": " + b.getPayableAmount() + ", " +
                "\"status\": \"" + escapeJson(b.getStatus()) + "\"" +
                "}";
    }

    /**
     * Converts a list of Bill objects to JSON array string.
     */
    private String billListToJson(List<Bill> bills) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < bills.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(billToJson(bills.get(i)));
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
