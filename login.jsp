<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Login - OnlineBank</title>
    <link rel="stylesheet" href="css/style.css">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body>
    <div class="container">
        <h2>🏦 OnlineBank</h2>
        <h3 style="text-align: center; color: #666; margin-bottom: 30px;">Login to Your Account</h3>
        
        <c:if test="${not empty error}">
            <div class="error">
                <c:out value="${error}"/>
            </div>
        </c:if>
        
        <c:if test="${not empty msg}">
            <div class="success">
                <c:out value="${msg}"/>
            </div>
        </c:if>
        
        <form method="post" action="login">
            <div class="form-group">
                <label for="username">Username</label>
                <input type="text" id="username" name="username" required 
                       pattern="[a-zA-Z0-9_]{3,50}" 
                       title="3-50 alphanumeric characters"
                       autocomplete="username"/>
            </div>
            
            <div class="form-group">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" required
                       autocomplete="current-password"/>
            </div>
            
            <button type="submit">Login</button>
        </form>
        
        <div class="text-center">
            <p>Don't have an account? <a href="register.jsp">Register here</a></p>
        </div>
        
        <div style="margin-top: 30px; padding: 15px; background: #f0f0f0; border-radius: 8px;">
            <p style="font-size: 14px; color: #666; text-align: center;">
                <strong>Demo Account:</strong><br>
                Username: <code>admin</code><br>
                Password: <code>Admin@123</code>
            </p>
        </div>
    </div>
</body>
</html>