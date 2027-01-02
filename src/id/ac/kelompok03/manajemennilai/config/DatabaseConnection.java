
package id.ac.kelompok03.manajemennilai.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
        "jdbc:mysql://localhost:3306/db_manajemen_nilai_kuliah?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jayapura";

    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
            URL,
            USER,
            PASSWORD
        );
    }
}
