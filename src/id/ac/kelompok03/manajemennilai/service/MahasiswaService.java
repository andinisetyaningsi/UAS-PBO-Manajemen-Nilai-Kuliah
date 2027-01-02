
package id.ac.kelompok03.manajemennilai.service;

import id.ac.kelompok03.manajemennilai.config.DatabaseConnection;
import id.ac.kelompok03.manajemennilai.repository.MahasiswaRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class MahasiswaService {

    private final MahasiswaRepository repository =
        new MahasiswaRepository();

    private final long idUser;

    public MahasiswaService(long idUser) {

        if (idUser <= 0) {
            throw new IllegalArgumentException(
                "ID pengguna tidak valid."
            );
        }

        this.idUser = idUser;
    }

    // Memastikan akun terhubung dengan data mahasiswa.
    private void pastikanMahasiswa(
            Connection c
    ) throws SQLException {

        Object[] profil = repository.profil(c, idUser);

        if (profil == null) {
            throw new SecurityException(
                "Akun ini belum terhubung dengan data mahasiswa."
            );
        }
    }

    // Mengambil profil mahasiswa.
    public Object[] profil() throws SQLException {

        try (Connection c = DatabaseConnection.getConnection()) {

            pastikanMahasiswa(c);

            return repository.profil(c, idUser);
        }
    }

    public String semesterAktif() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            return repository.semesterAktif(c);
        }
    }

    // Mengambil ringkasan akademik.
    public long[] ringkasan() throws SQLException {

        try (Connection c = DatabaseConnection.getConnection()) {

            pastikanMahasiswa(c);

            return repository.ringkasan(c, idUser);
        }
    }

    // Mengambil nilai akademik yang sudah dipublikasikan.
    public List<Object[]> nilaiAkademik() throws SQLException {

        try (Connection c = DatabaseConnection.getConnection()) {

            pastikanMahasiswa(c);

            return repository.nilaiAkademik(c, idUser);
        }
    }

    // Mengambil riwayat publikasi nilai.
    public List<Object[]> riwayatNilai() throws SQLException {

        try (Connection c = DatabaseConnection.getConnection()) {

            pastikanMahasiswa(c);

            return repository.riwayatNilai(c, idUser);
        }
    }

    // Mengambil transkrip nilai.
    public List<Object[]> transkrip() throws SQLException {

        try (Connection c = DatabaseConnection.getConnection()) {

            pastikanMahasiswa(c);

            return repository.transkrip(c, idUser);
        }
    }
}
