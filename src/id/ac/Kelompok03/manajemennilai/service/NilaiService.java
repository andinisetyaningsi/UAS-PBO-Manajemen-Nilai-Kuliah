package id.ac.kelompok03.manajemennilai.service;
import id.ac.kelompok03.manajemennilai.config.DatabaseConnection;
import id.ac.kelompok03.manajemennilai.repository.NilaiRepository;
import id.ac.kelompok03.manajemennilai.model.Nilai;
import java.math.*;
import java.sql.*;
import java.util.List;
public class NilaiService {
    private interface Aksi { void run(Connection c, Object[] lama) throws SQLException; }
    private final NilaiRepository repo = new NilaiRepository();
    private final AuditService audit = new AuditService();
    private final int idUser; // dari akun yang login

    public NilaiService(int idUser) { this.idUser = idUser; }

    public List<Object[]> peserta() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) { return repo.peserta(c, idUser); }
    }
    public List<Object[]> kelasDiampu() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) { return repo.kelasDiampu(c, idUser); }
    }
    public List<Object[]> riwayat(int peserta) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) { return repo.daftarRiwayat(c, idUser, peserta); }
    }
    public boolean validasiNilai(String teks) {
        try {
            BigDecimal v = new BigDecimal(teks.trim());
            return v.signum() >= 0 && v.compareTo(BigDecimal.valueOf(100)) <= 0;
        } catch (NumberFormatException e) { return false; }
    }
    private BigDecimal angka(String teks) {
        if (!validasiNilai(teks)) throw new IllegalArgumentException("Nilai harus angka 0-100 dan tidak boleh kosong.");
        return new BigDecimal(teks.trim()).setScale(2, RoundingMode.HALF_UP);
    }
    /** Input pertama. */
    public void simpanNilai(int peserta, String tugas, String uts, String uas, String alasan) throws SQLException {
        tulis(false, peserta, tugas, uts, uas, alasan);
    }
    /** Edit nilai Draft yang sudah ada. */
    public void ubahNilai(int peserta, String tugas, String uts, String uas, String alasan) throws SQLException {
        tulis(true, peserta, tugas, uts, uas, alasan);
    }
    private void tulis(boolean ubah, int peserta, String tugas, String uts, String uas, String alasan) throws SQLException {
        Nilai nilai = new Nilai(angka(tugas), angka(uts), angka(uas));
        wajibAlasan(alasan);
        transaksi(peserta, (c, lama) -> {
            if ("PUBLISHED".equals(String.valueOf(lama[3])))
                throw new IllegalStateException("Sudah Published. Buka kembali dulu.");
            boolean ada = lama[3] != null;
            if (ubah != ada)
                throw new IllegalStateException(ada ? "Nilai sudah ada, gunakan Ubah." : "Belum ada nilai, gunakan Simpan.");
            if (ubah) repo.perbarui(c, idUser, peserta, nilai);
            else repo.simpan(c, idUser, peserta, nilai);
            Object[] baru = { nilai.getNilaiTugas(), nilai.getNilaiUts(), nilai.getNilaiUas() };
            audit.catatPerubahanNilai(c, idUser, peserta, lama, baru, alasan);
            audit.catatAktivitas(c, idUser, ubah ? "UBAH_NILAI" : "INPUT_NILAI", "Peserta " + peserta);
        });
    }
    public void publikasikanNilai(int peserta) throws SQLException { ubahStatus(peserta, "DRAFT", "PUBLISHED", "Publikasi", "PUBLIKASI_NILAI"); }
    public void bukaKembali(int peserta, String alasan) throws SQLException {
        wajibAlasan(alasan);
        ubahStatus(peserta, "PUBLISHED", "DRAFT", "Buka kembali: " + alasan, "BUKA_NILAI");
    }
    private void wajibAlasan(String a) {
        if (a == null || a.isBlank()) throw new IllegalArgumentException("Alasan wajib diisi.");
        if (a.length() > 200) throw new IllegalArgumentException("Alasan maksimal 200 karakter.");
    }
    private void ubahStatus(int peserta, String dari, String ke, String alasan, String jenis) throws SQLException {
        transaksi(peserta, (c, lama) -> {
            if (!dari.equals(String.valueOf(lama[3])))
                throw new IllegalStateException("Nilai belum lengkap atau status tidak sesuai.");
            if ("PUBLISHED".equals(ke) && (lama[0] == null || lama[1] == null || lama[2] == null))
                throw new IllegalStateException("Komponen nilai belum lengkap.");
            repo.status(c, idUser, peserta, ke);
            audit.catatPerubahanNilai(c, idUser, peserta, lama, lama, alasan);
            audit.catatAktivitas(c, idUser, jenis, "Peserta " + peserta);
        });
    }
    private void transaksi(int peserta, Aksi aksi) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                var rows = repo.satu(c, idUser, peserta);
                if (rows.isEmpty()) throw new SecurityException("Bukan kelas yang Anda ampu.");
                aksi.run(c, rows.get(0));
                c.commit();
            } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
        }
    }
}
