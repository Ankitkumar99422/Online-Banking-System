<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Transfer - OnlineBank</title>
    <link rel="stylesheet" href="css/style.css">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body>
    <div class="container">
        <h2>🔄 Transfer Funds</h2>
        
        <c:if test="${not empty error}">
            <div class="error">
                <c:out value="${error}"/>
            </div>
        </c:if>
        
        <form method="post" action="transfer">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
            
            <div class="form-group">
                <label for="toAcc">To Account Number</label>
                <input type="number" id="toAcc" name="toAcc" required
                       placeholder="Enter destination account number"/>
            </div>
            
            <div class="form-group">
                <label for="amount">Amount ($)</label>
                <input type="number" id="amount" name="amount" 
                       min="0.01" max="50000" step="0.01" 
                       required placeholder="0.00"/>
                <small style="color: #666; font-size: 12px;">
                    Maximum: $50,000.00 per transaction
                </small>
            </div>
            
            <div class="form-group">
                <label for="desc">Description (Optional)</label>
                <input type="text" id="desc" name="desc" 
                       maxlength="255" placeholder="e.g., Rent payment"/>
            </div>
            
            <button type="submit">Transfer</button>
        </form>
        
        <div class="text-center">
            <p><a href="dashboard.jsp">← Back to Dashboard</a></p>
        </div>
    </div>
</body>
</html>