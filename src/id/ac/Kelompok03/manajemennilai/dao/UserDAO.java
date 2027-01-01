package id.ac.Kelompok03.manajemennilai.dao;

import id.ac.Kelompok03.manajemennilai.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public boolean cekUsername(String username) {

        String sql = "SELECT id_user FROM tabel_users WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    public ResultSet cariUser(String username) throws SQLException {

        String sql = "SELECT * FROM tabel_users WHERE username = ?";

        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);

        ps.setString(1, username);

        return ps.executeQuery();
    }
}