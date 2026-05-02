package com.ebill.servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/payment")
public class PaymentServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession session = req.getSession();
        BigDecimal billAmount = (BigDecimal) session.getAttribute("billAmount");
        if (billAmount == null) { res.sendRedirect(req.getContextPath() + "/pay-bill"); return; }
        BigDecimal pgCharge = billAmount.multiply(new BigDecimal("0.02")).setScale(2, BigDecimal.ROUND_HALF_UP);
        BigDecimal totalPayable = billAmount.add(pgCharge);
        req.setAttribute("billAmount", billAmount);
        req.setAttribute("pgCharge", pgCharge);
        req.setAttribute("totalPayable", totalPayable);
        req.getRequestDispatcher("/payment.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String paymentMode = req.getParameter("paymentMode");
        HttpSession session = req.getSession();
        BigDecimal billAmount = (BigDecimal) session.getAttribute("billAmount");
        BigDecimal pgCharge = billAmount.multiply(new BigDecimal("0.02")).setScale(2, BigDecimal.ROUND_HALF_UP);
        BigDecimal totalPayable = billAmount.add(pgCharge);
        session.setAttribute("paymentMode", paymentMode);
        session.setAttribute("pgCharge", pgCharge);
        session.setAttribute("totalPayable", totalPayable);
        res.sendRedirect(req.getContextPath() + "/card-payment");
    }
}
