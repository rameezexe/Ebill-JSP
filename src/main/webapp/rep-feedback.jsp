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
    <title>Feedback - E-Bill Management</title>
    <link rel="stylesheet" href="css/webapp.css">
</head>
<body>
<nav class="topnav">
    <div class="topnav-brand"><span>⚡</span> E-Bill <span style="font-size:12px;color:var(--accent-amber);margin-left:8px;">REP PORTAL</span></div>
    <ul class="topnav-links">
        <li><a href="rep-home">Home</a></li>
        <li><a href="rep-active-complaints">Active Complaints</a></li>
        <li><a href="rep-complaint-status.jsp">Complaint Status</a></li>
        <li><a href="rep-feedback.jsp" class="active">Feedback</a></li>
    </ul>
    <div class="topnav-right">
        <span>Welcome <span class="welcome"><%= rep.getRepName() %></span></span>
        <a href="logout" class="btn-logout">Logout</a>
    </div>
</nav>
<div class="page-container">
    <div class="page-header">
        <h2>Customer Feedback</h2>
        <p>View and manage customer feedback</p>
    </div>
    <div class="glass-card">
        <div style="text-align:center;padding:60px 20px;">
            <div style="font-size:64px;margin-bottom:16px;">💬</div>
            <h3>Feedback Portal</h3>
            <p style="color:var(--text-muted);margin-top:12px;">Customer feedback will appear here once complaints are resolved.</p>
        </div>
    </div>
</div>
</body>
</html>
