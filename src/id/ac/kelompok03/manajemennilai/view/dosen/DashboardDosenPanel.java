package id.ac.kelompok03.manajemennilai.view.dosen;
import id.ac.kelompok03.manajemennilai.service.NilaiService;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
public class DashboardDosenPanel extends JPanel {
    private final JTextField tugas = new JTextField(4), uts = new JTextField(4), uas = new JTextField(4), alasan = new JTextField(14);
    private final JButton simpan = new JButton("Simpan Draft"), ubah = new JButton("Ubah Nilai"), publikasi = new JButton("Publikasikan"),
        buka = new JButton("Buka Kembali"), riwayat = new JButton("Riwayat");
    private record Kelas(int id, String nama) {
        @Override public String toString() { return nama; }
    }
    private final JComboBox<Kelas> pilihKelas = new JComboBox<>();
    private final JLabel ringkasan = new JLabel();
    private final DefaultTableModel model = model("ID", "Kelas", "NIM", "Nama", "Tugas", "UTS", "UAS", "Akhir", "Status");
    private final JTable tabel = new JTable(model);

    private interface Aksi { void run(int peserta) throws Exception; }
    private final NilaiService service;

    public DashboardDosenPanel(int idUser) {
        super(new BorderLayout());
        service = new NilaiService(idUser);
        var form = new JPanel();
        form.add(new JLabel("Tugas")); form.add(tugas); form.add(new JLabel("UTS")); form.add(uts);
        form.add(new JLabel("UAS")); form.add(uas); form.add(new JLabel("Alasan")); form.add(alasan);
        var aksi = new JPanel();
        for (var b : new JButton[]{simpan, ubah, publikasi, buka, riwayat}) aksi.add(b);
        var bawah = new JPanel(new GridLayout(2, 1));
        bawah.add(form); bawah.add(aksi);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setAutoCreateRowSorter(true); // klik judul kolom Kelas untuk mengelompokkan
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int r = tabel.getSelectedRow();
            if (r < 0) return;
            JTextField[] f = {tugas, uts, uas};
            for (int i = 0; i < 3; i++) {
                Object v = tabel.getValueAt(r, 4 + i);
                f[i].setText(v == null ? "" : v.toString());
            }
            alasan.setText("");
        });
        var atas = new JPanel(new GridLayout(2, 1));
        var baris = new JPanel();
        baris.add(new JLabel("Mata Kuliah Diampu")); baris.add(pilihKelas);
        atas.add(ringkasan); atas.add(baris);
        add(atas, BorderLayout.NORTH); add(new JScrollPane(tabel)); add(bawah, BorderLayout.SOUTH);
        simpan.addActionListener(e -> jalankan(id ->
            service.simpanNilai(id, tugas.getText(), uts.getText(), uas.getText(), alasan.getText())));
        ubah.addActionListener(e -> jalankan(id ->
            service.ubahNilai(id, tugas.getText(), uts.getText(), uas.getText(), alasan.getText())));
        publikasi.addActionListener(e -> jalankan(id -> service.publikasikanNilai(id)));
        buka.addActionListener(e -> jalankan(id -> service.bukaKembali(id, alasan.getText())));
        riwayat.addActionListener(e -> {
            Integer id = idTerpilih();
            if (id == null) { pesan("Pilih mahasiswa dulu."); return; }
            try { tampilkanRiwayat(service.riwayat(id)); } catch (Exception ex) { pesan(ex.getMessage()); }
        });
        tampilkanMenuDosen();
        pilihKelas.addActionListener(e -> muat());
    }
    public void tampilkanMenuDosen() {
        try {
            pilihKelas.removeAllItems();
            for (Object[] k : service.kelasDiampu())
                pilihKelas.addItem(new Kelas(((Number) k[0]).intValue(), k[1].toString()));
        } catch (Exception ex) { pesan(ex.getMessage()); }
        muat();
    }
    private void jalankan(Aksi aksi) {
        Integer id = idTerpilih();
        if (id == null) { pesan("Pilih mahasiswa dulu."); return; }
        try { aksi.run(id); muat(); pesan("Berhasil."); }
        catch (Exception ex) { pesan(ex.getMessage()); }
    }
    private void muat() {
        Kelas k = (Kelas) pilihKelas.getSelectedItem();
        try {
            isi(service.peserta().stream()
                .filter(x -> k != null && ((Number) x[9]).intValue() == k.id()).toList());
        } catch (Exception ex) { pesan(ex.getMessage()); }
    }
    private static DefaultTableModel model(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }
    private Integer idTerpilih() {
        int r = tabel.getSelectedRow();
        return r < 0 ? null : ((Number) tabel.getValueAt(r, 0)).intValue();
    }
    private void isi(List<Object[]> data) {
        model.setRowCount(0);
        data.forEach(model::addRow);
        long terbit = data.stream().filter(x -> "PUBLISHED".equals(String.valueOf(x[8]))).count();
        long kosong = data.stream().filter(x -> x[8] == null).count();
        ringkasan.setText("Kelas diampu: " + pilihKelas.getItemCount() + " | Kelas terpilih - Published: " + terbit + " | Draft: "
            + (data.size() - terbit - kosong) + " | Belum diinput: " + kosong);
    }
    private void tampilkanRiwayat(List<Object[]> data) {
        var m = model("Waktu", "Tugas lama", "Tugas baru", "UTS lama", "UTS baru", "UAS lama", "UAS baru", "Keterangan", "Pengguna");
        data.forEach(m::addRow);
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTable(m)), "Riwayat Perubahan", JOptionPane.PLAIN_MESSAGE);
    }
    private void pesan(String s) { JOptionPane.showMessageDialog(this, s); }
}
