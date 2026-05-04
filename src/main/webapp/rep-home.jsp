<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.ebill.model.ServiceRep, com.ebill.model.Complaint, java.util.List" %>
<%
    ServiceRep rep = (ServiceRep) session.getAttribute("rep");
    if (rep == null) { response.sendRedirect("login.jsp"); return; }
    Integer openCount = (Integer) request.getAttribute("openCount");
    Integer resolvedCount = (Integer) request.getAttribute("resolvedCount");
    Integer assignedCount = (Integer) request.getAttribute("assignedCount");
    List<Complaint> complaints = (List<Complaint>) request.getAttribute("allComplaints");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Rep Dashboard - E-Bill Management</title>
    <link rel="stylesheet" href="css/webapp.css">
</head>
<body>
<nav class="topnav">
    <div class="topnav-brand"><span>⚡</span> E-Bill <span style="font-size:12px;color:var(--accent-amber);margin-left:8px;">REP PORTAL</span></div>
    <ul class="topnav-links">
        <li><a href="rep-home" class="active">Home</a></li>
        <li><a href="rep-active-complaints">Active Complaints</a></li>
        <li><a href="rep-complaint-status">Complaint Status</a></li>
        <li><a href="rep-feedback.jsp">Feedback</a></li>
    </ul>
    <div class="topnav-right">
        <span>Welcome <span class="welcome"><%= rep.getRepName() %></span></span>
        <a href="logout" class="btn-logout">Logout</a>
    </div>
</nav>

<div class="page-container">
    <div class="page-header">
        <h2>Service Representative Dashboard</h2>
        <p>Complaint overview and management (US007)</p>
    </div>

    <div class="stats-grid">
        <div class="stat-card amber">
            <div class="stat-value"><%= openCount != null ? openCount : 0 %></div>
            <div class="stat-label">Open</div>
        </div>
        <div class="stat-card blue">
            <div class="stat-value"><%= assignedCount != null ? assignedCount : 0 %></div>
            <div class="stat-label">Assigned</div>
        </div>
        <div class="stat-card green">
            <div class="stat-value"><%= resolvedCount != null ? resolvedCount : 0 %></div>
            <div class="stat-label">Resolved</div>
        </div>
    </div>

    <div class="glass-card">
        <h3 style="margin-bottom:20px;font-size:18px;">All Complaints</h3>
        <% if (complaints != null && !complaints.isEmpty()) { %>
        <div class="table-container">
            <table>
                <thead>
                    <tr><th>ID</th><th>Type</th><th>Category</th><th>Customer</th><th>Consumer No</th><th>Mobile</th><th>Problem</th><th>Status</th></tr>
                </thead>
                <tbody>
                <% for (Complaint c : complaints) { %>
                    <tr>
                        <td><%= c.getComplaintId() %></td>
                        <td><%= c.getComplaintType() %></td>
                        <td><%= c.getCategory() %></td>
                        <td><%= c.getCustomerName() %></td>
                        <td><%= c.getConsumerNumber() %></td>
                        <td><%= c.getMobileNumber() %></td>
                        <td><%= c.getProblem().length() > 40 ? c.getProblem().substring(0, 40) + "..." : c.getProblem() %></td>
                        <td><span class="badge badge-<%= c.getStatus() != null ? c.getStatus().toLowerCase() : "open" %>"><%= c.getStatus() != null ? c.getStatus() : "OPEN" %></span></td>
                    </tr>
                <% } %>
                </tbody>
            </table>
        </div>
        <% } else { %>
            <p style="color:var(--text-muted);text-align:center;padding:20px;">No complaints registered yet.</p>
        <% } %>
    </div>
</div>
</body>
</html>
