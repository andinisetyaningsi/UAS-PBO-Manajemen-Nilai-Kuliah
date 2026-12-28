
package id.ac.kelompok03.manajemennilai.service;

import id.ac.kelompok03.manajemennilai.repository.AdminRepository;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

public class AdminService {

    public record Modul(
            String nama,
            String tabel,
            String id,
            String[] kolom,
            String[] label,
            String[] tipe,
            String sql
    ) {}

    private static final Modul M = new Modul(
            "Data Mahasiswa", "mahasiswa", "id_mahasiswa",
            new String[]{"id_user", "nim", "nama_lengkap",
                "program_studi", "angkatan", "email"},
            new String[]{"ID Akun", "NIM", "Nama",
                "Program Studi", "Angkatan", "Email"},
            new String[]{"userM", "req", "req", "req", "year", "opt"}, ""
    );

    private static final Modul D = new Modul(
            "Data Dosen", "dosen", "id_dosen",
            new String[]{"id_user", "nidn", "nama_lengkap", "email"},
            new String[]{"ID Akun", "NIDN", "Nama", "Email"},
            new String[]{"userD", "opt", "req", "opt"}, ""
    );

    private static final Modul K = new Modul(
            "Data Mata Kuliah", "mata_kuliah", "id_mk",
            new String[]{"kode_mk", "nama_mk", "sks"},
            new String[]{"Kode MK", "Nama MK", "SKS"},
            new String[]{"req", "req", "sks"}, ""
    );

    private static final Modul S = new Modul(
            "Semester Akademik", "semester", "id_semester",
            new String[]{"tahun_ajaran", "periode", "tanggal_mulai",
                "tanggal_selesai", "status_semester"},
            new String[]{"Tahun Ajaran", "Periode", "Tanggal Mulai",
                "Tanggal Selesai", "Status"},
            new String[]{"tahun", "periode", "date", "date", "status"}, ""
    );

    private static final String RSQL =
            "SELECT m.nim,m.nama_lengkap,mk.kode_mk,mk.nama_mk,"
            + "s.tahun_ajaran,s.periode,n.nilai_tugas,n.nilai_uts,"
            + "n.nilai_uas,n.nilai_akhir,n.nilai_huruf,n.status_publikasi "
            + "FROM nilai n "
            + "JOIN peserta_kuliah pk ON pk.id_peserta=n.id_peserta "
            + "JOIN mahasiswa m ON m.id_mahasiswa=pk.id_mahasiswa "
            + "JOIN pengampu p ON p.id_pengampu=pk.id_pengampu "
            + "JOIN mata_kuliah mk ON mk.id_mk=p.id_mk "
            + "JOIN semester s ON s.id_semester=p.id_semester "
            + "ORDER BY m.nim,mk.kode_mk";

    private static final Modul R = new Modul(
            "Rekapitulasi Nilai", "", "",
            new String[0],
            new String[]{"NIM", "Mahasiswa", "Kode MK", "Mata Kuliah",
                "Tahun", "Periode", "Tugas", "UTS", "UAS",
                "Akhir", "Huruf", "Publikasi"},
            new String[0], RSQL
    );

    private static final AdminRepository REPOSITORY =
            new AdminRepository();

    public static List<String> menu() {
        return List.of(
                "Dashboard",
                M.nama(),
                D.nama(),
                K.nama(),
                S.nama(),
                R.nama()
        );
    }

    private static void admin(String role) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new SecurityException("Akses khusus ADMIN.");
        }
    }

    private static Modul modul(String name) {
        for (Modul m : List.of(M, D, K, S, R)) {
            if (m.nama().equals(name)) {
                return m;
            }
        }

        throw new IllegalArgumentException("Modul tidak tersedia.");
    }

    public static Modul info(String name, String role) {
        admin(role);
        return modul(name);
    }

    public static long[] counts(String role) throws SQLException {
        admin(role);

        return REPOSITORY.counts(new String[]{
            "mahasiswa", "dosen", "mata_kuliah", "semester"
        });
    }

    public static List<Object[]> baca(
            String name, String role
    ) throws SQLException {

        admin(role);

        Modul m = modul(name);

        return REPOSITORY.baca(
                m.tabel(),
                m.id(),
                m.kolom(),
                m == R ? m.sql() : null
        );
    }

    public static Map<Long, String> akun(
            String type, String role, Long currentProfileId
    ) throws SQLException {

        admin(role);

        return REPOSITORY.akun(type, currentProfileId);
    }

    private static Object value(String raw, String type) {
        String v = raw == null ? "" : raw.trim();

        if (v.isEmpty()) {
            if (type.equals("opt") || type.equals("year")
                    || type.equals("date")) {
                return null;
            }

            throw new IllegalArgumentException("Field wajib diisi.");
        }

        switch (type) {
            case "year":
                int y = Integer.parseInt(v);

                if (y < 1900 || y > 2100) {
                    throw new IllegalArgumentException(
                            "Angkatan harus antara 1900–2100."
                    );
                }

                return y;

            case "sks":
                int sks = Integer.parseInt(v);

                if (sks < 1 || sks > 24) {
                    throw new IllegalArgumentException("SKS harus 1–24.");
                }

                return sks;

            case "date":
                return java.sql.Date.valueOf(LocalDate.parse(v));

            case "tahun":
                if (!v.matches("\\d{4}/\\d{4}")
                        || Integer.parseInt(v.substring(5))
                        != Integer.parseInt(v.substring(0, 4)) + 1) {
                    throw new IllegalArgumentException(
                            "Tahun ajaran contoh 2026/2027."
                    );
                }

                return v;

            case "periode":
                if (!List.of("GANJIL", "GENAP", "PENDEK").contains(v)) {
                    throw new IllegalArgumentException(
                            "Periode tidak valid."
                    );
                }

                return v;

            case "status":
                if (!List.of("AKTIF", "SELESAI", "AKAN_DATANG").contains(v)) {
                    throw new IllegalArgumentException(
                            "Status semester tidak valid."
                    );
                }

                return v;

            default:
                return v;
        }
    }

    public static void simpan(
            String name, String role, Long id, String[] input
    ) throws SQLException {

        admin(role);

        Modul m = modul(name);

        if (m == R) {
            throw new SecurityException("Rekapitulasi hanya dapat dibaca.");
        }

        if (input == null || input.length != m.kolom().length) {
            throw new IllegalArgumentException("Jumlah field tidak sesuai.");
        }

        Object[] values = new Object[input.length];

        for (int i = 0; i < input.length; i++) {
            values[i] = value(input[i], m.tipe()[i]);
        }

        if (m == S && values[2] != null && values[3] != null
                && ((java.sql.Date) values[2]).after(
                        (java.sql.Date) values[3])) {

            throw new IllegalArgumentException(
                    "Tanggal selesai harus setelah tanggal mulai."
            );
        }

        String userRole = null;

        if (m == M) {
            userRole = "MAHASISWA";
        } else if (m == D) {
            userRole = "DOSEN";
        }

        REPOSITORY.simpan(
                m.tabel(),
                m.id(),
                m.kolom(),
                values,
                id,
                userRole
        );
    }

    public static void hapus(
            String name, String role, long id
    ) throws SQLException {

        admin(role);

        Modul m = modul(name);

        if (m == R) {
            throw new SecurityException("Rekapitulasi hanya dapat dibaca.");
        }

        REPOSITORY.hapus(m.tabel(), m.id(), id);
    }
}
