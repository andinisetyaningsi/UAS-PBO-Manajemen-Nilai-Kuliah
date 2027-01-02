
package id.ac.kelompok03.manajemennilai.view.mahasiswa;

import id.ac.kelompok03.manajemennilai.service.MahasiswaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DashboardMahasiswaPanel extends JPanel {

    private final MahasiswaService service;

    private final Map<String, DefaultTableModel> models =
        new HashMap<>();

    private final Map<String, JLabel> profilLabels =
        new HashMap<>();

    private final JLabel totalKuliah =
        new JLabel("0", SwingConstants.CENTER);

    private final JLabel nilaiTerbit =
        new JLabel("0", SwingConstants.CENTER);

    private final JLabel totalSKS =
        new JLabel("0", SwingConstants.CENTER);

    public DashboardMahasiswaPanel(long idUser) {

        super(new CardLayout());

        service = new MahasiswaService(idUser);

        add(
            halamanDashboard(),
            "Dashboard"
        );

        add(
            halamanTabel(
                "Nilai Akademik",
                new String[]{
                    "Kode MK",
                    "Mata Kuliah",
                    "SKS",
                    "Tahun Ajaran",
                    "Periode",
                    "Tugas",
                    "UTS",
                    "UAS",
                    "Nilai Akhir",
                    "Nilai Huruf",
                    "Tanggal Publikasi"
                }
            ),
            "Nilai Akademik"
        );

        add(
            halamanTabel(
                "Riwayat Nilai",
                new String[]{
                    "Waktu Publikasi",
                    "Kode MK",
                    "Mata Kuliah",
                    "Tahun Ajaran",
                    "Periode",
                    "Tugas",
                    "UTS",
                    "UAS"
                }
            ),
            "Riwayat Nilai"
        );

        add(
            halamanTabel(
                "Transkrip Nilai",
                new String[]{
                    "Kode MK",
                    "Mata Kuliah",
                    "SKS",
                    "Tahun Ajaran",
                    "Periode",
                    "Nilai Akhir",
                    "Nilai Huruf"
                }
            ),
            "Transkrip Nilai"
        );

        add(
            halamanProfil(),
            "Profil"
        );

        showPage("Dashboard");
    }

    // DASHBOARD UTAMA
    private JPanel halamanDashboard() {

        JPanel panel =
            new JPanel(new BorderLayout(15, 20));

        panel.setBorder(
            BorderFactory.createEmptyBorder(
                30, 30, 30, 30
            )
        );

        JLabel judul = new JLabel(
            "Ringkasan Akademik"
        );

        judul.setFont(
            new Font("Arial", Font.BOLD, 22)
        );

        JLabel keterangan = new JLabel(
            "Berikut ringkasan aktivitas akademik Anda."
        );

        keterangan.setForeground(Color.GRAY);

        JPanel atas = new JPanel();

        atas.setLayout(
            new BoxLayout(atas, BoxLayout.Y_AXIS)
        );

        atas.add(judul);
        atas.add(Box.createVerticalStrut(10));
        atas.add(keterangan);

        JPanel cards =
            new JPanel(new GridLayout(1, 3, 15, 15));

        cards.add(
            kartu(
                "Mata Kuliah Diikuti",
                totalKuliah
            )
        );

        cards.add(
            kartu(
                "Nilai Dipublikasikan",
                nilaiTerbit
            )
        );

        cards.add(
            kartu(
                "Total SKS Nilai Terbit",
                totalSKS
            )
        );

        panel.add(
            atas,
            BorderLayout.NORTH
        );

        panel.add(
            cards,
            BorderLayout.CENTER
        );

        return panel;
    }

    // MEMBUAT KARTU RINGKASAN
    private JPanel kartu(
            String judul,
            JLabel nilai
    ) {

        JPanel panel =
            new JPanel(new BorderLayout(10, 15));

        panel.setBackground(Color.WHITE);

        panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(220, 225, 230)
                ),
                BorderFactory.createEmptyBorder(
                    20, 15, 20, 15
                )
            )
        );

        JLabel label = new JLabel(
            judul,
            SwingConstants.CENTER
        );

        label.setFont(
            new Font("Arial", Font.BOLD, 15)
        );

        nilai.setFont(
            new Font("Arial", Font.BOLD, 28)
        );

        panel.add(
            label,
            BorderLayout.NORTH
        );

        panel.add(
            nilai,
            BorderLayout.CENTER
        );

        return panel;
    }

    // MEMBUAT HALAMAN TABEL
    private JPanel halamanTabel(
            String nama,
            String[] kolom
    ) {

        JPanel panel =
            new JPanel(new BorderLayout(10, 10));

        panel.setBorder(
            BorderFactory.createEmptyBorder(
                20, 20, 20, 20
            )
        );

        JLabel judul = new JLabel(nama);

        judul.setFont(
            new Font("Arial", Font.BOLD, 20)
        );

        DefaultTableModel model =
            new DefaultTableModel(kolom, 0) {

                @Override
                public boolean isCellEditable(
                        int row,
                        int column
                ) {
                    return false;
                }
            };

        JTable tabel = new JTable(model);

        tabel.setAutoCreateRowSorter(true);

        tabel.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        tabel.setFillsViewportHeight(true);

        tabel.getTableHeader().setReorderingAllowed(false);

        models.put(nama, model);

        panel.add(
            judul,
            BorderLayout.NORTH
        );

        panel.add(
            new JScrollPane(tabel),
            BorderLayout.CENTER
        );

        return panel;
    }

    // HALAMAN PROFIL
    private JPanel halamanProfil() {

        JPanel panel =
            new JPanel(new BorderLayout(15, 15));

        panel.setBorder(
            BorderFactory.createEmptyBorder(
                25, 30, 25, 30
            )
        );

        JLabel judul =
            new JLabel("Profil Mahasiswa");

        judul.setFont(
            new Font("Arial", Font.BOLD, 21)
        );

        JPanel data =
            new JPanel(new GridLayout(5, 2, 15, 20));

        data.setBorder(
            BorderFactory.createEmptyBorder(
                20, 10, 20, 10
            )
        );

        String[] namaField = {
            "NIM",
            "Nama Lengkap",
            "Program Studi",
            "Angkatan",
            "Email"
        };

        for (String nama : namaField) {

            JLabel label = new JLabel(nama);

            label.setFont(
                new Font("Arial", Font.BOLD, 14)
            );

            JLabel isi = new JLabel("-");

            profilLabels.put(nama, isi);

            data.add(label);
            data.add(isi);
        }

        panel.add(
            judul,
            BorderLayout.NORTH
        );

        panel.add(
            data,
            BorderLayout.CENTER
        );

        return panel;
    }

    // MENAMPILKAN HALAMAN SESUAI MENU
    public void showPage(String menu) {

        List<String> menuMahasiswa = List.of(
            "Dashboard",
            "Nilai Akademik",
            "Riwayat Nilai",
            "Transkrip Nilai",
            "Profil"
        );

        if (!menuMahasiswa.contains(menu)) {
            return;
        }

        CardLayout layout =
            (CardLayout) getLayout();

        layout.show(this, menu);

        try {

            switch (menu) {

                case "Dashboard":
                    muatRingkasan();
                    break;

                case "Nilai Akademik":
                    muatNilaiAkademik();
                    break;

                case "Riwayat Nilai":
                    muatRiwayat();
                    break;

                case "Transkrip Nilai":
                    muatTranskrip();
                    break;

                case "Profil":
                    muatProfil();
                    break;

                default:
                    break;
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat halaman: " + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // MEMUAT RINGKASAN
    private void muatRingkasan()
            throws SQLException {

        long[] data = service.ringkasan();

        totalKuliah.setText(
            String.valueOf(data[0])
        );

        nilaiTerbit.setText(
            String.valueOf(data[1])
        );

        totalSKS.setText(
            String.valueOf(data[2])
        );
    }

    // MEMUAT NILAI AKADEMIK
    private void muatNilaiAkademik()
            throws SQLException {

        isiTabel(
            "Nilai Akademik",
            service.nilaiAkademik()
        );
    }

    // MEMUAT RIWAYAT NILAI
    private void muatRiwayat()
            throws SQLException {

        isiTabel(
            "Riwayat Nilai",
            service.riwayatNilai()
        );
    }

    // MEMUAT TRANSKRIP
    private void muatTranskrip()
            throws SQLException {

        isiTabel(
            "Transkrip Nilai",
            service.transkrip()
        );
    }

    // MEMUAT PROFIL
    private void muatProfil()
            throws SQLException {

        Object[] data = service.profil();

        profilLabels.get("NIM").setText(
            teks(data[0])
        );

        profilLabels.get("Nama Lengkap").setText(
            teks(data[1])
        );

        profilLabels.get("Program Studi").setText(
            teks(data[2])
        );

        profilLabels.get("Angkatan").setText(
            teks(data[3])
        );

        profilLabels.get("Email").setText(
            teks(data[4])
        );
    }

    // MENGISI TABEL
    private void isiTabel(
            String nama,
            List<Object[]> data
    ) {

        DefaultTableModel model =
            models.get(nama);

        model.setRowCount(0);

        for (Object[] baris : data) {

            Object[] tampil =
                new Object[baris.length];

            for (int i = 0; i < baris.length; i++) {
                tampil[i] = baris[i] == null
                    ? "-"
                    : baris[i];
            }

            model.addRow(tampil);
        }
    }

    private String teks(Object nilai) {

        if (nilai == null) {
            return "-";
        }

        return nilai.toString();
    }
}
