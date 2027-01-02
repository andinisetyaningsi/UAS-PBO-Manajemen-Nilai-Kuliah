
package id.ac.kelompok03.manajemennilai.repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MahasiswaRepository {

    // Mengambil profil berdasarkan akun yang sedang login.
    public Object[] profil(
            Connection c,
            long idUser
    ) throws SQLException {

        String sql = """
            SELECT
                nim,
                nama_lengkap,
                program_studi,
                angkatan,
                email
            FROM mahasiswa
            WHERE id_user = ?
            """;

        try (PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, idUser);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Object[]{
                        rs.getString("nim"),
                        rs.getString("nama_lengkap"),
                        rs.getString("program_studi"),
                        rs.getObject("angkatan"),
                        rs.getString("email")
                    };
                }
            }
        }

        return null;
    }

    // Mengambil ringkasan akademik mahasiswa.
    public long[] ringkasan(
            Connection c,
            long idUser
    ) throws SQLException {

        String sql = """
            SELECT
                COUNT(DISTINCT pk.id_peserta) AS total_kuliah,

                COUNT(
                    DISTINCT CASE
                        WHEN n.status_publikasi = 'PUBLISHED'
                        THEN pk.id_peserta
                    END
                ) AS nilai_terbit,

                COALESCE(
                    SUM(
                        CASE
                            WHEN n.status_publikasi = 'PUBLISHED'
                            THEN mk.sks
                            ELSE 0
                        END
                    ),
                    0
                ) AS total_sks

            FROM mahasiswa m

            LEFT JOIN peserta_kuliah pk
                ON pk.id_mahasiswa = m.id_mahasiswa

            LEFT JOIN pengampu g
                ON g.id_pengampu = pk.id_pengampu

            LEFT JOIN mata_kuliah mk
                ON mk.id_mk = g.id_mk

            LEFT JOIN nilai n
                ON n.id_peserta = pk.id_peserta

            WHERE m.id_user = ?
            """;

        try (PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, idUser);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new long[]{
                        rs.getLong("total_kuliah"),
                        rs.getLong("nilai_terbit"),
                        rs.getLong("total_sks")
                    };
                }
            }
        }

        return new long[]{0, 0, 0};
    }

    // Mengambil nilai yang sudah dipublikasikan.
    public List<Object[]> nilaiAkademik(
            Connection c,
            long idUser
    ) throws SQLException {

        String sql = """
            SELECT
                mk.kode_mk,
                mk.nama_mk,
                mk.sks,
                s.tahun_ajaran,
                s.periode,
                n.nilai_tugas,
                n.nilai_uts,
                n.nilai_uas,
                n.nilai_akhir,
                n.nilai_huruf,
                DATE_FORMAT(n.dipublikasikan_pada, '%Y-%m-%d %H:%i')

            FROM mahasiswa m

            JOIN peserta_kuliah pk
                ON pk.id_mahasiswa = m.id_mahasiswa

            JOIN pengampu g
                ON g.id_pengampu = pk.id_pengampu

            JOIN mata_kuliah mk
                ON mk.id_mk = g.id_mk

            JOIN semester s
                ON s.id_semester = g.id_semester

            JOIN nilai n
                ON n.id_peserta = pk.id_peserta

            WHERE m.id_user = ?
                AND n.status_publikasi = 'PUBLISHED'

            ORDER BY
                s.tahun_ajaran DESC,
                mk.kode_mk
            """;

        return query(c, sql, idUser);
    }

    // Mengambil data untuk transkrip nilai.
    public List<Object[]> transkrip(
            Connection c,
            long idUser
    ) throws SQLException {

        String sql = """
            SELECT
                mk.kode_mk,
                mk.nama_mk,
                mk.sks,
                s.tahun_ajaran,
                s.periode,
                n.nilai_akhir,
                n.nilai_huruf

            FROM mahasiswa m

            JOIN peserta_kuliah pk
                ON pk.id_mahasiswa = m.id_mahasiswa

            JOIN pengampu g
                ON g.id_pengampu = pk.id_pengampu

            JOIN mata_kuliah mk
                ON mk.id_mk = g.id_mk

            JOIN semester s
                ON s.id_semester = g.id_semester

            JOIN nilai n
                ON n.id_peserta = pk.id_peserta

            WHERE m.id_user = ?
                AND n.status_publikasi = 'PUBLISHED'

            ORDER BY
                s.tahun_ajaran DESC,
                mk.kode_mk
            """;

        return query(c, sql, idUser);
    }

    // Nilai terbit dari semester yang sudah selesai.
    public List<Object[]> riwayatNilai(Connection c, long idUser) throws SQLException {
        return query(c, """
            SELECT s.tahun_ajaran, s.periode, mk.kode_mk, mk.nama_mk,
                   n.nilai_tugas, n.nilai_uts, n.nilai_uas, n.nilai_akhir, n.nilai_huruf
            FROM mahasiswa m
            JOIN peserta_kuliah pk ON pk.id_mahasiswa = m.id_mahasiswa
            JOIN pengampu g ON g.id_pengampu = pk.id_pengampu
            JOIN mata_kuliah mk ON mk.id_mk = g.id_mk
            JOIN semester s ON s.id_semester = g.id_semester
            JOIN nilai n ON n.id_peserta = pk.id_peserta
            WHERE m.id_user = ? AND n.status_publikasi = 'PUBLISHED'
              AND s.status_semester = 'SELESAI'
            ORDER BY s.tahun_ajaran DESC, s.periode, mk.kode_mk
            """, idUser);
    }

    public String semesterAktif(Connection c) throws SQLException {
        var rows = query(c, "SELECT CONCAT(tahun_ajaran,' ',periode) FROM semester WHERE status_semester='AKTIF' LIMIT 1");
        return rows.isEmpty() ? "-" : rows.get(0)[0].toString();
    }

    // Fungsi umum untuk membaca hasil query.
    private List<Object[]> query(
            Connection c,
            String sql,
            Object... params
    ) throws SQLException {

        List<Object[]> hasil = new ArrayList<>();

        try (PreparedStatement ps = c.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {

                int jumlahKolom =
                    rs.getMetaData().getColumnCount();

                while (rs.next()) {

                    Object[] baris =
                        new Object[jumlahKolom];

                    for (int i = 0; i < jumlahKolom; i++) {
                        baris[i] = rs.getObject(i + 1);
                    }

                    hasil.add(baris);
                }
            }
        }

        return hasil;
    }
}
