<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Withdraw - OnlineBank</title>
    <link rel="stylesheet" href="css/style.css">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body>
    <div class="container">
        <h2> Withdraw Funds</h2>
        
        <c:if test="${not empty error}">
            <div class="error">
                <c:out value="${error}"/>
            </div>
        </c:if>
        
        <form method="post" action="withdraw">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
            
            <div class="form-group">
                <label for="amount">Amount ($)</label>
                <input type="number" id="amount" name="amount" 
                       min="0.01" max="50000" step="0.01" 
                       required placeholder="0.00"/>
                <small style="color: #666; font-size: 12px;">
                    Maximum: $50,000.00 per transaction
                </small>
            </div>
            
            <button type="submit">Withdraw</button>
        </form>
        
        <div class="text-center">
            <p><a href="dashboard.jsp">← Back to Dashboard</a></p>
        </div>
    </div>
</body>
</html>