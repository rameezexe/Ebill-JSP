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
    <title>Complaint Registered - E-Bill Management</title>
    <link rel="stylesheet" href="css/webapp.css">
</head>
<body>
<nav class="topnav">
    <div class="topnav-brand"><span>⚡</span> E-Bill</div>
    <ul class="topnav-links">
        <li><a href="home">Home</a></li>
        <li><a href="pay-bill">Pay Bill</a></li>
        <li><a href="bill-history">Bill History</a></li>
        <li><a href="register-complaint" class="active">Register Complaint</a></li>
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
            <div class="success-icon">✅</div>
            <div class="success-msg">Complaint Registered Successfully!</div>
            <p style="color:var(--text-secondary);font-size:16px;">Your complaint ID is:</p>
            <div style="font-size:42px;font-weight:700;color:var(--accent-cyan);margin:16px 0;"><%= request.getAttribute("complaintId") %></div>
            <p style="color:var(--text-muted);font-size:14px;">Please save this ID to track your complaint status.</p>
            <div class="form-actions" style="justify-content:center;margin-top:32px;">
                <a href="complaint-status?complaintId=<%= request.getAttribute("complaintId") %>" class="btn btn-primary">🔍 Check Status</a>
                <a href="home" class="btn btn-secondary">← Back to Home</a>
            </div>
        </div>
    </div>
</div>
</body>
</html>
