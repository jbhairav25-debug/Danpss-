package com.danpss.util;

import java.util.regex.Pattern;

/**
 * ValidationUtil — common input validation helpers.
 */
public class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern PHONE_PATTERN =
        Pattern.compile("^[6-9]\\d{9}$");   // Indian mobile

    /** True when s is null or blank. */
    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    /** True when the string is a valid e-mail address. */
    public static boolean isValidEmail(String s) {
        return s != null && EMAIL_PATTERN.matcher(s.trim()).matches();
    }

    /** True when the string is a valid 10-digit Indian mobile number. */
    public static boolean isValidPhone(String s) {
        return s != null && PHONE_PATTERN.matcher(s.trim()).matches();
    }

    /**
     * True when the password meets minimum requirements:
     * at least 8 chars, one uppercase, one digit, one special char.
     */
    public static boolean isValidPassword(String p) {
        if (p == null || p.length() < 8) return false;
        boolean hasUpper   = p.chars().anyMatch(Character::isUpperCase);
        boolean hasDigit   = p.chars().anyMatch(Character::isDigit);
        boolean hasSpecial = p.chars().anyMatch(c -> "!@#$%^&*()_+=-".indexOf(c) >= 0);
        return hasUpper && hasDigit && hasSpecial;
    }

    /** Sanitise a string for safe display (basic XSS prevention). */
    public static String sanitize(String s) {
        if (s == null) return "";
        return s.trim()
                .replace("&",  "&amp;")
                .replace("<",  "&lt;")
                .replace(">",  "&gt;")
                .replace("\"", "&quot;")
                .replace("'",  "&#x27;");
    }

    /** Parse int safely, returning defaultVal on failure. */
    public static int parseIntSafe(String s, int defaultVal) {
        try { return Integer.parseInt(s.trim()); }
        catch (Exception e) { return defaultVal; }
    }

    /** Parse double safely, returning defaultVal on failure. */
    public static double parseDoubleSafe(String s, double defaultVal) {
        try { return Double.parseDouble(s.trim()); }
        catch (Exception e) { return defaultVal; }
    }

    private ValidationUtil() {}
}
