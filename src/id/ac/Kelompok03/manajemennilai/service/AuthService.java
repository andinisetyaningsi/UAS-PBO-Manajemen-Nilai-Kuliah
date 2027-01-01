package id.ac.Kelompok03.manajemennilai.service;

import id.ac.Kelompok03.manajemennilai.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class AuthService {

    public boolean login(String username, String password) {

        if (username == null || password == null ||
            username.trim().isEmpty() || password.isEmpty()) {
            return false;
        }

        String sql = "SELECT password_hash, status_akun FROM tabel_users WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String passwordHash = rs.getString("password_hash");
                    String status = rs.getString("status_akun");

                    // Memeriksa status akun tanpa membedakan huruf besar/kecil
                    if (status == null ||
                        !"AKTIF".equalsIgnoreCase(status.trim())) {
                        return false;
                    }

                    return verifyPassword(password, passwordHash);
                }
            }

        } catch (Exception e) {
            System.out.println("Login gagal: " + e.getMessage());
        }

        return false;
    }

    public String getRole(String username) {

        String sql = "SELECT role FROM tabel_users WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("role");
                }
            }

        } catch (Exception e) {
            System.out.println("Gagal mengambil role: " + e.getMessage());
        }

        return null;
    }

    private boolean verifyPassword(String password, String hash) {

        if (hash == null) {
            return false;
        }

        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            byte[] result = md.digest(
                password.getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder sb = new StringBuilder();

            for (byte b : result) {
                sb.append(String.format("%02x", b));
            }

            return MessageDigest.isEqual(
                sb.toString().getBytes(StandardCharsets.UTF_8),
                hash.getBytes(StandardCharsets.UTF_8)
            );

        } catch (Exception e) {
            return false;
        }
    }
}