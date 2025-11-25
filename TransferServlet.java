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

@WebServlet("/transfer")
public class TransferServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(TransferServlet.class);

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            HttpSession s = req.getSession(false);
            if (s == null || s.getAttribute("accNo") == null) {
                resp.sendRedirect("login.jsp");
                return;
            }

            int fromAcc = (int) s.getAttribute("accNo");
            int toAcc;
            double amount;

            try {
                toAcc = Integer.parseInt(req.getParameter("toAcc"));
                amount = Double.parseDouble(req.getParameter("amount"));
            } catch (NumberFormatException e) {
                req.setAttribute("error", "Invalid account number or amount format");
                req.getRequestDispatcher("transfer.jsp").forward(req, resp);
                return;
            }

            if (fromAcc == toAcc) {
                req.setAttribute("error", "Cannot transfer to the same account");
                req.getRequestDispatcher("transfer.jsp").forward(req, resp);
                return;
            }

            if (!ValidationUtil.isValidAmount(amount)) {
                req.setAttribute("error", "Amount must be between $0.01 and $50,000.00");
                req.getRequestDispatcher("transfer.jsp").forward(req, resp);
                return;
            }

            String desc = req.getParameter("desc");
            if (desc != null) {
                desc = ValidationUtil.sanitize(desc);
            }

            BankDAO dao = new BankDAOImpl();
            boolean ok = dao.transfer(fromAcc, toAcc, amount, desc);

            if (ok) {
                logger.info("Transfer successful: from={}, to={}, amount={}", fromAcc, toAcc, amount);
                resp.sendRedirect("dashboard.jsp?success=Transfer successful");
            } else {
                req.setAttribute("error", "Transfer failed (insufficient funds or invalid destination?)");
                req.getRequestDispatcher("transfer.jsp").forward(req, resp);
            }
        } catch (Exception e) {
            logger.error("Transfer error", e);
            req.setAttribute("error", "Transfer failed: " + e.getMessage());
            req.getRequestDispatcher("transfer.jsp").forward(req, resp);
        }
    }
}