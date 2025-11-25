package com.onlinebank.util;

public class ValidationUtil {

    private static final double MIN_AMOUNT = 0.01;
    private static final double MAX_AMOUNT = 50000.00;

    /**
     * Validate transaction amount
     */
    public static boolean isValidAmount(double amount) {
        return amount >= MIN_AMOUNT && amount <= MAX_AMOUNT;
    }

    /**
     * Validate username format
     */
    public static boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        // 3-50 characters, alphanumeric and underscore only
        return username.matches("^[a-zA-Z0-9_]{3,50}$");
    }

    /**
     * Validate full name
     */
    public static boolean isValidFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return false;
        }
        // 2-100 characters, letters and spaces only
        return fullName.matches("^[a-zA-Z ]{2,100}$");
    }

    /**
     * Sanitize string input (prevent XSS)
     */
    public static String sanitize(String input) {
        if (input == null) return null;
        return input.replace("", ">")
                   .replace("\"", """)
                   .replace("'", "'")
                   .replace("/", "/");
    }
}