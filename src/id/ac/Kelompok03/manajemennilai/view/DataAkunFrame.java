package id.ac.Kelompok03.manajemennilai.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import id.ac.Kelompok03.manajemennilai.config.DatabaseConnection;

public class DataAkunFrame extends JFrame {

    private JTable tabelAkun;
    private DefaultTableModel model;

    public DataAkunFrame() {

        setTitle("Data Akun Pengguna");
        setSize(950, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel judul = new JLabel("DATA AKUN PENGGUNA");
        judul.setFont(new Font("Arial", Font.BOLD, 20));
        judul.setForeground(Color.BLACK);

        String[] kolom = {
            "ID User", "Username", "Status Akun", "Role"
        };

        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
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
        tabelAkun.setSelectionForeground(Color.BLACK);

        tabelAkun.getTableHeader().setBackground(
            new Color(28, 48, 78)
        );
        tabelAkun.getTableHeader().setForeground(Color.WHITE);
        tabelAkun.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        JScrollPane scrollPane = new JScrollPane(tabelAkun);

        // TOMBOL
        JButton tombolTambah = new JButton("Tambah Akun");
        JButton tombolEdit = new JButton("Edit Akun");
        JButton tombolStatus = new JButton("Aktif/Nonaktifkan");
        JButton tombolHapus = new JButton("Hapus Akun");
        JButton tombolMuat = new JButton("Muat Ulang Data");

        tombolTambah.addActionListener(e -> tambahAkun());
        tombolEdit.addActionListener(e -> editAkun());
        tombolStatus.addActionListener(e -> ubahStatusAkun());
        tombolHapus.addActionListener(e -> hapusAkun());
        tombolMuat.addActionListener(e -> tampilkanData());

        JPanel panelTombol = new JPanel();

        panelTombol.add(tombolTambah);
        panelTombol.add(tombolEdit);
        panelTombol.add(tombolStatus);
        panelTombol.add(tombolHapus);
        panelTombol.add(tombolMuat);

        panel.add(judul, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(panelTombol, BorderLayout.SOUTH);

        add(panel);

        tampilkanData();
    }

    // MENAMPILKAN DATA AKUN
    private void tampilkanData() {

        model.setRowCount(0);

        String sql = "SELECT id_user, username, status_akun, role "
                   + "FROM tabel_users ORDER BY id_user";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Object[] baris = {
                    rs.getInt("id_user"),
                    rs.getString("username"),
                    rs.getString("status_akun"),
                    rs.getString("role")
                };

                model.addRow(baris);
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal mengambil data akun: " + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // MENAMBAHKAN AKUN BARU
    private void tambahAkun() {

        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        String[] roles = {
            "ADMIN", "DOSEN", "MAHASISWA"
        };

        JComboBox<String> roleBox = new JComboBox<>(roles);

        Object[] pesan = {
            "Username:", usernameField,
            "Password:", passwordField,
            "Role:", roleBox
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

        String username = usernameField.getText().trim();
        String password =
            new String(passwordField.getPassword());

        String role = (String) roleBox.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Username dan password wajib diisi!"
            );

            return;
        }

        String sql = "INSERT INTO tabel_users "
                   + "(username, password_hash, status_akun, role) "
                   + "VALUES (?, SHA2(?, 256), 'AKTIF', ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, role);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this,
                "Akun berhasil ditambahkan!"
            );

            tampilkanData();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal menambahkan akun: " + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );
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

        int idUser = Integer.parseInt(
            model.getValueAt(baris, 0).toString()
        );

        String usernameLama =
            model.getValueAt(baris, 1).toString();

        String roleLama =
            model.getValueAt(baris, 3).toString();

        JTextField usernameField =
            new JTextField(usernameLama);

        JPasswordField passwordField =
            new JPasswordField();

        String[] roles = {
            "ADMIN", "DOSEN", "MAHASISWA"
        };

        JComboBox<String> roleBox =
            new JComboBox<>(roles);

        roleBox.setSelectedItem(roleLama);

        Object[] pesan = {
            "Username Baru:", usernameField,
            "Password Baru (kosongkan jika tidak diganti):",
            passwordField,
            "Role:", roleBox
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

        String username = usernameField.getText().trim();

        String password =
            new String(passwordField.getPassword());

        String role = (String) roleBox.getSelectedItem();

        if (username.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Username tidak boleh kosong!"
            );

            return;
        }

        String sql;

        if (password.isEmpty()) {

            sql = "UPDATE tabel_users "
                + "SET username = ?, role = ? "
                + "WHERE id_user = ?";

        } else {

            sql = "UPDATE tabel_users "
                + "SET username = ?, "
                + "password_hash = SHA2(?, 256), "
                + "role = ? "
                + "WHERE id_user = ?";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            if (password.isEmpty()) {

                ps.setString(2, role);
                ps.setInt(3, idUser);

            } else {

                ps.setString(2, password);
                ps.setString(3, role);
                ps.setInt(4, idUser);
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

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal mengedit akun: " + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );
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

        int idUser = Integer.parseInt(
            model.getValueAt(baris, 0).toString()
        );

        String username =
            model.getValueAt(baris, 1).toString();

        String statusLama =
            model.getValueAt(baris, 2).toString();

        String statusBaru;

        if ("AKTIF".equalsIgnoreCase(statusLama.trim())) {
            statusBaru = "NONAKTIF";
        } else {
            statusBaru = "AKTIF";
        }

        if ("admin".equalsIgnoreCase(username)
                && "NONAKTIF".equals(statusBaru)) {

            JOptionPane.showMessageDialog(
                this,
                "Akun admin utama tidak boleh dinonaktifkan!"
            );

            return;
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

        String sql = "UPDATE tabel_users "
                   + "SET status_akun = ? "
                   + "WHERE id_user = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, statusBaru);
            ps.setInt(2, idUser);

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
                "Gagal mengubah status akun: " + e.getMessage(),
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

        int idUser = Integer.parseInt(
            model.getValueAt(baris, 0).toString()
        );

        String username =
            model.getValueAt(baris, 1).toString();

        String role =
            model.getValueAt(baris, 3).toString();

        // Melindungi akun ADMIN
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

        String sql = "DELETE FROM tabel_users WHERE id_user = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUser);

            int hasil = ps.executeUpdate();

            if (hasil > 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Akun berhasil dihapus!"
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
                "Gagal menghapus akun: " + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}