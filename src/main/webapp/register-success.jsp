<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Registration Successful - E-Bill Management</title>
    <link rel="stylesheet" href="css/webapp.css">
</head>
<body>
<div class="login-wrapper">
    <div class="bg-orb"></div>
    <div class="bg-orb"></div>
    <div class="login-card" style="width:500px;">
        <div class="success-container">
            <div class="success-icon">✅</div>
            <div class="success-msg" style="color:#10b981;font-size:22px;">Consumer Registration successful.</div>
            <div class="success-details">
                <div class="detail-row">
                    <span class="label">Customer ID</span>
                    <span class="value"><%= request.getAttribute("customerId") %></span>
                </div>
                <div class="detail-row">
                    <span class="label">Customer Name</span>
                    <span class="value"><%= request.getAttribute("customerName") %></span>
                </div>
                <div class="detail-row">
                    <span class="label">Email</span>
                    <span class="value"><%= request.getAttribute("email") %></span>
                </div>
            </div>
            <div class="form-actions" style="justify-content:center;margin-top:32px;">
                <a href="login.jsp" class="btn btn-primary">🔐 Go to Login</a>
            </div>
        </div>
    </div>
</div>
</body>
</html>
