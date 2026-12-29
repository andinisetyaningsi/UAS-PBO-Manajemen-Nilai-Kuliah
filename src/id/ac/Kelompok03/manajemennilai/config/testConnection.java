package id.ac.Kelompok03.manajemennilai.config;

import java.sql.Connection;

public class testConnection {

    public static void main(String[] args) {

        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn != null) {
                System.out.println("Koneksi database berhasil!");
            }

        } catch (Exception e) {

            System.out.println("Koneksi database gagal!");
            e.printStackTrace();

        }
    }
}