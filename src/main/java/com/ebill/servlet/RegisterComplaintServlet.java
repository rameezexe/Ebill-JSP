package com.ebill.servlet;

import com.ebill.dao.ComplaintDAO;
import com.ebill.model.Complaint;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/register-complaint")
public class RegisterComplaintServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.getRequestDispatcher("/register-complaint.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            long consumerId = (long) req.getSession().getAttribute("consumerId");
            String customerName = (String) req.getSession().getAttribute("customerName");
            Complaint c = new Complaint(
                req.getParameter("complaintType"),
                req.getParameter("category"),
                req.getParameter("landmark"),
                customerName,
                req.getParameter("problem"),
                consumerId,
                req.getParameter("address"),
                req.getParameter("mobileNumber")
            );
            ComplaintDAO dao = new ComplaintDAO();
            int complaintId = dao.insertComplaint(c);
            req.setAttribute("complaintId", complaintId);
            req.getRequestDispatcher("/complaint-success.jsp").forward(req, res);
        } catch (Exception e) {
            req.setAttribute("error", "Failed: " + e.getMessage());
            req.getRequestDispatcher("/register-complaint.jsp").forward(req, res);
        }
    }
}
