package com.cashlessoffline.core;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Money is always stored as an integer number of CENTS (12.50 EUR = 1250).
 * Using integers avoids rounding errors that happen with float/double.
 */
public final class Money {

    private Money() {
        // utility class: no instances
    }

    /** Formats cents as a readable amount, e.g. 1250 -> "€ 12,50". */
    public static String format(int cents) {
        int abs = Math.abs(cents);
        String sign = cents < 0 ? "-" : "";
        return String.format(Locale.ITALY, "%s€ %d,%02d", sign, abs / 100, abs % 100);
    }

    /**
     * Converts what the user typed into cents.
     * Accepts "12", "12,5", "12,50", "12.50".
     *
     * @throws IllegalArgumentException if the text is not a valid positive amount
     *                                  with at most 2 decimals
     */
    public static int parse(String text) {
        int cents = parseAllowZero(text);
        if (cents == 0) {
            throw new IllegalArgumentException("Amount must be positive: " + text);
        }
        return cents;
    }

    /** Like {@link #parse(String)} but also accepts 0 (used when reading the log). */
    public static int parseAllowZero(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Empty amount");
        }
        String normalized = text.trim().replace(',', '.');
        BigDecimal value;
        try {
            value = new BigDecimal(normalized);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Not a number: " + text);
        }
        if (value.scale() > 2) {
            throw new IllegalArgumentException("Too many decimals: " + text);
        }
        if (value.signum() < 0) {
            throw new IllegalArgumentException("Amount must not be negative: " + text);
        }
        try {
            return value.movePointRight(2).intValueExact();
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Amount too large: " + text);
        }
    }
}
