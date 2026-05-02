<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.ebill.model.Customer, com.ebill.model.Bill, java.util.List" %>
<%
    Customer customer = (Customer) session.getAttribute("customer");
    if (customer == null) { response.sendRedirect("login.jsp"); return; }
    List<Bill> bills = (List<Bill>) request.getAttribute("bills");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Bill History - E-Bill Management</title>
    <link rel="stylesheet" href="css/webapp.css">
</head>
<body>
<nav class="topnav">
    <div class="topnav-brand"><span>⚡</span> E-Bill</div>
    <ul class="topnav-links">
        <li><a href="home">Home</a></li>
        <li><a href="pay-bill">Pay Bill</a></li>
        <li><a href="bill-history" class="active">Bill History</a></li>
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
        <h2>Bill History</h2>
        <p>Electricity usage history for the past 5 months (US004)</p>
    </div>

    <div class="glass-card">
    <% if (bills == null || bills.isEmpty()) { %>
        <div style="text-align:center;padding:40px;">
            <div style="font-size:48px;margin-bottom:16px;">📊</div>
            <h3>No bill history available</h3>
            <p style="color:var(--text-muted);">No bills found for the past 5 months.</p>
        </div>
    <% } else { %>
        <p style="color:var(--text-secondary);margin-bottom:16px;">Showing <strong style="color:var(--text-primary);"><%= bills.size() %></strong> bill(s) for the past 5 months</p>
        <div class="table-container">
            <table>
                <thead>
                    <tr>
                        <th>Bill ID</th><th>Bill #</th><th>Bill Date</th><th>Due Date</th>
                        <th>Units Consumed</th><th>Due Amount</th><th>Payable Amount</th><th>Status</th>
                    </tr>
                </thead>
                <tbody>
                <% for (Bill b : bills) { %>
                    <tr>
                        <td><%= b.getBillId() %></td>
                        <td><%= b.getBillNumber() %></td>
                        <td><%= b.getBillDate() %></td>
                        <td><%= b.getDueDate() %></td>
                        <td><%= b.getUnitsConsumed() %> kWh</td>
                        <td>₹<%= b.getDueAmount() %></td>
                        <td>₹<%= b.getPayableAmount() %></td>
                        <td><span class="badge badge-<%= b.getStatus().toLowerCase() %>"><%= b.getStatus() %></span></td>
                    </tr>
                <% } %>
                </tbody>
            </table>
        </div>
    <% } %>
    </div>
</div>
</body>
</html>
