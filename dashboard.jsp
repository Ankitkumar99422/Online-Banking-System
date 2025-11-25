<%@ page import="com.onlinebank.dao.BankDAO,com.onlinebank.dao.BankDAOImpl,com.onlinebank.model.Account" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
    Integer userId = (Integer) session.getAttribute("userId");
    Integer accNo = (Integer) session.getAttribute("accNo");
    String username = (String) session.getAttribute("username");
    
    if (userId == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    
    BankDAO dao = new BankDAOImpl();
    Account acc = null;
    try {
        acc = dao.getAccountByAccNo(accNo);
    } catch(Exception e) {
        e.printStackTrace();
    }
    
    request.setAttribute("account", acc);
    request.setAttribute("username", username);
%>
<!DOCTYPE html>
<html>
<head>
    <title>Dashboard - OnlineBank</title>
    <link rel="stylesheet" href="css/style.css">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body>
    <div class="container dashboard-container">
        <h2>Welcome, <c:out value="${username}"/>! </h2>
        
        <c:if test="${not empty param.success}">
            <div class="success">
                <c:out value="${param.success}"/>
            </div>
        </c:if>
        
        <div class="info-box">
            <h3 style="margin-bottom: 15px; color: #333;">Account Information</h3>
            <p><strong>Account Number:</strong> 
                <c:out value="${account != null ? account.accNo : 'N/A'}"/>
            </p>
            <p><strong>Current Balance:</strong> 
                <span style="font-size: 24px; color: #667eea; font-weight: bold;">
                    $<fmt:formatNumber value="${account != null ? account.balance : 0}" 
                                      pattern="#,##0.00"/>
                </span>
            </p>
        </div>
        
        <h3 style="margin-bottom: 15px; color: #333;">Quick Actions</h3>
        <div class="nav-links">
            <a href="deposit.jsp"> Deposit</a>
            <a href="withdraw.jsp"> Withdraw</a>
            <a href="transfer.jsp">Transfer</a>
            <a href="transactions">  Transactions</a>
        </div>
        
        <form method="post" action="logout" style="margin-top: 30px;">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
            <button type="submit" style="background: #e74c3c;">Logout</button>
        </form>
    </div>
</body>
</html>