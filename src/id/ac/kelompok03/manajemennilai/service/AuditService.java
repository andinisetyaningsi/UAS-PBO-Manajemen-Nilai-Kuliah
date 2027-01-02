package id.ac.kelompok03.manajemennilai.service;
import id.ac.kelompok03.manajemennilai.repository.AuditRepository;
import java.sql.*;

/** Memakai Connection pemanggil agar ikut dalam satu transaksi. */
public class AuditService {
    private final AuditRepository repo = new AuditRepository();

    public void catatPerubahanNilai(Connection c, int idUser, int peserta, Object[] lama, Object[] baru, String ket) throws SQLException {
        repo.simpanRiwayatNilai(c, idUser, peserta, lama, baru, ket);
    }
    public void catatAktivitas(Connection c, int idUser, String jenis, String detail) throws SQLException {
        repo.simpanAktivitas(c, idUser, jenis, detail);
    }
}
