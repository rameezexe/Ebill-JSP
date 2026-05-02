<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.ebill.model.Customer, com.ebill.model.Bill, java.util.List" %>
<%
    Customer customer = (Customer) session.getAttribute("customer");
    if (customer == null) { response.sendRedirect("login.jsp"); return; }
    List<Bill> unpaidBills = (List<Bill>) request.getAttribute("unpaidBills");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Pay Bill - E-Bill Management</title>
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
        <h2>Pay Bill</h2>
        <p>Select bills to pay (US002)</p>
    </div>

    <% if (request.getAttribute("error") != null) { %>
        <div class="alert alert-error"><%= request.getAttribute("error") %></div>
    <% } %>

    <div class="glass-card">
    <% if (unpaidBills == null || unpaidBills.isEmpty()) { %>
        <div style="text-align:center;padding:40px;">
            <div style="font-size:48px;margin-bottom:16px;">✅</div>
            <h3>No unpaid bills</h3>
            <p style="color:var(--text-muted);">All your bills are paid!</p>
        </div>
    <% } else { %>
        <form action="pay-bill" method="post">
            <div class="table-container">
                <table>
                    <thead>
                        <tr>
                            <th>Select</th><th>Bill ID</th><th>Bill #</th><th>Bill Date</th>
                            <th>Due Date</th><th>Units</th><th>Due Amount</th><th>Payable</th>
                        </tr>
                    </thead>
                    <tbody>
                    <% for (Bill b : unpaidBills) { %>
                        <tr>
                            <td><input type="checkbox" name="selectedBills" value="<%= b.getBillId() %>" class="bill-cb" data-amount="<%= b.getPayableAmount() %>" onchange="updateTotal()"></td>
                            <td><%= b.getBillId() %></td>
                            <td><%= b.getBillNumber() %></td>
                            <td><%= b.getBillDate() %></td>
                            <td><%= b.getDueDate() %></td>
                            <td><%= b.getUnitsConsumed() %></td>
                            <td>₹<%= b.getDueAmount() %></td>
                            <td>₹<%= b.getPayableAmount() %></td>
                        </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
            <div style="display:flex;justify-content:space-between;align-items:center;margin-top:24px;padding-top:20px;border-top:1px solid var(--border-glass);">
                <div style="font-size:18px;">
                    Total: <strong style="color:var(--accent-cyan);font-size:22px;" id="totalAmount">₹0.00</strong>
                </div>
                <button type="submit" class="btn btn-primary" id="proceedBtn" disabled>Proceed to Pay →</button>
            </div>
        </form>
    <% } %>
    </div>
</div>
<script>
function updateTotal() {
    var cbs = document.querySelectorAll('.bill-cb:checked');
    var total = 0;
    cbs.forEach(function(cb) { total += parseFloat(cb.dataset.amount); });
    document.getElementById('totalAmount').textContent = '₹' + total.toFixed(2);
    document.getElementById('proceedBtn').disabled = cbs.length === 0;
}
</script>
</body>
</html>
