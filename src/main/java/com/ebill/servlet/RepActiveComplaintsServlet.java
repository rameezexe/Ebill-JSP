package com.ebill.servlet;

import com.ebill.dao.ComplaintDAO;
import com.ebill.model.Complaint;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/rep-active-complaints")
public class RepActiveComplaintsServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            ComplaintDAO dao = new ComplaintDAO();
            String search = req.getParameter("search");
            List<Complaint> complaints;
            if (search != null && !search.trim().isEmpty()) {
                complaints = dao.searchComplaints(search.trim());
                req.setAttribute("searchTerm", search);
            } else {
                complaints = dao.getOpenComplaints();
            }
            req.setAttribute("complaints", complaints);
            req.setAttribute("openCount", dao.getComplaintCountByStatus("OPEN"));
            req.getRequestDispatcher("/rep-active-complaints.jsp").forward(req, res);
        } catch (Exception e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/rep-active-complaints.jsp").forward(req, res);
        }
    }
}
