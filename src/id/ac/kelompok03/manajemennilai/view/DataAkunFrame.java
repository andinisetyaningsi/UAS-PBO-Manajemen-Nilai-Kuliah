
package id.ac.kelompok03.manajemennilai.view;

import id.ac.kelompok03.manajemennilai.config.DatabaseConnection;
import id.ac.kelompok03.manajemennilai.service.PasswordHasher;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Arrays;

public class DataAkunFrame extends JPanel {

    private final long currentUserId;

    private JTable tabelAkun;
    private DefaultTableModel model;

    public DataAkunFrame(long currentUserId) {

        if (currentUserId <= 0) {
            throw new IllegalArgumentException(
                "ID pengguna tidak valid."
            );
        }

        this.currentUserId = currentUserId;

        setLayout(new BorderLayout(10, 10));

        setBorder(
            BorderFactory.createEmptyBorder(
                15, 15, 15, 15
            )
        );

        JLabel judul = new JLabel(
            "DATA AKUN PENGGUNA"
        );

        judul.setFont(
            new Font("Arial", Font.BOLD, 20)
        );

        judul.setForeground(Color.BLACK);

        String[] kolom = {
            "ID User",
            "Username",
            "Status Akun",
            "Role"
        };

        model = new DefaultTableModel(kolom, 0) {

            @Override
            public boolean isCellEditable(
                int row,
                int column
            ) {
                return false;
            }
        };

        tabelAkun = new JTable(model);

        tabelAkun.setBackground(Color.WHITE);
        tabelAkun.setForeground(Color.BLACK);
        tabelAkun.setGridColor(Color.GRAY);

        tabelAkun.setSelectionBackground(
            new Color(180, 210, 240)
        );

        tabelAkun.setSelectionForeground(
            Color.BLACK
        );

        tabelAkun.getTableHeader().setBackground(
            new Color(28, 48, 78)
        );

        tabelAkun.getTableHeader().setForeground(
            Color.WHITE
        );

        tabelAkun.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        JScrollPane scrollPane =
            new JScrollPane(tabelAkun);

        // Tombol administrasi akun
        JButton tombolTambah =
            new JButton("Tambah Akun");

        JButton tombolEdit =
            new JButton("Edit Akun");

        JButton tombolStatus =
            new JButton("Aktif/Nonaktifkan");

        JButton tombolHapus =
            new JButton("Hapus Akun");

        JButton tombolMuat =
            new JButton("Muat Ulang Data");

        tombolTambah.addActionListener(
            e -> tambahAkun()
        );

        tombolEdit.addActionListener(
            e -> editAkun()
        );

        tombolStatus.addActionListener(
            e -> ubahStatusAkun()
        );

        tombolHapus.addActionListener(
            e -> hapusAkun()
        );

        tombolMuat.addActionListener(
            e -> tampilkanData()
        );

        JPanel panelTombol = new JPanel();

        panelTombol.add(tombolTambah);
        panelTombol.add(tombolEdit);
        panelTombol.add(tombolStatus);
        panelTombol.add(tombolHapus);
        panelTombol.add(tombolMuat);

        add(judul, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(panelTombol, BorderLayout.SOUTH);

        tampilkanData();
    }

    // MENAMPILKAN DATA AKUN
    private void tampilkanData() {

        model.setRowCount(0);

        String sql =
            "SELECT id_user, username, status_akun, role "
            + "FROM users ORDER BY id_user";

        try (
            Connection conn =
                DatabaseConnection.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql);

            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                Object[] baris = {
                    rs.getLong("id_user"),
                    rs.getString("username"),
                    rs.getString("status_akun"),
                    rs.getString("role")
                };

                model.addRow(baris);
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal mengambil data akun: "
                + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // MENAMBAHKAN AKUN BARU
    private void tambahAkun() {

        JTextField usernameField =
            new JTextField();

        JPasswordField passwordField =
            new JPasswordField();

        String[] roles = {
            "ADMIN",
            "DOSEN",
            "MAHASISWA"
        };

        JComboBox<String> roleBox =
            new JComboBox<>(roles);

        Object[] pesan = {
            "Username:",
            usernameField,
            "Password:",
            passwordField,
            "Role:",
            roleBox
        };

        int pilihan = JOptionPane.showConfirmDialog(
            this,
            pesan,
            "Tambah Akun Pengguna",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (pilihan != JOptionPane.OK_OPTION) {
            return;
        }

        String username =
            usernameField.getText().trim();

        char[] password =
            passwordField.getPassword();

        String role =
            (String) roleBox.getSelectedItem();

        try {

            if (username.isEmpty()
                    || password.length == 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Username dan password wajib diisi!"
                );

                return;
            }

            // Menghasilkan hash password PBKDF2
            String passwordHash =
                PasswordHasher.hashPassword(password);

            String sql =
                "INSERT INTO users "
                + "(username, password_hash, status_akun, role) "
                + "VALUES (?, ?, 'AKTIF', ?)";

            try (
                Connection conn =
                    DatabaseConnection.getConnection();

                PreparedStatement ps =
                    conn.prepareStatement(sql)
            ) {

                ps.setString(1, username);
                ps.setString(2, passwordHash);
                ps.setString(3, role);

                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(
                this,
                "Akun berhasil ditambahkan!"
            );

            tampilkanData();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal menambahkan akun: "
                + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );

        } finally {

            Arrays.fill(password, '\0');
            passwordField.setText("");
        }
    }

    // MENGEDIT AKUN
    private void editAkun() {

        int baris = tabelAkun.getSelectedRow();

        if (baris == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Pilih akun yang ingin diedit terlebih dahulu!"
            );

            return;
        }

        long idUser = Long.parseLong(
            model.getValueAt(baris, 0).toString()
        );

        String usernameLama =
            model.getValueAt(baris, 1).toString();

        String roleLama =
            model.getValueAt(baris, 3).toString();

        String statusLama =
            model.getValueAt(baris, 2).toString();

        JTextField usernameField =
            new JTextField(usernameLama);

        JPasswordField passwordField =
            new JPasswordField();

        String[] roles = {
            "ADMIN",
            "DOSEN",
            "MAHASISWA"
        };

        JComboBox<String> roleBox =
            new JComboBox<>(roles);

        roleBox.setSelectedItem(roleLama);

        Object[] pesan = {
            "Username Baru:",
            usernameField,

            "Password Baru (kosongkan jika tidak diganti):",
            passwordField,

            "Role:",
            roleBox
        };

        int pilihan = JOptionPane.showConfirmDialog(
            this,
            pesan,
            "Edit Akun Pengguna",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (pilihan != JOptionPane.OK_OPTION) {
            return;
        }

        String username =
            usernameField.getText().trim();

        char[] password =
            passwordField.getPassword();

        String role =
            (String) roleBox.getSelectedItem();

        try {

            if (username.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "Username tidak boleh kosong!"
                );

                return;
            }

            // Admin tidak boleh mengubah role akunnya sendiri
            if (idUser == currentUserId
                    && !"ADMIN".equalsIgnoreCase(role)) {

                JOptionPane.showMessageDialog(
                    this,
                    "Role akun Admin yang sedang digunakan "
                    + "tidak boleh diubah!"
                );

                return;
            }

            // Melindungi ADMIN aktif terakhir dari perubahan role
            if ("ADMIN".equalsIgnoreCase(roleLama)
                    && "AKTIF".equalsIgnoreCase(statusLama)
                    && !"ADMIN".equalsIgnoreCase(role)) {

                String sqlCek =
                    "SELECT COUNT(*) FROM users "
                    + "WHERE role = 'ADMIN' "
                    + "AND status_akun = 'AKTIF'";

                try (
                    Connection conn =
                        DatabaseConnection.getConnection();

                    PreparedStatement ps =
                        conn.prepareStatement(sqlCek);

                    ResultSet rs = ps.executeQuery()
                ) {

                    if (rs.next() && rs.getInt(1) <= 1) {

                        JOptionPane.showMessageDialog(
                            this,
                            "Role ADMIN tidak dapat diubah "
                            + "karena merupakan ADMIN aktif terakhir!",
                            "Perlindungan Akun Admin",
                            JOptionPane.WARNING_MESSAGE
                        );

                        return;
                    }

                } catch (Exception e) {

                    JOptionPane.showMessageDialog(
                        this,
                        "Gagal memeriksa akun ADMIN: "
                        + e.getMessage(),
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE
                    );

                    return;
                }
            }

            boolean gantiPassword =
                password.length > 0;

            String passwordHash = null;

            if (gantiPassword) {

                passwordHash =
                    PasswordHasher.hashPassword(password);
            }

            String sql;

            if (gantiPassword) {

                sql = "UPDATE users "
                    + "SET username = ?, "
                    + "password_hash = ?, "
                    + "role = ? "
                    + "WHERE id_user = ?";

            } else {

                sql = "UPDATE users "
                    + "SET username = ?, "
                    + "role = ? "
                    + "WHERE id_user = ?";
            }

            try (
                Connection conn =
                    DatabaseConnection.getConnection();

                PreparedStatement ps =
                    conn.prepareStatement(sql)
            ) {

                ps.setString(1, username);

                if (gantiPassword) {

                    ps.setString(2, passwordHash);
                    ps.setString(3, role);
                    ps.setLong(4, idUser);

                } else {

                    ps.setString(2, role);
                    ps.setLong(3, idUser);
                }

                int hasil = ps.executeUpdate();

                if (hasil > 0) {

                    JOptionPane.showMessageDialog(
                        this,
                        "Data akun berhasil diperbarui!"
                    );

                    tampilkanData();

                } else {

                    JOptionPane.showMessageDialog(
                        this,
                        "Data akun tidak ditemukan!"
                    );
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal mengedit akun: "
                + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );

        } finally {

            Arrays.fill(password, '\0');
            passwordField.setText("");
        }
    }

    // MENGAKTIFKAN ATAU MENONAKTIFKAN AKUN
private void ubahStatusAkun() {

    int baris = tabelAkun.getSelectedRow();

    if (baris == -1) {
        JOptionPane.showMessageDialog(
            this,
            "Pilih akun yang ingin diubah statusnya!"
        );
        return;
    }

    long idUser = Long.parseLong(
        model.getValueAt(baris, 0).toString()
    );

    String username =
        model.getValueAt(baris, 1).toString();

    String statusLama =
        model.getValueAt(baris, 2).toString();

    String role =
        model.getValueAt(baris, 3).toString();

    String statusBaru;

    if ("AKTIF".equalsIgnoreCase(statusLama.trim())) {
        statusBaru = "NONAKTIF";
    } else {
        statusBaru = "AKTIF";
    }

    // Melindungi akun yang sedang digunakan
    if (idUser == currentUserId
            && "NONAKTIF".equals(statusBaru)) {

        JOptionPane.showMessageDialog(
            this,
            "Akun yang sedang digunakan "
            + "tidak boleh dinonaktifkan!"
        );
        return;
    }

    // Memastikan minimal satu ADMIN tetap aktif
    if ("ADMIN".equalsIgnoreCase(role)
            && "NONAKTIF".equals(statusBaru)) {

        String sqlCek =
            "SELECT COUNT(*) FROM users "
            + "WHERE role = 'ADMIN' "
            + "AND status_akun = 'AKTIF'";

        try (
            Connection conn =
                DatabaseConnection.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sqlCek);

            ResultSet rs = ps.executeQuery()
        ) {

            if (rs.next() && rs.getInt(1) <= 1) {

                JOptionPane.showMessageDialog(
                    this,
                    "Akun tidak dapat dinonaktifkan "
                    + "karena merupakan ADMIN aktif terakhir!",
                    "Perlindungan Akun Admin",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal memeriksa akun ADMIN: "
                + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }
    }

    int konfirmasi = JOptionPane.showConfirmDialog(
        this,
        "Apakah kamu yakin ingin mengubah status akun "
        + username + " menjadi " + statusBaru + "?",
        "Konfirmasi Ubah Status",
        JOptionPane.YES_NO_OPTION
    );

    if (konfirmasi != JOptionPane.YES_OPTION) {
        return;
    }

    String sql =
        "UPDATE users SET status_akun = ? "
        + "WHERE id_user = ?";

    try (
        Connection conn =
            DatabaseConnection.getConnection();

        PreparedStatement ps =
            conn.prepareStatement(sql)
    ) {

        ps.setString(1, statusBaru);
        ps.setLong(2, idUser);

        int hasil = ps.executeUpdate();

        if (hasil > 0) {

            JOptionPane.showMessageDialog(
                this,
                "Status akun berhasil diubah menjadi "
                + statusBaru
            );

            tampilkanData();

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Akun tidak ditemukan!"
            );
        }

    } catch (Exception e) {

        JOptionPane.showMessageDialog(
            this,
            "Gagal mengubah status akun: "
            + e.getMessage(),
            "Kesalahan",
            JOptionPane.ERROR_MESSAGE
        );
    }
}

    // MENGHAPUS AKUN
private void hapusAkun() {

    int baris = tabelAkun.getSelectedRow();

    if (baris == -1) {
        JOptionPane.showMessageDialog(
            this,
            "Pilih akun yang ingin dihapus terlebih dahulu!"
        );
        return;
    }

    long idUser = Long.parseLong(
        model.getValueAt(baris, 0).toString()
    );

    String username =
        model.getValueAt(baris, 1).toString();

    String role =
        model.getValueAt(baris, 3).toString();

    // Melindungi akun yang sedang digunakan
    if (idUser == currentUserId) {
        JOptionPane.showMessageDialog(
            this,
            "Akun yang sedang digunakan tidak boleh dihapus!"
        );
        return;
    }

    // Melindungi seluruh akun ADMIN
    if ("ADMIN".equalsIgnoreCase(role)) {
        JOptionPane.showMessageDialog(
            this,
            "Akun dengan role ADMIN tidak boleh dihapus!"
        );
        return;
    }

    int konfirmasi = JOptionPane.showConfirmDialog(
        this,
        "Apakah kamu yakin ingin menghapus akun "
        + username + "?",
        "Konfirmasi Hapus Akun",
        JOptionPane.YES_NO_OPTION
    );

    if (konfirmasi != JOptionPane.YES_OPTION) {
        return;
    }

    try (Connection conn =
            DatabaseConnection.getConnection()) {

        conn.setAutoCommit(false);

        try {

            // Mengunci akun selama pemeriksaan
            String sqlKunci =
                "SELECT id_user FROM users "
                + "WHERE id_user = ? FOR UPDATE";

            try (
                PreparedStatement ps =
                    conn.prepareStatement(sqlKunci)
            ) {

                ps.setLong(1, idUser);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        conn.rollback();

                        JOptionPane.showMessageDialog(
                            this,
                            "Akun tidak ditemukan!"
                        );

                        return;
                    }
                }
            }

            // Memeriksa relasi dengan tabel akademik
            String sqlRelasi = """
                SELECT
                    (SELECT COUNT(*) FROM dosen
                     WHERE id_user = ?) AS relasi_dosen,

                    (SELECT COUNT(*) FROM mahasiswa
                     WHERE id_user = ?) AS relasi_mahasiswa,

                    (SELECT COUNT(*) FROM nilai
                     WHERE diperbarui_oleh = ?) AS relasi_nilai,

                    (SELECT COUNT(*) FROM riwayat_aktivitas
                     WHERE id_user = ?) AS relasi_aktivitas,

                    (SELECT COUNT(*) FROM riwayat_perubahan
                     WHERE id_user = ?) AS relasi_perubahan
                """;

            boolean memilikiRelasi = false;

            try (
                PreparedStatement ps =
                    conn.prepareStatement(sqlRelasi)
            ) {

                for (int i = 1; i <= 5; i++) {
                    ps.setLong(i, idUser);
                }

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        for (int i = 1; i <= 5; i++) {

                            if (rs.getLong(i) > 0) {
                                memilikiRelasi = true;
                                break;
                            }
                        }
                    }
                }
            }

            // Menolak penghapusan akun yang masih memiliki relasi
            if (memilikiRelasi) {

                conn.rollback();

                JOptionPane.showMessageDialog(
                    this,
                    "Akun tidak dapat dihapus karena masih "
                    + "memiliki relasi dengan data akademik "
                    + "atau riwayat aktivitas.\n\n"
                    + "Gunakan fitur nonaktifkan akun "
                    + "agar riwayat tetap tersimpan.",
                    "Penghapusan Akun Ditolak",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            // Menghapus akun jika tidak memiliki relasi
            String sqlHapus =
                "DELETE FROM users WHERE id_user = ?";

            try (
                PreparedStatement ps =
                    conn.prepareStatement(sqlHapus)
            ) {

                ps.setLong(1, idUser);

                int hasil = ps.executeUpdate();

                if (hasil > 0) {

                    conn.commit();

                    JOptionPane.showMessageDialog(
                        this,
                        "Akun berhasil dihapus!"
                    );

                    tampilkanData();

                } else {

                    conn.rollback();

                    JOptionPane.showMessageDialog(
                        this,
                        "Akun tidak ditemukan!"
                    );
                }
            }

        } catch (Exception e) {

            conn.rollback();
            throw e;
        }

    } catch (Exception e) {

        JOptionPane.showMessageDialog(
            this,
            "Gagal menghapus akun: "
            + e.getMessage(),
            "Kesalahan",
            JOptionPane.ERROR_MESSAGE
        );
    }
}

// Penutup class DataAkunFrame
}