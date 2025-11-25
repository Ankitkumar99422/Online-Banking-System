package com.onlinebank.servlet;

import com.onlinebank.dao.BankDAO;
import com.onlinebank.dao.BankDAOImpl;
import com.onlinebank.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/deposit")
public class DepositServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(DepositServlet.class);

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            HttpSession s = req.getSession(false);
            if (s == null || s.getAttribute("accNo") == null) {
                resp.sendRedirect("login.jsp");
                return;
            }

            int accNo = (int) s.getAttribute("accNo");
            double amount;

            try {
                amount = Double.parseDouble(req.getParameter("amount"));
            } catch (NumberFormatException e) {
                req.setAttribute("error", "Invalid amount format");
                req.getRequestDispatcher("deposit.jsp").forward(req, resp);
                return;
            }

            if (!ValidationUtil.isValidAmount(amount)) {
                req.setAttribute("error", "Amount must be between $0.01 and $50,000.00");
                req.getRequestDispatcher("deposit.jsp").forward(req, resp);
                return;
            }

            BankDAO dao = new BankDAOImpl();
            boolean ok = dao.deposit(accNo, amount);

            if (ok) {
                logger.info("Deposit successful: acc_no={}, amount={}", accNo, amount);
                resp.sendRedirect("dashboard.jsp?success=Deposit successful");
            } else {
                req.setAttribute("error", "Deposit failed");
                req.getRequestDispatcher("deposit.jsp").forward(req, resp);
            }
        } catch (Exception e) {
            logger.error("Deposit error", e);
            req.setAttribute("error", "Deposit failed: " + e.getMessage());
            req.getRequestDispatcher("deposit.jsp").forward(req, resp);
        }
    }
}