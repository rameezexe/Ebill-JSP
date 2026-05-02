<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.ebill.model.Customer, com.ebill.model.Payment" %>
<%
    Customer customer = (Customer) session.getAttribute("customer");
    if (customer == null) { response.sendRedirect("login.jsp"); return; }
    Payment txn = (Payment) request.getAttribute("transaction");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Payment Successful - E-Bill Management</title>
    <link rel="stylesheet" href="css/webapp.css">
</head>
<body>
<nav class="topnav">
    <div class="topnav-brand"><span>⚡</span> E-Bill</div>
    <ul class="topnav-links">
        <li><a href="home">Home</a></li>
        <li><a href="pay-bill">Pay Bill</a></li>
        <li><a href="bill-history">Bill History</a></li>
        <li><a href="register-complaint">Register Complaint</a></li>
        <li><a href="complaint-status">Complaint Status</a></li>
    </ul>
    <div class="topnav-right">
        <span>Welcome <span class="welcome"><%= customer.getCustomerName() %></span></span>
        <a href="logout" class="btn-logout">Logout</a>
    </div>
</nav>

<div class="page-container">
    <div class="glass-card">
        <div class="success-container">
            <div class="success-icon">🎉</div>
            <div class="success-msg">Payment Successful!</div>
            <div class="success-details">
                <div class="detail-row"><span class="label">Transaction ID</span><span class="value"><%= txn.getTransactionId() %></span></div>
                <div class="detail-row"><span class="label">Bill IDs Paid</span><span class="value"><%= txn.getBillIds() %></span></div>
                <div class="detail-row"><span class="label">Bill Amount</span><span class="value">₹<%= txn.getBillAmount() %></span></div>
                <div class="detail-row"><span class="label">PG Charge</span><span class="value">₹<%= txn.getPgCharge() %></span></div>
                <div class="detail-row"><span class="label">Total Paid</span><span class="value" style="color:var(--accent-green);">₹<%= txn.getTotalPayable() %></span></div>
                <div class="detail-row"><span class="label">Payment Mode</span><span class="value"><%= txn.getPaymentMode() %></span></div>
                <div class="detail-row"><span class="label">Card</span><span class="value">XXXX-XXXX-XXXX-<%= txn.getCardLastFour() %></span></div>
                <div class="detail-row"><span class="label">Date</span><span class="value"><%= txn.getPaymentDate() %></span></div>
            </div>
            <div class="form-actions" style="justify-content:center;margin-top:32px;">
                <a href="download-receipt?txnId=<%= txn.getTransactionId() %>" class="btn btn-success">📥 Download Receipt</a>
                <a href="home" class="btn btn-secondary">← Back to Home</a>
            </div>
        </div>
    </div>
</div>
</body>
</html>
