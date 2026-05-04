<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.ebill.model.Customer, com.ebill.model.Complaint" %>
<%
    Customer customer = (Customer) session.getAttribute("customer");
    if (customer == null) { response.sendRedirect("login.jsp"); return; }
    Complaint c = (Complaint) request.getAttribute("complaint");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Complaint Status - E-Bill Management</title>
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
        <li><a href="complaint-status" class="active">Complaint Status</a></li>
    </ul>
    <div class="topnav-right">
        <span>Welcome <span class="welcome"><%= customer.getCustomerName() %></span></span>
        <a href="logout" class="btn-logout">Logout</a>
    </div>
</nav>

<div class="page-container">
    <div class="page-header">
        <h2>Complaint Status</h2>
        <p>Check the status of your registered complaint (US006)</p>
    </div>

    <div class="glass-card">
        <form action="complaint-status" method="get" class="search-bar">
            <input type="text" name="complaintId" placeholder="Enter Complaint ID" value="<%= request.getParameter("complaintId") != null ? request.getParameter("complaintId") : "" %>" required>
            <button type="submit" class="btn btn-primary">🔍 Get Complaint Status</button>
            <button type="reset" class="btn btn-secondary" onclick="window.location='complaint-status'">Reset</button>
        </form>
    </div>

    <% if (request.getAttribute("error") != null) { %>
        <div class="alert alert-error" style="margin-top:20px;"><%= request.getAttribute("error") %></div>
    <% } %>

    <% if (c != null) { %>
    <div class="glass-card" style="margin-top:24px;">
        <h3 style="margin-bottom:20px;font-size:18px;">Complaint #<%= c.getComplaintId() %></h3>
        <div class="success-details" style="max-width:100%;">
            <div class="detail-row"><span class="label">Complaint ID</span><span class="value"><%= c.getComplaintId() %></span></div>
            <div class="detail-row"><span class="label">Type</span><span class="value"><%= c.getComplaintType() %></span></div>
            <div class="detail-row"><span class="label">Category</span><span class="value"><%= c.getCategory() %></span></div>
            <div class="detail-row"><span class="label">Customer Name</span><span class="value"><%= c.getCustomerName() %></span></div>
            <div class="detail-row"><span class="label">Consumer Number</span><span class="value"><%= c.getConsumerNumber() %></span></div>
            <div class="detail-row"><span class="label">Problem</span><span class="value"><%= c.getProblem() %></span></div>
            <div class="detail-row"><span class="label">Address</span><span class="value"><%= c.getAddress() %></span></div>
            <div class="detail-row"><span class="label">Mobile</span><span class="value"><%= c.getMobileNumber() %></span></div>
            <div class="detail-row" style="border-top:1px solid var(--border-glass);padding-top:12px;margin-top:12px;">
                <span class="label">Status</span>
                <span class="value">
                    <span class="badge badge-<%= c.getStatus() != null ? c.getStatus().toLowerCase() : "open" %>"><%= c.getStatus() %></span>
                </span>
            </div>
            <div class="detail-row"><span class="label">Assigned Team</span><span class="value"><%= c.getAssignedTeam() != null ? c.getAssignedTeam() : "Unassigned" %></span></div>
        </div>
    </div>
    <% } %>
</div>
</body>
</html>
