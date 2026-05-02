package com.ebill.servlet;

import com.ebill.dao.ComplaintDAO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/rep-home")
public class RepHomeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            ComplaintDAO dao = new ComplaintDAO();
            req.setAttribute("openCount", dao.getComplaintCountByStatus("OPEN"));
            req.setAttribute("resolvedCount", dao.getComplaintCountByStatus("RESOLVED"));
            req.setAttribute("assignedCount", dao.getComplaintCountByStatus("ASSIGNED"));
            req.setAttribute("allComplaints", dao.getAllComplaints());
            req.getRequestDispatcher("/rep-home.jsp").forward(req, res);
        } catch (Exception e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/rep-home.jsp").forward(req, res);
        }
    }
}
