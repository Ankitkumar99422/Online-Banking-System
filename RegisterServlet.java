package com.onlinebank.servlet;

import com.onlinebank.dao.BankDAO;
import com.onlinebank.dao.BankDAOImpl;
import com.onlinebank.model.User;
import com.onlinebank.model.Account;
import com.onlinebank.util.PasswordUtil;
import com.onlinebank.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(RegisterServlet.class);

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            String username = req.getParameter("username");
            String password = req.getParameter("password");
            String fullName = req.getParameter("fullName");

            if (!ValidationUtil.isValidUsername(username)) {
                req.setAttribute("error", "Invalid username (3-50 alphanumeric characters)");
                req.getRequestDispatcher("register.jsp").forward(req, resp);
                return;
            }

            if (!PasswordUtil.isStrongPassword(password)) {
                req.setAttribute("error", "Password must be at least 8 characters with uppercase, lowercase, digit, and special character");
                req.getRequestDispatcher("register.jsp").forward(req, resp);
                return;
            }

            if (!ValidationUtil.isValidFullName(fullName)) {
                req.setAttribute("error", "Invalid full name (2-100 letters and spaces only)");
                req.getRequestDispatcher("register.jsp").forward(req, resp);
                return;
            }

            User u = new User();
            u.setUsername(username);
            u.setPassword(password);
            u.setFullName(fullName);

            BankDAO dao = new BankDAOImpl();
            int userId = dao.registerUser(u);

            if (userId > 0) {
                Account acc = dao.createAccount(userId);
                req.setAttribute("msg", "Registration successful! Your account number is: " + acc.getAccNo());
                logger.info("User registered: username={}, acc_no={}", username, acc.getAccNo());
                req.getRequestDispatcher("login.jsp").forward(req, resp);
            } else {
                req.setAttribute("error", "Registration failed. Username may already exist.");
                req.getRequestDispatcher("register.jsp").forward(req, resp);
            }
        } catch (Exception e) {
            logger.error("Registration error", e);
            req.setAttribute("error", "Registration failed: " + e.getMessage());
            req.getRequestDispatcher("register.jsp").forward(req, resp);
        }
    }
}