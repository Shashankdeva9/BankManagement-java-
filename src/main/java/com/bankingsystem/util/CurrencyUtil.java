package com.bankingsystem.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utility class for currency formatting (Indian Rupee)
 */
public class CurrencyUtil {
    private static final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
    
    /**
     * Format a BigDecimal amount as currency (Indian Rupee)
     * @param amount Amount to format
     * @return Formatted currency string (₹)
     */
    public static String formatCurrency(BigDecimal amount) {
        if (amount == null) {
            return currencyFormat.format(0);
        }
        return currencyFormat.format(amount);
    }
    
    /**
     * Parse a currency string to BigDecimal
     * @param currencyString Currency string
     * @return BigDecimal value
     */
    public static BigDecimal parseCurrency(String currencyString) {
        if (currencyString == null || currencyString.isEmpty()) {
            return BigDecimal.ZERO;
        }
        // Remove currency symbols and parse
        String cleanString = currencyString.replaceAll("[^0-9.]", "");
        return new BigDecimal(cleanString);
    }
}
