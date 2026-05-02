package com.ebill.servlet;

import com.ebill.dao.BillDAO;
import com.ebill.dao.PaymentDAO;
import com.ebill.model.Payment;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/card-payment")
public class CardPaymentServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession session = req.getSession();
        if (session.getAttribute("totalPayable") == null) { res.sendRedirect(req.getContextPath() + "/pay-bill"); return; }
        req.getRequestDispatcher("/card-details.jsp").forward(req, res);
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            HttpSession session = req.getSession();
            long consumerId = (long) session.getAttribute("consumerId");
            List<Integer> billIds = (List<Integer>) session.getAttribute("selectedBillIds");
            BigDecimal billAmount = (BigDecimal) session.getAttribute("billAmount");
            BigDecimal pgCharge = (BigDecimal) session.getAttribute("pgCharge");
            BigDecimal totalPayable = (BigDecimal) session.getAttribute("totalPayable");
            String paymentMode = (String) session.getAttribute("paymentMode");
            String cardNo = req.getParameter("cardNo");
            String cardHolder = req.getParameter("cardHolder");
            String cardLastFour = cardNo.length() >= 4 ? cardNo.substring(cardNo.length() - 4) : cardNo;

            // Create payment record
            Payment payment = new Payment();
            payment.setConsumerId(consumerId);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < billIds.size(); i++) { if (i > 0) sb.append(","); sb.append(billIds.get(i)); }
            payment.setBillIds(sb.toString());
            payment.setBillAmount(billAmount);
            payment.setPgCharge(pgCharge);
            payment.setTotalPayable(totalPayable);
            payment.setPaymentMode(paymentMode);
            payment.setCardLastFour(cardLastFour);
            payment.setCardHolder(cardHolder);

            PaymentDAO paymentDAO = new PaymentDAO();
            int txnId = paymentDAO.insertPayment(payment);

            // Mark bills as paid
            BillDAO billDAO = new BillDAO();
            billDAO.markBillsAsPaid(billIds);

            // Clean session payment data
            session.removeAttribute("selectedBillIds");
            session.removeAttribute("selectedBills");
            session.removeAttribute("billAmount");
            session.removeAttribute("pgCharge");
            session.removeAttribute("totalPayable");
            session.removeAttribute("paymentMode");

            // Load transaction for success page
            Payment txn = paymentDAO.getPaymentById(txnId);
            req.setAttribute("transaction", txn);
            req.getRequestDispatcher("/payment-success.jsp").forward(req, res);

        } catch (Exception e) {
            req.setAttribute("error", "Payment failed: " + e.getMessage());
            req.getRequestDispatcher("/card-details.jsp").forward(req, res);
        }
    }
}
