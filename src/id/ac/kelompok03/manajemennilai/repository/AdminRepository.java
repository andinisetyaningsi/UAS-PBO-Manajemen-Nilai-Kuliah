
package id.ac.kelompok03.manajemennilai.repository;

import id.ac.kelompok03.manajemennilai.config.DatabaseConnection;
import java.sql.*;
import java.util.*;

public class AdminRepository {

    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }

    private void setParameters(
            PreparedStatement statement, Object... parameters
    ) throws SQLException {
        for (int i = 0; i < parameters.length; i++) {
            statement.setObject(i + 1, parameters[i]);
        }
    }

    // Mengambil data dari database.
    public List<Object[]> query(String sql, Object... parameters)
            throws SQLException {

        List<Object[]> results = new ArrayList<>();

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            setParameters(statement, parameters);

            try (ResultSet result = statement.executeQuery()) {
                int columnCount =
                        result.getMetaData().getColumnCount();

                while (result.next()) {
                    Object[] row = new Object[columnCount];

                    for (int i = 0; i < columnCount; i++) {
                        row[i] = result.getObject(i + 1);
                    }

                    results.add(row);
                }
            }
        }

        return results;
    }

    // Mengambil jumlah data untuk Dashboard.
    public long[] counts(String[] tables) throws SQLException {
        long[] results = new long[tables.length];

        try (Connection connection = getConnection()) {
            for (int i = 0; i < tables.length; i++) {
                String sql = "SELECT COUNT(*) FROM " + tables[i];

                try (PreparedStatement statement =
                             connection.prepareStatement(sql);
                     ResultSet result = statement.executeQuery()) {

                    if (result.next()) {
                        results[i] = result.getLong(1);
                    }
                }
            }
        }

        return results;
    }

    // Membaca data tabel dan rekapitulasi.
    public List<Object[]> baca(
            String table,
            String idColumn,
            String[] columns,
            String recapSql
    ) throws SQLException {

        String sql;

        if (recapSql != null && !recapSql.isBlank()) {
            sql = recapSql;
        } else {
            sql = "SELECT " + idColumn + ","
                    + String.join(",", columns)
                    + " FROM " + table
                    + " ORDER BY " + idColumn;
        }

        return query(sql);
    }

    // Mengambil akun aktif yang belum digunakan profil lain.
    public Map<Long, String> akun(
            String type, Long currentProfileId
    ) throws SQLException {

        String profileTable;
        String primaryKey;
        String userRole;

        if ("userM".equals(type)) {
            profileTable = "mahasiswa";
            primaryKey = "id_mahasiswa";
            userRole = "MAHASISWA";
        } else if ("userD".equals(type)) {
            profileTable = "dosen";
            primaryKey = "id_dosen";
            userRole = "DOSEN";
        } else {
            throw new IllegalArgumentException(
                    "Jenis akun tidak valid."
            );
        }

        String sql = "SELECT u.id_user, u.username "
                + "FROM users u "
                + "WHERE u.role = ? "
                + "AND u.status_akun = 'AKTIF' "
                + "AND NOT EXISTS ("
                + "SELECT 1 FROM " + profileTable + " p "
                + "WHERE p.id_user = u.id_user "
                + "AND (? IS NULL OR p." + primaryKey + " <> ?)"
                + ") ORDER BY u.id_user";

        Map<Long, String> results = new LinkedHashMap<>();

        for (Object[] row : query(sql,
                userRole, currentProfileId, currentProfileId)) {

            Long id = ((Number) row[0]).longValue();
            String username = String.valueOf(row[1]);

            results.put(id, id + " - " + username);
        }

        return results;
    }

    // Menyimpan data baru atau memperbarui data.
    public void simpan(
            String table,
            String idColumn,
            String[] columns,
            Object[] values,
            Long id,
            String userRole
    ) throws SQLException {

        String sql;

        if (id == null) {
            sql = "INSERT INTO " + table
                    + " (" + String.join(",", columns) + ") "
                    + "VALUES ("
                    + String.join(",",
                            Collections.nCopies(columns.length, "?"))
                    + ")";
        } else {
            StringJoiner assignments = new StringJoiner(",");

            for (String column : columns) {
                assignments.add(column + "=?");
            }

            sql = "UPDATE " + table
                    + " SET " + assignments
                    + " WHERE " + idColumn + "=?";
        }

        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);

            try {
                // Memastikan akun dosen/mahasiswa valid.
                if (userRole != null) {
                    long userId = Long.parseLong(String.valueOf(values[0]));

                    String checkUser =
                            "SELECT id_user FROM users "
                            + "WHERE id_user=? AND role=? "
                            + "AND status_akun='AKTIF' FOR UPDATE";

                    try (PreparedStatement statement =
                                 connection.prepareStatement(checkUser)) {

                        statement.setLong(1, userId);
                        statement.setString(2, userRole);

                        try (ResultSet result =
                                     statement.executeQuery()) {

                            if (!result.next()) {
                                throw new IllegalArgumentException(
                                        "Akun aktif dengan peran yang "
                                        + "sesuai tidak ditemukan."
                                );
                            }
                        }
                    }

                    // Mencegah akun digunakan profil lain.
                    String checkProfile =
                            "SELECT " + idColumn
                            + " FROM " + table
                            + " WHERE id_user=?"
                            + (id == null ? "" : " AND " + idColumn + " <> ?");

                    try (PreparedStatement statement =
                                 connection.prepareStatement(checkProfile)) {

                        statement.setLong(1, userId);

                        if (id != null) {
                            statement.setLong(2, id);
                        }

                        try (ResultSet result =
                                     statement.executeQuery()) {

                            if (result.next()) {
                                throw new IllegalArgumentException(
                                        "Akun tersebut sudah digunakan "
                                        + "oleh profil lain."
                                );
                            }
                        }
                    }
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(sql)) {

                    setParameters(statement, values);

                    if (id != null) {
                        statement.setLong(values.length + 1, id);
                    }

                    int affected = statement.executeUpdate();

                    if (affected == 0 && id != null) {
                        throw new IllegalArgumentException(
                                "Data tidak ditemukan atau tidak berubah."
                        );
                    }
                }

                connection.commit();

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    // Menghapus data.
    public void hapus(
            String table, String idColumn, long id
    ) throws SQLException {

        String sql = "DELETE FROM " + table
                + " WHERE " + idColumn + "=?";

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException(
                        "Data tidak ditemukan."
                );
            }
        }
    }

    // Memeriksa keberadaan data.
    public boolean exists(String sql, Object... parameters)
            throws SQLException {

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            setParameters(statement, parameters);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }
}
