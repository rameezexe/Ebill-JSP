<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.ebill.model.Customer, java.math.BigDecimal" %>
<%
    Customer customer = (Customer) session.getAttribute("customer");
    if (customer == null) { response.sendRedirect("login.jsp"); return; }
    BigDecimal totalPayable = (BigDecimal) session.getAttribute("totalPayable");
    String paymentMode = (String) session.getAttribute("paymentMode");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Card Details - E-Bill Management</title>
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
        <h2><%= "CREDIT".equals(paymentMode) ? "Credit" : "Debit" %> Card Details</h2>
        <p>Enter your card information to complete payment</p>
    </div>

    <% if (request.getAttribute("error") != null) { %>
        <div class="alert alert-error"><%= request.getAttribute("error") %></div>
    <% } %>

    <div class="glass-card" style="max-width:500px;margin:0 auto;">
        <div style="text-align:center;margin-bottom:24px;">
            <span style="font-size:14px;color:var(--text-muted);">Amount to pay</span>
            <div style="font-size:32px;font-weight:700;color:var(--accent-cyan);">₹<%= totalPayable %></div>
        </div>

        <form action="card-payment" method="post">
            <div class="form-group" style="margin-bottom:20px;">
                <label><%= "CREDIT".equals(paymentMode) ? "Credit" : "Debit" %> Card</label>
                <input type="text" name="cardNo" placeholder="1234 5678 9012 3456" maxlength="16" minlength="16" pattern="\d{16}" required>
            </div>
            <div class="form-group" style="margin-bottom:20px;">
                <label>Card Holder Name</label>
                <input type="text" name="cardHolder" placeholder="Name on card" minlength="10" required>
            </div>
            <div style="display:flex;gap:16px;margin-bottom:20px;">
                <div class="form-group" style="flex:1;">
                    <label>Expiry Date</label>
                    <input type="text" name="expiryDate" placeholder="MM/YY" maxlength="5" pattern="\d{2}/\d{2}" required>
                </div>
                <div class="form-group" style="flex:1;">
                    <label>CVV</label>
                    <input type="password" name="cvv" placeholder="***" maxlength="3" minlength="3" pattern="\d{3}" required>
                </div>
            </div>
            <button type="submit" class="btn btn-success" style="width:100%;justify-content:center;">🔒 Make Payment</button>
        </form>
    </div>
</div>
</body>
</html>
