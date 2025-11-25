package com.onlinebank.dao;

import com.onlinebank.model.*;
import com.onlinebank.util.DBConnection;
import com.onlinebank.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BankDAOImpl implements BankDAO {

    private static final Logger logger = LoggerFactory.getLogger(BankDAOImpl.class);

    @Override
    public int registerUser(User u) throws Exception {
        String sql = "INSERT INTO users(username, password, full_name) VALUES (?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, u.getUsername());
            ps.setString(2, PasswordUtil.hashPassword(u.getPassword()));
            ps.setString(3, u.getFullName());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        int userId = rs.getInt(1);
                        logger.info("User registered successfully: {}", u.getUsername());
                        return userId;
                    }
                }
            }
            return -1;
        } catch (SQLException e) {
            logger.error("Error registering user: {}", u.getUsername(), e);
            throw new Exception("Registration failed: " + e.getMessage());
        }
    }

    @Override
    public int loginUser(String username, String password) throws Exception {
        String sql = "SELECT id, password, account_locked, failed_login_attempts " +
                "FROM users WHERE username=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    boolean locked = rs.getBoolean("account_locked");
                    if (locked) {
                        logger.warn("Login attempt on locked account: {}", username);
                        throw new Exception("Account is locked. Contact administrator.");
                    }

                    String hashedPassword = rs.getString("password");
                    if (PasswordUtil.verifyPassword(password, hashedPassword)) {
                        int userId = rs.getInt("id");
                        resetFailedAttempts(username);
                        logger.info("User logged in successfully: {}", username);
                        return userId;
                    } else {
                        incrementFailedAttempts(username);
                        logger.warn("Failed login attempt for user: {}", username);
                        throw new Exception("Invalid credentials");
                    }
                }
                logger.warn("Login attempt for non-existent user: {}", username);
                throw new Exception("Invalid credentials");
            }
        } catch (SQLException e) {
            logger.error("Error during login for user: {}", username, e);
            throw new Exception("Login failed: " + e.getMessage());
        }
    }

    @Override
    public void incrementFailedAttempts(String username) throws Exception {
        String sql = "UPDATE users SET failed_login_attempts = failed_login_attempts + 1, " +
                "account_locked = CASE WHEN failed_login_attempts >= 4 THEN TRUE ELSE FALSE END " +
                "WHERE username=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.executeUpdate();
        }
    }

    @Override
    public void resetFailedAttempts(String username) throws Exception {
        String sql = "UPDATE users SET failed_login_attempts = 0, account_locked = FALSE " +
                "WHERE username=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.executeUpdate();
        }
    }

    @Override
    public Account createAccount(int userId) throws Exception {
        String sql = "INSERT INTO accounts(user_id, balance) VALUES (?, 0)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, userId);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    Account a = new Account();
                    a.setAccNo(rs.getInt(1));
                    a.setUserId(userId);
                    a.setBalance(BigDecimal.ZERO);
                    logger.info("Account created for user ID: {}, acc_no: {}", userId, a.getAccNo());
                    return a;
                }
            }
            return null;
        } catch (SQLException e) {
            logger.error("Error creating account for user ID: {}", userId, e);
            throw new Exception("Account creation failed: " + e.getMessage());
        }
    }

    @Override
    public Account getAccountByUserId(int userId) throws Exception {
        String sql = "SELECT * FROM accounts WHERE user_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Account a = new Account();
                    a.setAccNo(rs.getInt("acc_no"));
                    a.setUserId(rs.getInt("user_id"));
                    a.setBalance(rs.getBigDecimal("balance"));
                    a.setCreatedAt(rs.getTimestamp("created_at"));
                    return a;
                }
            }
            return null;
        } catch (SQLException e) {
            logger.error("Error fetching account for user ID: {}", userId, e);
            throw new Exception("Error fetching account: " + e.getMessage());
        }
    }

    @Override
    public Account getAccountByAccNo(int accNo) throws Exception {
        String sql = "SELECT * FROM accounts WHERE acc_no=? FOR UPDATE";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, accNo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Account a = new Account();
                    a.setAccNo(rs.getInt("acc_no"));
                    a.setUserId(rs.getInt("user_id"));
                    a.setBalance(rs.getBigDecimal("balance"));
                    a.setCreatedAt(rs.getTimestamp("created_at"));
                    return a;
                }
            }
            return null;
        } catch (SQLException e) {
            logger.error("Error fetching account by acc_no: {}", accNo, e);
            throw new Exception("Error fetching account: " + e.getMessage());
        }
    }

    @Override
    public boolean deposit(int accNo, double amount) throws Exception {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            BigDecimal depositAmount = BigDecimal.valueOf(amount);

            String updateSql = "UPDATE accounts SET balance = balance + ? WHERE acc_no=?";
            try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                ps.setBigDecimal(1, depositAmount);
                ps.setInt(2, accNo);
                int updated = ps.executeUpdate();

                if (updated == 0) {
                    con.rollback();
                    return false;
                }
            }

            // Get updated balance
            BigDecimal newBalance = null;
            String balanceSql = "SELECT balance FROM accounts WHERE acc_no=?";
            try (PreparedStatement ps = con.prepareStatement(balanceSql)) {
                ps.setInt(1, accNo);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        newBalance = rs.getBigDecimal("balance");
                    }
                }
            }

            String transSql = "INSERT INTO transactions(acc_no, type, amount, description, balance_after) " +
                    "VALUES (?,?,?,?,?)";
            try (PreparedStatement pt = con.prepareStatement(transSql)) {
                pt.setInt(1, accNo);
                pt.setString(2, "CREDIT");
                pt.setBigDecimal(3, depositAmount);
                pt.setString(4, "Deposit");
                pt.setBigDecimal(5, newBalance);
                pt.executeUpdate();
            }

            con.commit();
            logger.info("Deposit successful: acc_no={}, amount={}", accNo, amount);
            return true;

        } catch (SQLException e) {
            if (con != null) {
                try { con.rollback(); } catch (SQLException ex) {}
            }
            logger.error("Error during deposit: acc_no={}, amount={}", accNo, amount, e);
            throw new Exception("Deposit failed: " + e.getMessage());
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException e) {}
            }
        }
    }

    @Override
    public boolean withdraw(int accNo, double amount) throws Exception {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            BigDecimal withdrawAmount = BigDecimal.valueOf(amount);

            // Check balance with row lock
            String checkSql = "SELECT balance FROM accounts WHERE acc_no=? FOR UPDATE";
            BigDecimal currentBalance;
            try (PreparedStatement ps = con.prepareStatement(checkSql)) {
                ps.setInt(1, accNo);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        return false;
                    }
                    currentBalance = rs.getBigDecimal("balance");
                }
            }

            if (currentBalance.compareTo(withdrawAmount) < 0) {
                con.rollback();
                logger.warn("Insufficient funds: acc_no={}, balance={}, withdraw={}",
                        accNo, currentBalance, amount);
                return false;
            }

            String updateSql = "UPDATE accounts SET balance = balance - ? WHERE acc_no=?";
            try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                ps.setBigDecimal(1, withdrawAmount);
                ps.setInt(2, accNo);
                ps.executeUpdate();
            }

            BigDecimal newBalance = currentBalance.subtract(withdrawAmount);

            String transSql = "INSERT INTO transactions(acc_no, type, amount, description, balance_after) " +
                    "VALUES (?,?,?,?,?)";
            try (PreparedStatement pt = con.prepareStatement(transSql)) {
                pt.setInt(1, accNo);
                pt.setString(2, "DEBIT");
                pt.setBigDecimal(3, withdrawAmount);
                pt.setString(4, "Withdrawal");
                pt.setBigDecimal(5, newBalance);
                pt.executeUpdate();
            }

            con.commit();
            logger.info("Withdrawal successful: acc_no={}, amount={}", accNo, amount);
            return true;

        } catch (SQLException e) {
            if (con != null) {
                try { con.rollback(); } catch (SQLException ex) {}
            }
            logger.error("Error during withdrawal: acc_no={}, amount={}", accNo, amount, e);
            throw new Exception("Withdrawal failed: " + e.getMessage());
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException e) {}
            }
        }
    }

    @Override
    public boolean transfer(int fromAcc, int toAcc, double amount, String desc) throws Exception {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            BigDecimal transferAmount = BigDecimal.valueOf(amount);

            // Lock and check both accounts
            String checkSql = "SELECT balance FROM accounts WHERE acc_no=? FOR UPDATE";
            BigDecimal fromBalance, toBalance;

            try (PreparedStatement ps = con.prepareStatement(checkSql)) {
                ps.setInt(1, fromAcc);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        logger.warn("Transfer failed: source account not found: {}", fromAcc);
                        return false;
                    }
                    fromBalance = rs.getBigDecimal("balance");
                }
            }

            try (PreparedStatement ps = con.prepareStatement(checkSql)) {
                ps.setInt(1, toAcc);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        logger.warn("Transfer failed: destination account not found: {}", toAcc);
                        return false;
                    }
                    toBalance = rs.getBigDecimal("balance");
                }
            }

            if (fromBalance.compareTo(transferAmount) < 0) {
                con.rollback();
                logger.warn("Transfer failed: insufficient funds: acc_no={}, balance={}, transfer={}",
                        fromAcc, fromBalance, amount);
                return false;
            }

            // Debit from source
            String debitSql = "UPDATE accounts SET balance = balance - ? WHERE acc_no=?";
            try (PreparedStatement ps = con.prepareStatement(debitSql)) {
                ps.setBigDecimal(1, transferAmount);
                ps.setInt(2, fromAcc);
                ps.executeUpdate();
            }

            // Credit to destination
            String creditSql = "UPDATE accounts SET balance = balance + ? WHERE acc_no=?";
            try (PreparedStatement ps = con.prepareStatement(creditSql)) {
                ps.setBigDecimal(1, transferAmount);
                ps.setInt(2, toAcc);
                ps.executeUpdate();
            }

            BigDecimal fromBalanceAfter = fromBalance.subtract(transferAmount);
            BigDecimal toBalanceAfter = toBalance.add(transferAmount);

            String description = (desc != null && !desc.trim().isEmpty())
                    ? desc : "Transfer";

            // Record debit transaction
            String transSql = "INSERT INTO transactions(acc_no, type, amount, description, balance_after) " +
                    "VALUES (?,?,?,?,?)";
            try (PreparedStatement pt = con.prepareStatement(transSql)) {
                pt.setInt(1, fromAcc);
                pt.setString(2, "DEBIT");
                pt.setBigDecimal(3, transferAmount);
                pt.setString(4, description + " to Acc#" + toAcc);
                pt.setBigDecimal(5, fromBalanceAfter);
                pt.executeUpdate();
            }

            // Record credit transaction
            try (PreparedStatement pt = con.prepareStatement(transSql)) {
                pt.setInt(1, toAcc);
                pt.setString(2, "CREDIT");
                pt.setBigDecimal(3, transferAmount);
                pt.setString(4, description + " from Acc#" + fromAcc);
                pt.setBigDecimal(5, toBalanceAfter);
                pt.executeUpdate();
            }

            con.commit();
            logger.info("Transfer successful: from={}, to={}, amount={}", fromAcc, toAcc, amount);
            return true;

        } catch (SQLException e) {
            if (con != null) {
                try { con.rollback(); } catch (SQLException ex) {}
            }
            logger.error("Error during transfer: from={}, to={}, amount={}", fromAcc, toAcc, amount, e);
            throw new Exception("Transfer failed: " + e.getMessage());
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException e) {}
            }
        }
    }

    @Override
    public List getTransactions(int accNo) throws Exception {
        String sql = "SELECT * FROM transactions WHERE acc_no=? ORDER BY created_at DESC LIMIT 50";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, accNo);

            try (ResultSet rs = ps.executeQuery()) {
                List list = new ArrayList<>();
                while (rs.next()) {
                    Transaction t = new Transaction();
                    t.setId(rs.getInt("id"));
                    t.setAccNo(rs.getInt("acc_no"));
                    t.setType(rs.getString("type"));
                    t.setAmount(rs.getBigDecimal("amount"));
                    t.setDescription(rs.getString("description"));
                    t.setBalanceAfter(rs.getBigDecimal("balance_after"));
                    t.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(t);
                }
                return list;
            }
        } catch (SQLException e) {
            logger.error("Error fetching transactions for acc_no: {}", accNo, e);
            throw new Exception("Error fetching transactions: " + e.getMessage());
        }
    }
}