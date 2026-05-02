<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - E-Bill Management</title>
    <link rel="stylesheet" href="css/webapp.css">
</head>
<body>
<div class="login-wrapper">
    <div class="bg-orb"></div>
    <div class="bg-orb"></div>
    <div class="login-card">
        <h1>⚡ E-Bill</h1>
        <p class="subtitle">Electricity Bill Management System</p>

        <div class="tab-group">
            <button class="tab active" onclick="switchTab('customer')" id="tab-customer">Customer</button>
            <button class="tab" onclick="switchTab('rep')" id="tab-rep">Service Rep</button>
        </div>

        <% if (request.getAttribute("error") != null) { %>
            <div class="alert alert-error"><%= request.getAttribute("error") %></div>
        <% } %>

        <form action="login" method="post" id="loginForm">
            <input type="hidden" name="role" id="loginRole" value="customer">
            <div class="form-group">
                <label for="userId">User ID</label>
                <input type="text" id="userId" name="userId" placeholder="Enter your User ID" required>
            </div>
            <div class="form-group">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" placeholder="Enter your Password" required>
            </div>
            <button type="submit" class="btn btn-primary">🔐 Login</button>
        </form>

        <div class="footer-link">
            New customer? <a href="register.jsp">Register here</a>
        </div>
    </div>
</div>
<script>
function switchTab(role) {
    document.getElementById('loginRole').value = role;
    document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
    document.getElementById('tab-' + role).classList.add('active');
}
<% if ("rep".equals(request.getAttribute("role"))) { %>
    switchTab('rep');
<% } %>
</script>
</body>
</html>
