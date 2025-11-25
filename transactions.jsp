<%@ page import="java.util.List,com.onlinebank.model.Transaction" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Transactions - OnlineBank</title>
    <link rel="stylesheet" href="css/style.css">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body>
    <div class="container dashboard-container">
        <h2> Transaction History</h2>
        
        <c:choose>
            <c:when test="${empty transactions}">
                <div style="text-align: center; padding: 40px; color: #666;">
                    <p>No transactions yet.</p>
                    <p><a href="dashboard.jsp" style="color: #667eea;">Go to Dashboard</a></p>
                </div>
            </c:when>
            <c:otherwise>
                <div style="overflow-x: auto;">
                    <table>
                        <thead>
                            <tr>
                                <th>Date</th>
                                <th>Type</th>
                                <th>Amount</th>
                                <th>Description</th>
                                <th>Balance After</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="t" items="${transactions}">
                                <tr>
                                    <td>
                                        <fmt:formatDate value="${t.createdAt}" 
                                                       pattern="MMM dd, yyyy HH:mm"/>
                                    </td>
                                    <td>
                                        <span class="${t.type == 'CREDIT' ? 'credit' : 'debit'}">
                                            <c:out value="${t.type}"/>
                                        </span>
                                    </td>
                                    <td>
                                        <span class="${t.type == 'CREDIT' ? 'credit' : 'debit'}">
                                            ${t.type == 'CREDIT' ? '+' : '-'}$<fmt:formatNumber 
                                                value="${t.amount}" pattern="#,##0.00"/>
                                        </span>
                                    </td>
                                    <td><c:out value="${t.description}"/></td>
                                    <td>
                                        $<fmt:formatNumber value="${t.balanceAfter}" 
                                                          pattern="#,##0.00"/>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
        
        <div class="text-center" style="margin-top: 30px;">
            <p><a href="dashboard.jsp">← Back to Dashboard</a></p>
        </div>
    </div>
</body>
</html>