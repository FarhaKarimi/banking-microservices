package com.banking.account.util;

import java.security.SecureRandom;

/**
 * Utility class for generating unique account numbers
 */
public class AccountNumberGenerator {
    
    private static final SecureRandom random = new SecureRandom();
    private static final String PREFIX = "ACC";
    
    /**
     * Generates a unique account number with ACC prefix
     * Format: ACC + 8-digit random number
     * Example: ACC12345678
     */
    public static String generateAccountNumber() {
        return PREFIX + generateRandomDigits(8);
    }
    
    /**
     * Generates a unique account number with custom prefix
     */
    public static String generateAccountNumber(String prefix) {
        return prefix + generateRandomDigits(8);
    }
    
    /**
     * Generates a random number with specified number of digits
     */
    private static String generateRandomDigits(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
    
    /**
     * Validates if the account number format is correct
     * Format: 3-letter prefix + 8-digit number (minimum 11 characters)
     */
    public static boolean isValidAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.length() < 11) {
            return false;
        }
        
        // Check if prefix is alphabetic
        String prefix = accountNumber.substring(0, 3);
        if (!prefix.matches("[A-Za-z]+")) {
            return false;
        }
        
        // Check if rest is numeric
        String numberPart = accountNumber.substring(3);
        return numberPart.matches("\\d+");
    }
    
    /**
     * Extracts the prefix from account number
     */
    public static String extractPrefix(String accountNumber) {
        if (accountNumber != null && accountNumber.length() >= 3) {
            return accountNumber.substring(0, 3).toUpperCase();
        }
        return null;
    }
    
    /**
     * Extracts the number part from account number
     */
    public static String extractNumber(String accountNumber) {
        if (accountNumber != null && accountNumber.length() >= 3) {
            return accountNumber.substring(3);
        }
        return null;
    }
}