package id.ac.kelompok03.manajemennilai.dao;

import id.ac.kelompok03.manajemennilai.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserDAO {

    // Struktur data akun pengguna
    public record UserAccount(
        long idUser,
        String username,
        String passwordHash,
        String role,
        String statusAkun
    ) {}

    // Mencari akun berdasarkan username
    public Optional<UserAccount> cariUser(
        String username
    ) throws SQLException {

        if (username == null || username.isBlank()) {
            return Optional.empty();
        }

        String sql = """
            SELECT id_user, username, password_hash,
                   role, status_akun
            FROM users
            WHERE username = ?
            """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    UserAccount akun = new UserAccount(
                        rs.getLong("id_user"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("role"),
                        rs.getString("status_akun")
                    );

                    return Optional.of(akun);
                }
            }
        }

        return Optional.empty();
    }

    // Memperbarui hash password setelah migrasi SHA-256 ke PBKDF2
    public boolean perbaruiPasswordHash(
        long idUser,
        String passwordHashLama,
        String passwordHashBaru
    ) throws SQLException {

        if (idUser <= 0
                || passwordHashLama == null
                || passwordHashLama.isBlank()
                || passwordHashBaru == null
                || passwordHashBaru.isBlank()) {
            return false;
        }

        String sql = """
            UPDATE users
            SET password_hash = ?
            WHERE id_user = ?
              AND password_hash = ?
            """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(1, passwordHashBaru);
            ps.setLong(2, idUser);
            ps.setString(3, passwordHashLama);

            return ps.executeUpdate() == 1;
        }
    }

    // Memeriksa apakah username sudah digunakan
    public boolean cekUsername(
        String username
    ) throws SQLException {

        if (username == null || username.isBlank()) {
            return false;
        }

        String sql =
            "SELECT 1 FROM users WHERE username = ?";

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}