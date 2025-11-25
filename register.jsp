<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Register - OnlineBank</title>
    <link rel="stylesheet" href="css/style.css">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body>
    <div class="container">
        <h2>Create Your Account</h2>
        
        <c:if test="${not empty error}">
            <div class="error">
                <c:out value="${error}"/>
            </div>
        </c:if>
        
        <form method="post" action="register">
            <div class="form-group">
                <label for="fullName">Full Name</label>
                <input type="text" id="fullName" name="fullName" required
                       pattern="[a-zA-Z ]{2,100}"
                       title="2-100 letters and spaces only"/>
            </div>
            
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
                       minlength="8"
                       title="Min 8 chars with uppercase, lowercase, digit, and special char"
                       autocomplete="new-password"/>
                <small style="color: #666; font-size: 12px;">
                    Must contain: uppercase, lowercase, number, and special character
                </small>
            </div>
            
            <button type="submit">Register</button>
        </form>
        
        <div class="text-center">
            <p>Already have an account? <a href="login.jsp">Login here</a></p>
        </div>
    </div>
</body>
</html>