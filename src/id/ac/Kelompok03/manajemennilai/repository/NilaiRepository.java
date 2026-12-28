package id.ac.kelompok03.manajemennilai.repository;
import id.ac.kelompok03.manajemennilai.model.Nilai;
import java.sql.*;
import java.util.*;
/** Semua SQL Modul Dosen. Sesuaikan nama tabel/kolom di sini dengan database kelompok. */
public class NilaiRepository {
    private static final String DASAR = """
        FROM peserta_kuliah p
        JOIN pengampu g ON g.id_pengampu=p.id_pengampu
        JOIN dosen d ON d.id_dosen=g.id_dosen
        JOIN mata_kuliah mk ON mk.id_mk=g.id_mk
        JOIN semester s ON s.id_semester=g.id_semester
        JOIN mahasiswa m ON m.id_mahasiswa=p.id_mahasiswa
        LEFT JOIN nilai n ON n.id_peserta=p.id_peserta
        WHERE d.id_user=?
        """;

    public List<Object[]> peserta(Connection c, int idUser) throws SQLException {
        return query(c, "SELECT p.id_peserta, CONCAT(mk.nama_mk,' - ',g.nama_kelas,' (',s.tahun_ajaran,' ',s.periode,')'),"
            + " m.nim, m.nama_lengkap, n.nilai_tugas, n.nilai_uts, n.nilai_uas, n.nilai_akhir, n.status_publikasi, g.id_pengampu "
            + DASAR + " ORDER BY 2, m.nim", idUser);
    }
    /** Termasuk kelas yang belum punya peserta. */
    public List<Object[]> kelasDiampu(Connection c, int idUser) throws SQLException {
        return query(c, "SELECT g.id_pengampu, CONCAT(mk.nama_mk,' - ',g.nama_kelas,' (',s.tahun_ajaran,' ',s.periode,')')"
            + " FROM pengampu g JOIN dosen d ON d.id_dosen=g.id_dosen JOIN mata_kuliah mk ON mk.id_mk=g.id_mk"
            + " JOIN semester s ON s.id_semester=g.id_semester WHERE d.id_user=? ORDER BY 2", idUser);
    }
    /** Kosong jika bukan kelas dosen tersebut. Baris dikunci selama transaksi. */
    public List<Object[]> satu(Connection c, int idUser, int peserta) throws SQLException {
        return query(c, "SELECT n.nilai_tugas,n.nilai_uts,n.nilai_uas,n.status_publikasi "
            + DASAR + " AND p.id_peserta=? FOR UPDATE", idUser, peserta);
    }
    // nilai_akhir & nilai_huruf NULL sampai bobot disetujui dosen
    public void simpan(Connection c, int idUser, int peserta, Nilai n) throws SQLException {
        update(c, "INSERT INTO nilai(nilai_tugas,nilai_uts,nilai_uas,diperbarui_oleh,id_peserta) VALUES(?,?,?,?,?)",
            n.getNilaiTugas(), n.getNilaiUts(), n.getNilaiUas(), idUser, peserta);
    }
    public void perbarui(Connection c, int idUser, int peserta, Nilai n) throws SQLException {
        update(c, "UPDATE nilai SET nilai_tugas=?,nilai_uts=?,nilai_uas=?,nilai_akhir=NULL,nilai_huruf=NULL,"
            + "diperbarui_oleh=? WHERE id_peserta=?",
            n.getNilaiTugas(), n.getNilaiUts(), n.getNilaiUas(), idUser, peserta);
    }
    public void status(Connection c, int idUser, int peserta, String status) throws SQLException {
        update(c, "UPDATE nilai SET status_publikasi=?, dipublikasikan_pada=IF(?='PUBLISHED',NOW(),NULL),"
            + " diperbarui_oleh=? WHERE id_peserta=?", status, status, idUser, peserta);
    }
    public List<Object[]> daftarRiwayat(Connection c, int idUser, int peserta) throws SQLException {
        return query(c, "SELECT r.waktu_perubahan,r.tugas_lama,r.tugas_baru,r.uts_lama,r.uts_baru,r.uas_lama,r.uas_baru,"
            + "r.keterangan,u.username FROM riwayat_perubahan r JOIN nilai x ON x.id_nilai=r.id_nilai"
            + " JOIN users u ON u.id_user=r.id_user WHERE x.id_peserta=? AND x.id_peserta IN (SELECT p.id_peserta "
            + DASAR + ") ORDER BY r.waktu_perubahan DESC, r.id_riwayat DESC", peserta, idUser);
    }
    private List<Object[]> query(Connection c, String sql, Object... p) throws SQLException {
        try (PreparedStatement s = siapkan(c, sql, p); ResultSet r = s.executeQuery()) {
            List<Object[]> out = new ArrayList<>();
            while (r.next()) {
                Object[] row = new Object[r.getMetaData().getColumnCount()];
                for (int i = 0; i < row.length; i++) row[i] = r.getObject(i + 1);
                out.add(row);
            }
            return out;
        }
    }
    private void update(Connection c, String sql, Object... p) throws SQLException {
        try (PreparedStatement s = siapkan(c, sql, p)) { s.executeUpdate(); }
    }
    private PreparedStatement siapkan(Connection c, String sql, Object[] p) throws SQLException {
        PreparedStatement s = c.prepareStatement(sql);
        for (int i = 0; i < p.length; i++) s.setObject(i + 1, p[i]);
        return s;
    }
}
