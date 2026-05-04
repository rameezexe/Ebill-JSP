package com.ebill.servlet;

import com.ebill.dao.ComplaintDAO;
import com.ebill.model.Complaint;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/rep-complaint-status")
public class RepComplaintStatusServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String idParam = req.getParameter("complaintId");
        if (idParam != null && !idParam.trim().isEmpty()) {
            try {
                int id = Integer.parseInt(idParam.trim());
                ComplaintDAO dao = new ComplaintDAO();
                Complaint c = dao.getComplaintById(id);
                if (c != null) {
                    req.setAttribute("complaint", c);
                } else {
                    req.setAttribute("error", "No complaint found with ID: " + id);
                }
            } catch (Exception e) {
                req.setAttribute("error", "Error: " + e.getMessage());
            }
        }
        req.getRequestDispatcher("/rep-complaint-status.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            int complaintId = Integer.parseInt(req.getParameter("complaintId"));
            String status = req.getParameter("status");
            String team = req.getParameter("assignedTeam");

            ComplaintDAO dao = new ComplaintDAO();
            dao.updateComplaintStatus(complaintId, status, team);

            // Reload the updated complaint
            Complaint c = dao.getComplaintById(complaintId);
            req.setAttribute("complaint", c);
            req.setAttribute("success", "Complaint #" + complaintId + " updated successfully!");
        } catch (Exception e) {
            req.setAttribute("error", "Update failed: " + e.getMessage());
        }
        req.getRequestDispatcher("/rep-complaint-status.jsp").forward(req, res);
    }
}
