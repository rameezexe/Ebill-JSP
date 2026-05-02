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
    <title>Register Complaint - E-Bill Management</title>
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
    <div class="page-header">
        <h2>Register Complaint / Service</h2>
        <p>Submit a new complaint or service request (US005)</p>
    </div>

    <% if (request.getAttribute("error") != null) { %>
        <div class="alert alert-error"><%= request.getAttribute("error") %></div>
    <% } %>

    <div class="glass-card">
        <form action="register-complaint" method="post">
            <div class="form-grid">
                <div class="form-group">
                    <label>Complaint/Service Type</label>
                    <select name="complaintType" id="compType" required onchange="updateCategories()">
                        <option value="">Select Type</option>
                        <option value="Billing Related">Billing Related</option>
                        <option value="Voltage Related">Voltage Related</option>
                        <option value="Frequent Disruption">Frequent Disruption</option>
                        <option value="Street Light Related">Street Light Related</option>
                        <option value="Pole Related">Pole Related</option>
                        <option value="Other">Other</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>Category</label>
                    <select name="category" id="compCategory" required>
                        <option value="">Select Category</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>Contact Person</label>
                    <input type="text" name="contactPerson" value="<%= customer.getCustomerName() %>">
                </div>
                <div class="form-group">
                    <label>Landmark</label>
                    <input type="text" name="landmark" placeholder="Nearby Landmark">
                </div>
                <div class="form-group">
                    <label>Consumer No</label>
                    <input type="text" name="consumerNo" value="<%= customer.getConsumerId() %>" readonly maxlength="13">
                </div>
                <div class="form-group">
                    <label>Mobile Number</label>
                    <input type="text" name="mobileNumber" placeholder="10-digit mobile" maxlength="10" pattern="\d{10}" required>
                </div>
                <div class="form-group full-width">
                    <label>Problem Description</label>
                    <textarea name="problem" placeholder="Describe the problem in detail..." required></textarea>
                </div>
                <div class="form-group full-width">
                    <label>Address</label>
                    <textarea name="address" placeholder="Full address" required style="min-height:60px;"></textarea>
                </div>
            </div>
            <div class="form-actions">
                <button type="reset" class="btn btn-secondary">Cancel</button>
                <button type="submit" class="btn btn-primary">📝 Submit Complaint</button>
            </div>
        </form>
    </div>
</div>
<script>
var categories = {
    'Billing Related': ['Wrong Bill', 'Excess Charge', 'Payment Not Reflected', 'Duplicate Bill'],
    'Voltage Related': ['Low Voltage', 'High Voltage', 'Voltage Fluctuation'],
    'Frequent Disruption': ['Daily Outage', 'Scheduled Maintenance', 'Unscheduled Outage'],
    'Street Light Related': ['Not Working', 'Flickering', 'New Installation'],
    'Pole Related': ['Damaged Pole', 'Leaning Pole', 'Wire Hanging'],
    'Other': ['General Inquiry', 'Feedback', 'Other']
};
function updateCategories() {
    var type = document.getElementById('compType').value;
    var sel = document.getElementById('compCategory');
    sel.innerHTML = '<option value="">Select Category</option>';
    if (categories[type]) {
        categories[type].forEach(function(c) {
            sel.innerHTML += '<option value="' + c + '">' + c + '</option>';
        });
    }
}
</script>
</body>
</html>
