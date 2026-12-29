
package id.ac.Kelompok03.manajemennilai.config;

import java.sql.Connection;
import java.sql.SQLException;

public class TestKoneksi {

    public static void main(String[] args) {

        try (Connection conn =
                DatabaseConnection.getConnection()) {

            System.out.println("KONEKSI BERHASIL!");
            System.out.println(
                "Database: " + conn.getCatalog()
            );

        } catch (SQLException e) {

            System.out.println("KONEKSI GAGAL!");
            System.out.println(e.getMessage());
        }
    }
}