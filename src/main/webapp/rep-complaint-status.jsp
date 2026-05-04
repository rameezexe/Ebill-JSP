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

    <% if (request.getAttribute("success") != null) { %>
        <div class="alert alert-success" style="margin-top:20px;background:rgba(16,185,129,0.15);border:1px solid rgba(16,185,129,0.3);color:#10b981;border-radius:var(--radius);padding:14px 20px;"><%= request.getAttribute("success") %></div>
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
            <div class="detail-row" style="border-top:1px solid var(--border-glass);padding-top:12px;margin-top:12px;">
                <span class="label">Status</span>
                <span class="value">
                    <span class="badge badge-<%= c.getStatus() != null ? c.getStatus().toLowerCase() : "open" %>"><%= c.getStatus() %></span>
                </span>
            </div>
            <div class="detail-row"><span class="label">Assigned Team</span><span class="value"><%= c.getAssignedTeam() != null ? c.getAssignedTeam() : "Unassigned" %></span></div>
        </div>
    </div>

    <div class="glass-card" style="margin-top:24px;">
        <h3 style="margin-bottom:20px;font-size:18px;">✏️ Update Complaint</h3>
        <form action="rep-complaint-status" method="post">
            <input type="hidden" name="complaintId" value="<%= c.getComplaintId() %>">
            <div class="form-grid">
                <div class="form-group">
                    <label>Update Status</label>
                    <select name="status" required>
                        <option value="OPEN" <%= "OPEN".equals(c.getStatus()) ? "selected" : "" %>>OPEN</option>
                        <option value="ASSIGNED" <%= "ASSIGNED".equals(c.getStatus()) ? "selected" : "" %>>ASSIGNED</option>
                        <option value="IN_PROGRESS" <%= "IN_PROGRESS".equals(c.getStatus()) ? "selected" : "" %>>IN PROGRESS</option>
                        <option value="RESOLVED" <%= "RESOLVED".equals(c.getStatus()) ? "selected" : "" %>>RESOLVED</option>
                        <option value="CLOSED" <%= "CLOSED".equals(c.getStatus()) ? "selected" : "" %>>CLOSED</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>Assigned Team</label>
                    <select name="assignedTeam" required>
                        <option value="Unassigned" <%= "Unassigned".equals(c.getAssignedTeam()) ? "selected" : "" %>>Unassigned</option>
                        <option value="Billing Team" <%= "Billing Team".equals(c.getAssignedTeam()) ? "selected" : "" %>>Billing Team</option>
                        <option value="Technical Team" <%= "Technical Team".equals(c.getAssignedTeam()) ? "selected" : "" %>>Technical Team</option>
                        <option value="Field Team" <%= "Field Team".equals(c.getAssignedTeam()) ? "selected" : "" %>>Field Team</option>
                        <option value="Maintenance Team" <%= "Maintenance Team".equals(c.getAssignedTeam()) ? "selected" : "" %>>Maintenance Team</option>
                    </select>
                </div>
            </div>
            <div class="form-actions" style="margin-top:20px;">
                <button type="submit" class="btn btn-success">✅ Update Complaint</button>
            </div>
        </form>
    </div>
    <% } %>
</div>
</body>
</html>

