<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.ebill.model.Customer" %>
<%
    Customer customer = (Customer) session.getAttribute("customer");
    if (customer == null) { response.sendRedirect("login.jsp"); return; }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Home - E-Bill Management</title>
    <link rel="stylesheet" href="css/webapp.css">
</head>
<body>
<nav class="topnav">
    <div class="topnav-brand"><span>⚡</span> E-Bill</div>
    <ul class="topnav-links">
        <li><a href="home" class="active">Home</a></li>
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
    <div class="page-header">
        <h2>Welcome, <%= customer.getTitle() %> <%= customer.getCustomerName() %></h2>
        <p>Your electricity bill management dashboard</p>
    </div>

    <div class="stats-grid">
        <div class="stat-card blue">
            <div class="stat-value" style="font-size:22px !important;"><%= customer.getConsumerId() %></div>
            <div class="stat-label">Consumer ID</div>
        </div>
        <div class="stat-card green">
            <div class="stat-value"><%= customer.getBillNumber() %></div>
            <div class="stat-label">Bill Number</div>
        </div>
        <div class="stat-card amber">
            <div class="stat-value" style="font-size:16px !important;"><%= customer.getEmail() %></div>
            <div class="stat-label">Email</div>
        </div>
    </div>

    <div class="glass-card">
        <h3 style="margin-bottom:20px;font-size:18px;">Quick Actions</h3>
        <div style="display:flex;gap:16px;flex-wrap:wrap;">
            <a href="pay-bill" class="btn btn-primary">💳 Pay Bill</a>
            <a href="bill-history" class="btn btn-secondary">📊 Bill History</a>
            <a href="register-complaint" class="btn btn-secondary">📝 Register Complaint</a>
            <a href="complaint-status" class="btn btn-secondary">🔍 Complaint Status</a>
        </div>
    </div>
</div>
</body>
</html>
