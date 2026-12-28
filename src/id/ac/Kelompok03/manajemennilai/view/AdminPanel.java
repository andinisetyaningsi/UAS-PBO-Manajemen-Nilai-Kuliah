
package id.ac.kelompok03.manajemennilai.view;

import id.ac.kelompok03.manajemennilai.service.AdminService;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;

public class AdminPanel extends JPanel {

    private final String role;
    private final Runnable home;
    private final Map<String, JTable> tables = new HashMap<>();
    private final JLabel[] counts = new JLabel[4];

    public AdminPanel(String role) {
        this(role, () -> {});
    }

    public AdminPanel(String role, Runnable home) {
        super(new CardLayout());
        this.role = role;
        this.home = home;

        add(dashboard(), "Dashboard");

        for (String name : AdminService.menu()) {
            if (!name.equals("Dashboard")) {
                add(page(name), name);
            }
        }

        refreshCounts();
    }

    public void showPage(String name) {
        if (!AdminService.menu().contains(name)) return;

        ((CardLayout) getLayout()).show(this, name);

        if (name.equals("Dashboard")) {
            refreshCounts();
        } else {
            load(name);
        }
    }

    private JPanel dashboard() {
        JPanel outer = new JPanel(new BorderLayout(12, 12));
        outer.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        outer.add(
                new JLabel("Ringkasan data akademik", SwingConstants.CENTER),
                BorderLayout.NORTH
        );

        JPanel grid = new JPanel(new GridLayout(2, 2, 15, 15));

        String[] names = {
                "Total Mahasiswa",
                "Total Dosen",
                "Total Mata Kuliah",
                "Total Semester"
        };

        for (int i = 0; i < 4; i++) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBorder(BorderFactory.createTitledBorder(names[i]));

            counts[i] = new JLabel("-", SwingConstants.CENTER);
            counts[i].setFont(new Font("SansSerif", Font.BOLD, 32));

            card.add(counts[i]);
            grid.add(card);
        }

        outer.add(grid);
        return outer;
    }

    private void refreshCounts() {
        try {
            long[] n = AdminService.counts(role);

            for (int i = 0; i < 4; i++) {
                counts[i].setText("" + n[i]);
            }
        } catch (Exception e) {
            for (JLabel l : counts) {
                l.setText("-");
            }
            error(e);
        }
    }

    private JPanel page(String name) {
        var m = AdminService.info(name, role);
        boolean read = m.tabel().isEmpty();

        String[] headers;

        if (read) {
            headers = m.label();
        } else {
            headers = new String[m.label().length + 1];
            headers[0] = "ID";
            System.arraycopy(m.label(), 0, headers, 1, m.label().length);
        }

        DefaultTableModel model = new DefaultTableModel(headers, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tables.put(name, table);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel top = new JPanel(new BorderLayout());
        top.add(new JLabel(name), BorderLayout.WEST);

        JTextField search = new JTextField(22);
        top.add(search, BorderLayout.EAST);

        root.add(top, BorderLayout.NORTH);
        root.add(new JScrollPane(table));

        TableRowSorter<TableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        search.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {
                    void filter() {
                        sorter.setRowFilter(
                                RowFilter.regexFilter(
                                        "(?iu)" + java.util.regex.Pattern.quote(search.getText())
                                )
                        );
                    }

                    public void insertUpdate(javax.swing.event.DocumentEvent e) {
                        filter();
                    }

                    public void removeUpdate(javax.swing.event.DocumentEvent e) {
                        filter();
                    }

                    public void changedUpdate(javax.swing.event.DocumentEvent e) {
                        filter();
                    }
                }
        );

        JPanel buttons = new JPanel();

        if (!read) {
            JButton add = new JButton("Tambah");
            JButton edit = new JButton("Ubah");
            JButton del = new JButton("Hapus");

            buttons.add(add);
            buttons.add(edit);
            buttons.add(del);

            add.addActionListener(e -> edit(name, null));

            edit.addActionListener(e -> {
                int row = selected(table);

                if (row >= 0) {
                    Object[] data = new Object[model.getColumnCount()];

                    for (int i = 0; i < data.length; i++) {
                        data[i] = model.getValueAt(row, i);
                    }

                    edit(name, data);
                }
            });

            del.addActionListener(e -> {
                int row = selected(table);

                if (row >= 0 &&
                        JOptionPane.showConfirmDialog(
                                this,
                                "Hapus data ini?",
                                "Konfirmasi",
                                JOptionPane.YES_NO_OPTION
                        ) == JOptionPane.YES_OPTION) {

                    try {
                        AdminService.hapus(
                                name,
                                role,
                                toLong(model.getValueAt(row, 0))
                        );

                        load(name);
                    } catch (Exception ex) {
                        error(ex);
                    }
                }
            });
        }

        JButton refresh = new JButton("Muat ulang");
        refresh.addActionListener(e -> load(name));
        buttons.add(refresh);

        root.add(buttons, BorderLayout.SOUTH);

        return root;
    }

    private int selected(JTable t) {
        int r = t.getSelectedRow();

        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris terlebih dahulu.");
            return -1;
        }

        return t.convertRowIndexToModel(r);
    }

    private void load(String name) {
        JTable t = tables.get(name);
        if (t == null) return;

        DefaultTableModel model = (DefaultTableModel) t.getModel();

        try {
            var rows = AdminService.baca(name, role);
            model.setRowCount(0);

            for (Object[] row : rows) {
                model.addRow(row);
            }
        } catch (Exception e) {
            error(e);
        }
    }

    private void edit(String name, Object[] old) {

        // ID profil yang sedang diedit.
        Long currentProfileId = old == null
                ? null
                : toLong(old[0]);

        var m = AdminService.info(name, role);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

        java.util.List<JComponent> fields = new ArrayList<>();
        java.util.List<Map<Long, String>> maps = new ArrayList<>();

        try {
            for (int i = 0; i < m.label().length; i++) {

                String type = m.tipe()[i];
                JComponent field;
                Map<Long, String> map = null;

                if (type.startsWith("user")) {

                    // Akun profil saat ini tetap bisa dipilih ketika edit.
                    map = AdminService.akun(type, role, currentProfileId);

                    JComboBox<String> cb = new JComboBox<>(
                            map.values().toArray(new String[0])
                    );

                    field = cb;

                } else if (type.equals("periode") || type.equals("status")) {

                    String[] opts = type.equals("periode")
                            ? new String[]{"GANJIL", "GENAP", "PENDEK"}
                            : new String[]{"AKTIF", "SELESAI", "AKAN_DATANG"};

                    field = new JComboBox<>(opts);

                } else {
                    field = new JTextField();
                }

                if (old != null && old[i + 1] != null) {

                    String v = old[i + 1].toString();

                    if (field instanceof JTextField t) {
                        t.setText(v);

                    } else if (map != null) {
                        ((JComboBox<?>) field).setSelectedItem(
                                map.get(toLong(old[i + 1]))
                        );

                    } else {
                        ((JComboBox<?>) field).setSelectedItem(v);
                    }
                }

                form.add(new JLabel(
                        m.label()[i] +
                                (type.equals("date") ? " (YYYY-MM-DD)" : "")
                ));

                form.add(field);

                fields.add(field);
                maps.add(map);
            }

            while (true) {

                int result = JOptionPane.showConfirmDialog(
                        this,
                        form,
                        old == null ? "Tambah " + name : "Ubah " + name,
                        JOptionPane.OK_CANCEL_OPTION
                );

                if (result != JOptionPane.OK_OPTION) return;

                try {
                    String[] values = new String[fields.size()];

                    for (int i = 0; i < values.length; i++) {

                        JComponent f = fields.get(i);

                        if (f instanceof JTextField t) {
                            values[i] = t.getText();

                        } else if (maps.get(i) != null) {

                            String item = (String) ((JComboBox<?>) f).getSelectedItem();

                            if (item == null) {
                                throw new IllegalArgumentException(
                                        "Tidak ada akun aktif dengan peran sesuai. Hubungi pengelola akun."
                                );
                            }

                            values[i] = maps.get(i).entrySet()
                                    .stream()
                                    .filter(e -> e.getValue().equals(item))
                                    .findFirst()
                                    .orElseThrow()
                                    .getKey()
                                    .toString();

                        } else {
                            values[i] = String.valueOf(
                                    ((JComboBox<?>) f).getSelectedItem()
                            );
                        }
                    }

                    AdminService.simpan(
                            name,
                            role,
                            old == null ? null : toLong(old[0]),
                            values
                    );

                    load(name);
                    return;

                } catch (Exception ex) {
                    error(ex);
                }
            }

        } catch (Exception ex) {
            error(ex);
        }
    }private Long toLong(Object value) {
    if (value == null) {
        return null;
    }

    if (value instanceof Number number) {
        return number.longValue();
    }

    return Long.valueOf(value.toString());
}
    private void error(Exception e) {
        String msg = e.getMessage();

        if (e instanceof java.sql.SQLException sql) {
            switch (sql.getErrorCode()) {
                case 1062:
                    msg = "Data duplikat. Periksa NIM, NIDN, kode mata kuliah, "
                            + "atau kombinasi semester.";
                    break;

                case 1451:
                    msg = "Data tidak dapat dihapus karena masih digunakan "
                            + "oleh data akademik lain.";
                    break;

                case 1452:
                    msg = "Data tidak dapat disimpan karena relasi yang dipilih "
                            + "tidak ditemukan.";
                    break;

                default:
                    msg = "Kesalahan database: " + sql.getMessage();
                    break;
            }
        }

        if (msg == null || msg.isBlank()) {
            msg = "Terjadi kesalahan. Silakan periksa kembali data.";
        }

        JOptionPane.showMessageDialog(
                this,
                msg,
                "Pemeriksaan",
                JOptionPane.WARNING_MESSAGE
        );
    }
}    