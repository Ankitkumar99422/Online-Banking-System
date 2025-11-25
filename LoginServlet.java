package com.onlinebank.servlet;

import com.onlinebank.dao.BankDAO;
import com.onlinebank.dao.BankDAOImpl;
import com.onlinebank.model.Account;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(LoginServlet.class);

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            String username = req.getParameter("username");
            String password = req.getParameter("password");

            if (username == null || password == null ||
                    username.trim().isEmpty() || password.trim().isEmpty()) {
                req.setAttribute("error", "Username and password are required");
                req.getRequestDispatcher("login.jsp").forward(req, resp);
                return;
            }

            BankDAO dao = new BankDAOImpl();
            int userId = dao.loginUser(username, password);

            if (userId > 0) {
                HttpSession oldSession = req.getSession(false);
                if (oldSession != null) {
                    oldSession.invalidate();
                }

                HttpSession session = req.getSession(true);
                session.setAttribute("userId", userId);
                session.setAttribute("username", username);

                Account acc = dao.getAccountByUserId(userId);
                if (acc != null) {
                    session.setAttribute("accNo", acc.getAccNo());
                }

                session.setMaxInactiveInterval(30 * 60);

                logger.info("User logged in successfully: {}", username);
                resp.sendRedirect("dashboard.jsp");
            }
        } catch (Exception e) {
            logger.error("Login error", e);
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("login.jsp").forward(req, resp);
        }
    }
}