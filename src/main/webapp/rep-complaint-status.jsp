<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.ebill.model.ServiceRep" %>
<%
    ServiceRep rep = (ServiceRep) session.getAttribute("rep");
    if (rep == null) { response.sendRedirect("login.jsp"); return; }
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
    <div class="topnav-brand"><span>⚡</span> E-Bill <span style="font-size:12px;color:var(--accent-amber);margin-left:8px;">REP PORTAL</span></div>
    <ul class="topnav-links">
        <li><a href="rep-home">Home</a></li>
        <li><a href="rep-active-complaints">Active Complaints</a></li>
        <li><a href="rep-complaint-status" class="active">Complaint Status</a></li>
        <li><a href="rep-feedback.jsp">Feedback</a></li>
    </ul>
    <div class="topnav-right">
        <span>Welcome <span class="welcome"><%= rep.getRepName() %></span></span>
        <a href="logout" class="btn-logout">Logout</a>
    </div>
</nav>
<div class="page-container">
    <div class="page-header">
        <h2>Complaint Status</h2>
        <p>Look up complaint details and current status</p>
    </div>
    <div class="glass-card">
        <form action="rep-complaint-status" method="get" class="search-bar">
            <input type="text" name="complaintId" placeholder="Enter Complaint ID" value="<%= request.getParameter("complaintId") != null ? request.getParameter("complaintId") : "" %>" required>
            <button type="submit" class="btn btn-primary">🔍 Get Status</button>
            <button type="reset" class="btn btn-secondary" onclick="window.location='rep-complaint-status'">Reset</button>
        </form>
    </div>

    <% if (request.getAttribute("error") != null) { %>
        <div class="alert alert-error" style="margin-top:20px;"><%= request.getAttribute("error") %></div>
    <% } %>

    <% com.ebill.model.Complaint c = (com.ebill.model.Complaint) request.getAttribute("complaint"); %>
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
        </div>
    </div>
    <% } %>
</div>
</body>
</html>
