<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.ebill.model.ServiceRep, com.ebill.model.Complaint, java.util.List" %>
<%
    ServiceRep rep = (ServiceRep) session.getAttribute("rep");
    if (rep == null) { response.sendRedirect("login.jsp"); return; }
    List<Complaint> complaints = (List<Complaint>) request.getAttribute("complaints");
    Integer openCount = (Integer) request.getAttribute("openCount");
    String searchTerm = (String) request.getAttribute("searchTerm");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Active Complaints - E-Bill Management</title>
    <link rel="stylesheet" href="css/webapp.css">
</head>
<body>
<nav class="topnav">
    <div class="topnav-brand"><span>⚡</span> E-Bill <span style="font-size:12px;color:var(--accent-amber);margin-left:8px;">REP PORTAL</span></div>
    <ul class="topnav-links">
        <li><a href="rep-home">Home</a></li>
        <li><a href="rep-active-complaints" class="active">Active Complaints</a></li>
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
        <h2>Active Complaints</h2>
        <p><%= openCount != null ? openCount : 0 %> open complaint(s)</p>
    </div>

    <div class="glass-card">
        <form action="rep-active-complaints" method="get" class="search-bar">
            <input type="text" name="search" placeholder="Search by customer name or complaint ID" value="<%= searchTerm != null ? searchTerm : "" %>">
            <button type="submit" class="btn btn-primary">🔍 Search</button>
            <a href="rep-active-complaints" class="btn btn-secondary">Reset</a>
        </form>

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
                        <td><%= c.getProblem().length() > 50 ? c.getProblem().substring(0, 50) + "..." : c.getProblem() %></td>
                        <td><span class="badge badge-<%= c.getStatus() != null ? c.getStatus().toLowerCase() : "open" %>"><%= c.getStatus() != null ? c.getStatus() : "OPEN" %></span></td>
                    </tr>
                <% } %>
                </tbody>
            </table>
        </div>
        <% } else { %>
            <div style="text-align:center;padding:40px;color:var(--text-muted);">
                <div style="font-size:48px;margin-bottom:16px;">📋</div>
                <h3>No complaints found</h3>
            </div>
        <% } %>
    </div>
</div>
</body>
</html>
