package com.ebill.servlet;

import com.ebill.dao.ComplaintDAO;
import com.ebill.model.Complaint;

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
 * Servlet handling Complaint operations:
 * - POST /api/complaint/register — Register new complaint (US003)
 * - GET /api/complaint/all — Get all complaints
 */
@WebServlet(urlPatterns = {"/api/complaint/register", "/api/complaint/all"})
public class ComplaintServlet extends HttpServlet {

    private ComplaintDAO complaintDAO = new ComplaintDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        String path = request.getServletPath();

        if ("/api/complaint/register".equals(path)) {
            handleRegisterComplaint(request, response, out);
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

        if ("/api/complaint/all".equals(path)) {
            try {
                List<Complaint> complaints = complaintDAO.getAllComplaints();
                out.print(complaintListToJson(complaints));
            } catch (SQLException e) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print("{\"error\": \"Database error: " + escapeJson(e.getMessage()) + "\"}");
            }
        } else {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print("{\"error\": \"Endpoint not found\"}");
        }

        out.flush();
    }

    /**
     * US003: Register a new complaint
     */
    private void handleRegisterComplaint(HttpServletRequest request, HttpServletResponse response, PrintWriter out) {
        try {
            String complaintType = request.getParameter("complaintType");
            String category = request.getParameter("category");
            String landmark = request.getParameter("landmark");
            String customerName = request.getParameter("customerName");
            String problem = request.getParameter("problem");
            long consumerNumber = Long.parseLong(request.getParameter("consumerNumber"));
            String address = request.getParameter("address");
            String mobileNumber = request.getParameter("mobileNumber");

            Complaint complaint = new Complaint(complaintType, category, landmark, customerName,
                                                 problem, consumerNumber, address, mobileNumber);
            int complaintId = complaintDAO.insertComplaint(complaint);
            boolean success = complaintId > 0;

            if (success) {
                response.setStatus(HttpServletResponse.SC_CREATED);
                out.print("{\"success\": true, \"message\": \"Successfully registered Complaint\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print("{\"success\": false, \"message\": \"Failed to register complaint\"}");
            }
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\": \"Invalid Consumer Number format\"}");
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\": \"Database error: " + escapeJson(e.getMessage()) + "\"}");
        }
    }

    /**
     * Converts a Complaint object to JSON string.
     */
    private String complaintToJson(Complaint c) {
        return "{" +
                "\"complaintId\": " + c.getComplaintId() + ", " +
                "\"complaintType\": \"" + escapeJson(c.getComplaintType()) + "\", " +
                "\"category\": \"" + escapeJson(c.getCategory()) + "\", " +
                "\"landmark\": \"" + escapeJson(c.getLandmark()) + "\", " +
                "\"customerName\": \"" + escapeJson(c.getCustomerName()) + "\", " +
                "\"problem\": \"" + escapeJson(c.getProblem()) + "\", " +
                "\"consumerNumber\": " + c.getConsumerNumber() + ", " +
                "\"address\": \"" + escapeJson(c.getAddress()) + "\", " +
                "\"mobileNumber\": \"" + escapeJson(c.getMobileNumber()) + "\"" +
                "}";
    }

    /**
     * Converts a list of Complaint objects to JSON array string.
     */
    private String complaintListToJson(List<Complaint> complaints) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < complaints.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(complaintToJson(complaints.get(i)));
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
