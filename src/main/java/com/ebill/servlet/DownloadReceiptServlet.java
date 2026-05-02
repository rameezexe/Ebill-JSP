package com.ebill.servlet;

import com.ebill.dao.PaymentDAO;
import com.ebill.model.Payment;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/download-receipt")
public class DownloadReceiptServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            int txnId = Integer.parseInt(req.getParameter("txnId"));
            PaymentDAO dao = new PaymentDAO();
            Payment p = dao.getPaymentById(txnId);
            if (p == null) { res.sendError(404, "Transaction not found"); return; }

            res.setContentType("text/plain");
            res.setHeader("Content-Disposition", "attachment; filename=receipt_" + txnId + ".txt");
            PrintWriter out = res.getWriter();
            out.println("============================================");
            out.println("       E-BILL MANAGEMENT SYSTEM");
            out.println("         PAYMENT RECEIPT");
            out.println("============================================");
            out.println("Transaction ID  : " + p.getTransactionId());
            out.println("Consumer ID     : " + p.getConsumerId());
            out.println("Bill IDs Paid   : " + p.getBillIds());
            out.println("Bill Amount     : Rs. " + p.getBillAmount());
            out.println("PG Charge       : Rs. " + p.getPgCharge());
            out.println("Total Paid      : Rs. " + p.getTotalPayable());
            out.println("Payment Mode    : " + p.getPaymentMode());
            out.println("Card (Last 4)   : XXXX-XXXX-XXXX-" + p.getCardLastFour());
            out.println("Card Holder     : " + p.getCardHolder());
            out.println("Payment Date    : " + p.getPaymentDate());
            out.println("============================================");
            out.println("  Thank you for your payment!");
            out.println("============================================");
            out.flush();
        } catch (Exception e) {
            res.sendError(500, "Error generating receipt");
        }
    }
}
