package com.ebill.servlet;

import com.ebill.dao.BillDAO;
import com.ebill.model.Bill;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/bill-history")
public class BillHistoryServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            long consumerId = (long) req.getSession().getAttribute("consumerId");
            BillDAO dao = new BillDAO();
            List<Bill> bills = dao.getBillHistory(consumerId, 5);
            req.setAttribute("bills", bills);
            req.getRequestDispatcher("/bill-history.jsp").forward(req, res);
        } catch (Exception e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/home.jsp").forward(req, res);
        }
    }
}
