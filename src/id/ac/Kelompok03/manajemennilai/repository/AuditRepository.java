package id.ac.kelompok03.manajemennilai.repository;
import java.sql.*;

public class AuditRepository {
    public void simpanRiwayatNilai(Connection c, int idUser, int peserta, Object[] lama, Object[] baru, String ket) throws SQLException {
        update(c, "INSERT INTO riwayat_perubahan(id_nilai,id_user,tugas_lama,tugas_baru,uts_lama,uts_baru,uas_lama,uas_baru,keterangan)"
            + " SELECT id_nilai,?,?,?,?,?,?,?,? FROM nilai WHERE id_peserta=?",
            idUser, lama[0], baru[0], lama[1], baru[1], lama[2], baru[2], ket, peserta);
    }
    public void simpanAktivitas(Connection c, int idUser, String jenis, String detail) throws SQLException {
        update(c, "INSERT INTO riwayat_aktivitas(id_user,jenis_aktivitas,detail_aktivitas) VALUES(?,?,?)", idUser, jenis, detail);
    }
    private void update(Connection c, String sql, Object... p) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(sql)) {
            for (int i = 0; i < p.length; i++) s.setObject(i + 1, p[i]);
            s.executeUpdate();
        }
    }
}
