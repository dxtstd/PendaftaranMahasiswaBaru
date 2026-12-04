package com.kampus.pmb.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String sha256(String teks) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(teks.getBytes(StandardCharsets.UTF_8));
            StringBuilder hasil = new StringBuilder(64);
            for (byte nilai : hash) {
                hasil.append(String.format("%02x", nilai & 0xff));
            }
            return hasil.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("Algoritma SHA-256 tidak tersedia.", exception);
        }
    }
}
