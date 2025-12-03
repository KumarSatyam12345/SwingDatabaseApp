package com.example.swingapp;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.sql.*;

/**
 * Authentication DAO — signup and login.
 * Passwords are hashed using PBKDF2WithHmacSHA256 with salt.
 *
 * DB columns expected:
 *  password_hash BYTEA
 *  password_salt BYTEA
 */
public class AuthDAO {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int SALT_BYTES = 16;
    private static final int HASH_BYTES = 32; // 256-bit
    private static final int ITERATIONS = 65536;

    public void signup(String name, String email, String password) throws Exception {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name required");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email required");
        if (password == null || password.isBlank()) throw new IllegalArgumentException("Password required");

        // check exists
        if (existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered");
        }

        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] hash = hashPassword(password.toCharArray(), salt, ITERATIONS, HASH_BYTES);

        String sql = "INSERT INTO users (name, email, phone, password_hash, password_salt) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, null);
            ps.setBytes(4, hash);
            ps.setBytes(5, salt);
            ps.executeUpdate();
        }
    }

    public User login(String email, String password) throws Exception {
        String sql = "SELECT id, name, email, phone, password_hash, password_salt FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                byte[] storedHash = rs.getBytes("password_hash");
                byte[] salt = rs.getBytes("password_salt");

                if (storedHash == null || salt == null) return null;
                boolean ok = verifyPassword(password.toCharArray(), salt, storedHash);

                if (ok) {
                    User u = new User();
                    u.setId(rs.getInt("id"));
                    u.setName(rs.getString("name"));
                    u.setEmail(rs.getString("email"));
                    u.setPhone(rs.getString("phone"));
                    return u;
                } else {
                    return null;
                }
            }
        }
    }

    private boolean existsByEmail(String email) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // PBKDF2 helpers
    private static byte[] hashPassword(final char[] password, final byte[] salt, final int iterations, final int bytes) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, bytes * 8);
        SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        return skf.generateSecret(spec).getEncoded();
    }

    private static boolean verifyPassword(final char[] password, final byte[] salt, final byte[] expectedHash) throws Exception {
        byte[] pwdHash = hashPassword(password, salt, ITERATIONS, HASH_BYTES);
        if (pwdHash.length != expectedHash.length) return false;
        int diff = 0;
        for (int i = 0; i < pwdHash.length; i++) {
            diff |= pwdHash[i] ^ expectedHash[i];
        }
        return diff == 0;
    }
}
