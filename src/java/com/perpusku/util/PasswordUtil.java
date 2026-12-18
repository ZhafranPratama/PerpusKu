package com.perpusku.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utilitas hashing password menggunakan algoritma SHA-256 dan salt tetap aplikasi.
 */
public class PasswordUtil {

    public static final String SALT = "PerpusKu_TelU_2026";

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null) {
            throw new IllegalArgumentException("Password tidak boleh kosong.");
        }
        return sha256Hex(plainPassword + SALT);
    }

    public static boolean verifyPassword(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null) {
            return false;
        }
        String candidatePrimary = sha256Hex(plainPassword + SALT);
        if (candidatePrimary.equalsIgnoreCase(storedHash.trim())) {
            return true;
        }
        // Fallback jika hash awal di database dibuat dengan urutan SALT + password
        String candidateAlt = sha256Hex(SALT + plainPassword);
        return candidateAlt.equalsIgnoreCase(storedHash.trim());
    }

    private static String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(encoded.length * 2);
            for (byte b : encoded) {
                String h = Integer.toHexString(0xff & b);
                if (h.length() == 1) {
                    hex.append('0');
                }
                hex.append(h);
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Algoritma SHA-256 tidak tersedia.", e);
        }
    }
}
