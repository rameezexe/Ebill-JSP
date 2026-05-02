<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.ebill.model.Customer, java.math.BigDecimal" %>
<%
    Customer customer = (Customer) session.getAttribute("customer");
    if (customer == null) { response.sendRedirect("login.jsp"); return; }
    BigDecimal billAmount = (BigDecimal) request.getAttribute("billAmount");
    BigDecimal pgCharge = (BigDecimal) request.getAttribute("pgCharge");
    BigDecimal totalPayable = (BigDecimal) request.getAttribute("totalPayable");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Payment - E-Bill Management</title>
    <link rel="stylesheet" href="css/webapp.css">
</head>
<body>
<nav class="topnav">
    <div class="topnav-brand"><span>⚡</span> E-Bill</div>
    <ul class="topnav-links">
        <li><a href="home">Home</a></li>
        <li><a href="pay-bill" class="active">Pay Bill</a></li>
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
    <div class="page-header">
        <h2>Payment Summary</h2>
        <p>Review your payment details (US003)</p>
    </div>

    <div class="glass-card">
        <div class="payment-summary">
            <div class="summary-row">
                <span class="label">Bill Amount</span>
                <span class="value">₹<%= billAmount %></span>
            </div>
            <div class="summary-row">
                <span class="label">PG Charge (2%)</span>
                <span class="value">₹<%= pgCharge %></span>
            </div>
            <div class="summary-row total">
                <span class="label">Total Payable Amount</span>
                <span class="value">₹<%= totalPayable %></span>
            </div>

            <form action="payment" method="post" style="margin-top:32px;">
                <div class="form-group">
                    <label>Mode of Payment</label>
                    <select name="paymentMode" required>
                        <option value="CREDIT">Credit Card</option>
                        <option value="DEBIT">Debit Card</option>
                    </select>
                </div>
                <div class="form-actions">
                    <a href="home" class="btn btn-secondary">← Back to Home</a>
                    <button type="submit" class="btn btn-primary">Pay Now →</button>
                </div>
            </form>
        </div>
    </div>
</div>
</body>
</html>
