package com.ebill.servlet;

import com.ebill.dao.BillDAO;
import com.ebill.model.Bill;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/pay-bill")
public class PayBillServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            long consumerId = (long) req.getSession().getAttribute("consumerId");
            BillDAO dao = new BillDAO();
            List<Bill> unpaidBills = dao.getUnpaidBills(consumerId);
            req.setAttribute("unpaidBills", unpaidBills);
            req.getRequestDispatcher("/pay-bill.jsp").forward(req, res);
        } catch (Exception e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/home.jsp").forward(req, res);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String[] selectedBills = req.getParameterValues("selectedBills");
        if (selectedBills == null || selectedBills.length == 0) {
            req.setAttribute("error", "Please select at least one bill.");
            doGet(req, res);
            return;
        }
        try {
            BillDAO dao = new BillDAO();
            java.util.List<Integer> billIds = new java.util.ArrayList<>();
            for (String id : selectedBills) billIds.add(Integer.parseInt(id));
            java.util.List<Bill> bills = dao.getBillsByIds(billIds);
            java.math.BigDecimal total = java.math.BigDecimal.ZERO;
            for (Bill b : bills) total = total.add(b.getPayableAmount());
            HttpSession session = req.getSession();
            session.setAttribute("selectedBillIds", billIds);
            session.setAttribute("selectedBills", bills);
            session.setAttribute("billAmount", total);
            res.sendRedirect(req.getContextPath() + "/payment");
        } catch (Exception e) {
            req.setAttribute("error", e.getMessage());
            doGet(req, res);
        }
    }
}
