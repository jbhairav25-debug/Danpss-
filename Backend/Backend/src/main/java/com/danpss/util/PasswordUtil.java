package com.danpss.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * PasswordUtil — password hashing helpers.
 *
 * Uses SHA-256 + random salt for demo purposes.
 * In a real production system replace with BCrypt:
 *   BCrypt.hashpw(plain, BCrypt.gensalt(12))
 */
public class PasswordUtil {

    private static final String ALGO = "SHA-256";

    /** Hash a plain-text password with a random salt. Returns "salt:hash". */
    public static String hash(String plainText) {
        try {
            SecureRandom sr = new SecureRandom();
            byte[] saltBytes = new byte[16];
            sr.nextBytes(saltBytes);
            String salt = Base64.getEncoder().encodeToString(saltBytes);
            String hash = sha256(salt + plainText);
            return salt + ":" + hash;
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    /** Verify a plain-text password against a stored "salt:hash" string. */
    public static boolean verify(String plainText, String stored) {
        try {
            if (stored == null || !stored.contains(":")) return false;
            String[] parts = stored.split(":", 2);
            String salt = parts[0];
            String expectedHash = parts[1];
            String actualHash = sha256(salt + plainText);
            return expectedHash.equals(actualHash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    private static String sha256(String input) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance(ALGO);
        byte[] hashBytes = md.digest(input.getBytes());
        StringBuilder sb = new StringBuilder();
        for (byte b : hashBytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    private PasswordUtil() {}
}
