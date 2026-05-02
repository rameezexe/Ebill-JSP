<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Register - E-Bill Management</title>
    <link rel="stylesheet" href="css/webapp.css">
</head>
<body>
<div class="login-wrapper" style="align-items:flex-start;padding:40px 0;">
    <div class="bg-orb"></div>
    <div class="bg-orb"></div>
    <div class="login-card" style="width:640px;">
        <h1>⚡ Customer Registration</h1>
        <p class="subtitle">Register as a new customer (US001)</p>

        <% if (request.getAttribute("error") != null) { %>
            <div class="alert alert-error"><%= request.getAttribute("error") %></div>
        <% } %>

        <form action="register" method="post">
            <div class="form-grid">
                <div class="form-group">
                    <label>Bill Number</label>
                    <input type="text" name="billNumber" placeholder="5-digit Bill Number" maxlength="5" pattern="\d{5}" required>
                    <span class="input-hint">Last 5 digits of consumer bill</span>
                </div>
                <div class="form-group">
                    <label>Title</label>
                    <select name="title" required>
                        <option value="">Select Title</option>
                        <option value="Mr">Mr</option>
                        <option value="Mrs">Mrs</option>
                        <option value="Ms">Ms</option>
                        <option value="Dr">Dr</option>
                    </select>
                </div>
                <div class="form-group full-width">
                    <label>Customer Name</label>
                    <input type="text" name="customerName" placeholder="Full Name" maxlength="50" required>
                    <span class="input-hint">Maximum 50 characters</span>
                </div>
                <div class="form-group">
                    <label>Email</label>
                    <input type="email" name="email" placeholder="email@example.com" required>
                </div>
                <div class="form-group">
                    <label>Mobile Number</label>
                    <div class="phone-group">
                        <select name="countryCode">
                            <option value="+91">+91 IN</option>
                            <option value="+1">+1 US</option>
                            <option value="+44">+44 UK</option>
                            <option value="+61">+61 AU</option>
                            <option value="+81">+81 JP</option>
                            <option value="+86">+86 CN</option>
                            <option value="+49">+49 DE</option>
                            <option value="+33">+33 FR</option>
                        </select>
                        <input type="text" name="mobileNumber" placeholder="10-digit number" maxlength="10" pattern="\d{10}" required>
                    </div>
                </div>
                <div class="form-group">
                    <label>User ID</label>
                    <input type="text" name="userId" placeholder="Unique User ID" minlength="5" maxlength="20" required>
                    <span class="input-hint">Min 5, Max 20 characters</span>
                </div>
                <div class="form-group">
                    <label>Password</label>
                    <input type="password" name="password" id="regPwd" placeholder="Password" maxlength="30" required>
                    <span class="input-hint">Maximum 30 characters</span>
                </div>
                <div class="form-group">
                    <label>Confirm Password</label>
                    <input type="password" id="regConfirmPwd" placeholder="Confirm Password" maxlength="30" required>
                </div>
            </div>
            <div class="form-actions">
                <button type="reset" class="btn btn-secondary">Reset</button>
                <button type="submit" class="btn btn-primary" onclick="return validateReg()">⚡ Register</button>
            </div>
        </form>

        <div class="footer-link">
            Already registered? <a href="login.jsp">Login here</a>
        </div>
    </div>
</div>
<script>
function validateReg() {
    var p = document.getElementById('regPwd').value;
    var cp = document.getElementById('regConfirmPwd').value;
    if (p !== cp) { alert('Passwords do not match!'); return false; }
    return true;
}
</script>
</body>
</html>
