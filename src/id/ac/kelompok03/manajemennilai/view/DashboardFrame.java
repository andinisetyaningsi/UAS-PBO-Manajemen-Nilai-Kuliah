
package id.ac.kelompok03.manajemennilai.view;

import id.ac.kelompok03.manajemennilai.service.AuthService.UserSession;
import id.ac.kelompok03.manajemennilai.service.AdminService;
import id.ac.kelompok03.manajemennilai.view.dosen.DashboardDosenPanel;
import id.ac.kelompok03.manajemennilai.view.mahasiswa.DashboardMahasiswaPanel;

import javax.swing.*;

import java.awt.*;
import java.util.List;
import java.util.Locale;

public class DashboardFrame extends JFrame {

    private final long idUser;
    private final String namaPengguna;
    private final String peran;

    private JLabel pageTitle;
    private JPanel contentPanel;

    private AdminPanel adminPanel;
    private DataAkunFrame dataAkunFrame;
    private DashboardDosenPanel dosenPanel;
    private DashboardMahasiswaPanel mahasiswaPanel;

    private JButton activeMenuButton;


    // CONSTRUCTOR
    public DashboardFrame(UserSession session) {

        if (session == null
                || session.username() == null
                || session.role() == null) {

            throw new IllegalArgumentException(
                "Sesi pengguna tidak valid."
            );
        }

        this.idUser = session.idUser();
        this.namaPengguna = session.username();

        this.peran = session.role().toUpperCase(
            Locale.ROOT
        );

        if (idUser <= 0) {
            throw new IllegalArgumentException(
                "ID pengguna tidak valid."
            );
        }

        setTitle("Aplikasi Manajemen Nilai Kuliah");

        setSize(1150, 700);

        setMinimumSize(
            new Dimension(950, 600)
        );

        setDefaultCloseOperation(
            JFrame.EXIT_ON_CLOSE
        );

        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        add(
            createSidebar(),
            BorderLayout.WEST
        );

        add(
            createMainPanel(),
            BorderLayout.CENTER
        );

        showPage("Dashboard");
    }


    // MENGATUR TAMPILAN TOMBOL MENU
    private void updateMenuButtonStyle(JButton button) {

        Color warna;

        if (button.getModel().isPressed()) {

            warna = new Color(22, 45, 72);

        } else if (button == activeMenuButton) {

            warna = new Color(36, 91, 160);

        } else if (button.getModel().isRollover()) {

            warna = new Color(53, 83, 120);

        } else {

            warna = new Color(38, 64, 98);
        }

        button.setBackground(warna);

        button.setForeground(Color.WHITE);
    }


    // MENGGANTI MENU YANG AKTIF
    private void setActiveMenuButton(JButton button) {

        JButton sebelumnya = activeMenuButton;

        activeMenuButton = button;

        if (sebelumnya != null) {
            updateMenuButtonStyle(sebelumnya);
        }

        updateMenuButtonStyle(button);
    }


    // MENGATUR TAMPILAN TOMBOL KELUAR
    private void updateLogoutButtonStyle(JButton button) {

        Color warna;

        if (button.getModel().isPressed()) {

            warna = new Color(135, 40, 40);

        } else if (button.getModel().isRollover()) {

            warna = new Color(195, 65, 65);

        } else {

            warna = new Color(170, 55, 55);
        }

        button.setBackground(warna);

        button.setForeground(Color.WHITE);
    }


    // MENGAMBIL MENU BERDASARKAN ROLE
    private List<String> getMenus() {

        switch (peran) {

            case "ADMIN":

                return List.of(
                    "Dashboard",
                    "Data Mahasiswa",
                    "Data Dosen",
                    "Data Mata Kuliah",
                    "Semester Akademik",
                    "Rekapitulasi Nilai",
                    "Riwayat Aktivitas",
                    "Pengaturan Akun"
                );

            case "DOSEN":

                return List.of(
                    "Dashboard",
                    "Mata Kuliah Diampu",
                    "Input Nilai",
                    "Edit Nilai",
                    "Riwayat Perubahan",
                    "Publikasi Nilai"
                );

            case "MAHASISWA":

                return List.of(
                    "Dashboard",
                    "Nilai Akademik",
                    "Riwayat Nilai",
                    "Transkrip Nilai",
                    "Profil"
                );

            default:

                throw new IllegalArgumentException(
                    "Peran pengguna tidak dikenali."
                );
        }
    }


    // MEMBUAT SIDEBAR
    private JPanel createSidebar() {

        JPanel sidebar = new JPanel(
            new BorderLayout()
        );

        sidebar.setBackground(
            new Color(28, 48, 78)
        );

        sidebar.setPreferredSize(
            new Dimension(245, 0)
        );

        // JUDUL APLIKASI
        JLabel brand = new JLabel(
            "<html><center>MANAJEMEN<br>"
            + "NILAI KULIAH</center></html>",
            SwingConstants.CENTER
        );

        brand.setForeground(Color.WHITE);

        brand.setFont(
            new Font("Arial", Font.BOLD, 19)
        );

        brand.setBorder(
            BorderFactory.createEmptyBorder(
                25, 10, 25, 10
            )
        );

        // PANEL MENU
        JPanel menuPanel = new JPanel();

        menuPanel.setBackground(
            new Color(28, 48, 78)
        );

        menuPanel.setLayout(
            new BoxLayout(
                menuPanel,
                BoxLayout.Y_AXIS
            )
        );

        // MEMBUAT TOMBOL MENU
        for (String menu : getMenus()) {

            JButton menuButton = new JButton(menu);

            menuButton.setMaximumSize(
                new Dimension(
                    Integer.MAX_VALUE,
                    45
                )
            );

            menuButton.setFont(
                new Font("Arial", Font.BOLD, 13)
            );

            menuButton.setForeground(Color.WHITE);

            menuButton.setBackground(
                new Color(38, 64, 98)
            );

            menuButton.setOpaque(true);

            menuButton.setContentAreaFilled(true);

            menuButton.setBorderPainted(false);

            menuButton.setFocusPainted(false);

            menuButton.setRolloverEnabled(true);

            menuButton.setBorder(
                BorderFactory.createEmptyBorder(
                    10, 20, 10, 10
                )
            );

            menuButton.setHorizontalAlignment(
                SwingConstants.LEFT
            );

            // DASHBOARD AKTIF PERTAMA KALI
            if (menu.equals("Dashboard")) {
                activeMenuButton = menuButton;
            }

            // PERUBAHAN WARNA TOMBOL
            menuButton.getModel().addChangeListener(
                e -> updateMenuButtonStyle(menuButton)
            );

            // AKSI TOMBOL MENU
            menuButton.addActionListener(
                e -> {
                    setActiveMenuButton(menuButton);
                    showPage(menu);
                }
            );

            updateMenuButtonStyle(menuButton);

            menuPanel.add(menuButton);

            menuPanel.add(
                Box.createVerticalStrut(5)
            );
        }

        // TOMBOL KELUAR
        JButton logoutButton = new JButton("Keluar");

        logoutButton.setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        logoutButton.setForeground(Color.WHITE);

        logoutButton.setBackground(
            new Color(170, 55, 55)
        );

        logoutButton.setOpaque(true);

        logoutButton.setContentAreaFilled(true);

        logoutButton.setBorderPainted(false);

        logoutButton.setFocusPainted(false);

        logoutButton.setRolloverEnabled(true);

        logoutButton.setBorder(
            BorderFactory.createEmptyBorder(
                10, 20, 10, 20
            )
        );

        logoutButton.getModel().addChangeListener(
            e -> updateLogoutButtonStyle(logoutButton)
        );

        logoutButton.addActionListener(
            e -> prosesLogout()
        );

        // PANEL BAGIAN BAWAH
        JPanel bottomPanel = new JPanel();

        bottomPanel.setBackground(
            new Color(28, 48, 78)
        );

        bottomPanel.setBorder(
            BorderFactory.createEmptyBorder(
                15, 15, 20, 15
            )
        );

        bottomPanel.setLayout(
            new BorderLayout()
        );

        bottomPanel.add(
            logoutButton,
            BorderLayout.CENTER
        );

        // MENYUSUN SIDEBAR
        sidebar.add(
            brand,
            BorderLayout.NORTH
        );

        sidebar.add(
            menuPanel,
            BorderLayout.CENTER
        );

        sidebar.add(
            bottomPanel,
            BorderLayout.SOUTH
        );

        return sidebar;
    }


    // MEMBUAT PANEL UTAMA
    private JPanel createMainPanel() {

        JPanel mainPanel = new JPanel(
            new BorderLayout()
        );

        mainPanel.setBackground(
            new Color(245, 247, 250)
        );

        JPanel header = new JPanel(
            new BorderLayout()
        );

        header.setBackground(Color.WHITE);

        header.setBorder(
            BorderFactory.createEmptyBorder(
                20, 25, 20, 25
            )
        );

        pageTitle = new JLabel("Dashboard");

        pageTitle.setFont(
            new Font("Arial", Font.BOLD, 23)
        );

        JLabel userInfo = new JLabel(
            namaPengguna + " | " + peran
        );

        userInfo.setFont(
            new Font("Arial", Font.PLAIN, 14)
        );

        header.add(
            pageTitle,
            BorderLayout.WEST
        );

        header.add(
            userInfo,
            BorderLayout.EAST
        );

        contentPanel = new JPanel(
            new CardLayout()
        );

        contentPanel.setBackground(
            new Color(245, 247, 250)
        );

        // MEMBUAT HALAMAN BERDASARKAN MENU
        for (String menu : getMenus()) {

            JPanel page;

            if (menu.equals("Dashboard")) {

                page = createDashboardPage();

            } else if (
                menu.equals("Pengaturan Akun")
                && peran.equals("ADMIN")
            ) {

                dataAkunFrame = new DataAkunFrame(
                    idUser
                );

                page = dataAkunFrame;

            } else {

                page = createPlaceholderPage(menu);
            }

            contentPanel.add(
                page,
                menu
            );
        }

        // INTEGRASI MODUL ADMIN
        if ("ADMIN".equals(peran)) {

            adminPanel = new AdminPanel(peran);

            contentPanel.add(
                adminPanel,
                "MODUL_ADMIN"
            );
        }

        // INTEGRASI MODUL DOSEN
        if ("DOSEN".equals(peran)) {

            dosenPanel = new DashboardDosenPanel(
                Math.toIntExact(idUser)
            );

            contentPanel.add(
                dosenPanel,
                "MODUL_DOSEN"
            );
        }

        // INTEGRASI MODUL MAHASISWA
        if ("MAHASISWA".equals(peran)) {

            mahasiswaPanel = new DashboardMahasiswaPanel(
                idUser
            );

            contentPanel.add(
                mahasiswaPanel,
                "MODUL_MAHASISWA"
            );
        }

        mainPanel.add(
            header,
            BorderLayout.NORTH
        );

        mainPanel.add(
            contentPanel,
            BorderLayout.CENTER
        );

        return mainPanel;
    }


    // HALAMAN DASHBOARD
    private JPanel createDashboardPage() {

        JPanel panel = new JPanel(
            new BorderLayout(15, 20)
        );

        panel.setBackground(
            new Color(245, 247, 250)
        );

        panel.setBorder(
            BorderFactory.createEmptyBorder(
                30, 30, 30, 30
            )
        );

        JLabel welcome = new JLabel(
            "Selamat Datang, "
            + namaPengguna + "!"
        );

        welcome.setFont(
            new Font("Arial", Font.BOLD, 22)
        );

        JLabel description = new JLabel(
            "Anda masuk sebagai " + peran
        );

        description.setForeground(Color.GRAY);

        JPanel topPanel = new JPanel();

        topPanel.setBackground(
            new Color(245, 247, 250)
        );

        topPanel.setLayout(
            new BoxLayout(
                topPanel,
                BoxLayout.Y_AXIS
            )
        );

        topPanel.add(welcome);

        topPanel.add(
            Box.createVerticalStrut(10)
        );

        topPanel.add(description);

        JPanel cards = new JPanel(
            new GridLayout(1, 3, 15, 15)
        );

        cards.setBackground(
            new Color(245, 247, 250)
        );

        cards.add(
            createSummaryCard("Total Mahasiswa")
        );

        cards.add(
            createSummaryCard("Mata Kuliah")
        );

        cards.add(
            createSummaryCard("Data Nilai")
        );

        panel.add(
            topPanel,
            BorderLayout.NORTH
        );

        panel.add(
            cards,
            BorderLayout.CENTER
        );

        return panel;
    }


    // MEMBUAT KARTU RINGKASAN
    private JPanel createSummaryCard(String title) {

        JPanel card = new JPanel(
            new BorderLayout()
        );

        card.setBackground(Color.WHITE);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(225, 230, 235)
                ),
                BorderFactory.createEmptyBorder(
                    20, 15, 20, 15
                )
            )
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
            new Font("Arial", Font.BOLD, 16)
        );

        JLabel valueLabel = new JLabel(
            "Belum tersedia"
        );

        valueLabel.setForeground(Color.GRAY);

        card.add(
            titleLabel,
            BorderLayout.NORTH
        );

        card.add(
            valueLabel,
            BorderLayout.CENTER
        );

        return card;
    }


    // HALAMAN MENU YANG BELUM TERSEDIA
    private JPanel createPlaceholderPage(String menu) {

        JPanel panel = new JPanel(
            new GridBagLayout()
        );

        panel.setBackground(
            new Color(245, 247, 250)
        );

        JPanel messagePanel = new JPanel();

        messagePanel.setBackground(Color.WHITE);

        messagePanel.setLayout(
            new BoxLayout(
                messagePanel,
                BoxLayout.Y_AXIS
            )
        );

        messagePanel.setBorder(
            BorderFactory.createEmptyBorder(
                35, 40, 35, 40
            )
        );

        JLabel title = new JLabel(menu);

        title.setFont(
            new Font("Arial", Font.BOLD, 22)
        );

        title.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        JLabel message = new JLabel(
            "Modul ini akan dikembangkan "
            + "pada tahap berikutnya."
        );

        message.setForeground(Color.GRAY);

        message.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        messagePanel.add(title);

        messagePanel.add(
            Box.createVerticalStrut(15)
        );

        messagePanel.add(message);

        panel.add(messagePanel);

        return panel;
    }


    // MEMERIKSA MENU DOSEN
    private boolean isMenuDosen(String menu) {

        return List.of(
            "Mata Kuliah Diampu",
            "Input Nilai",
            "Edit Nilai",
            "Riwayat Perubahan",
            "Publikasi Nilai"
        ).contains(menu);
    }


    // MEMERIKSA MENU MAHASISWA
    private boolean isMenuMahasiswa(String menu) {

        return List.of(
            "Dashboard",
            "Nilai Akademik",
            "Riwayat Nilai",
            "Transkrip Nilai",
            "Profil"
        ).contains(menu);
    }


    // PERPINDAHAN HALAMAN
    private void showPage(String menu) {

        CardLayout layout =
            (CardLayout) contentPanel.getLayout();

        // MODUL ADMIN
        if (
            adminPanel != null
            && AdminService.menu().contains(menu)
        ) {

            layout.show(
                contentPanel,
                "MODUL_ADMIN"
            );

            pageTitle.setText(menu);

            adminPanel.showPage(menu);

            return;
        }

        // MODUL DOSEN
        if (
            dosenPanel != null
            && isMenuDosen(menu)
        ) {

            layout.show(
                contentPanel,
                "MODUL_DOSEN"
            );

            pageTitle.setText(menu);

            return;
        }

        // MODUL MAHASISWA
        if (
            mahasiswaPanel != null
            && isMenuMahasiswa(menu)
        ) {

            layout.show(
                contentPanel,
                "MODUL_MAHASISWA"
            );

            pageTitle.setText(menu);

            mahasiswaPanel.showPage(menu);

            return;
        }

        // HALAMAN LAINNYA
        layout.show(
            contentPanel,
            menu
        );

        pageTitle.setText(menu);
    }


    // PROSES LOGOUT
    private void prosesLogout() {

        int pilihan = JOptionPane.showConfirmDialog(
            this,
            "Apakah Anda yakin ingin keluar?",
            "Konfirmasi Logout",
            JOptionPane.YES_NO_OPTION
        );

        if (pilihan == JOptionPane.YES_OPTION) {

            dispose();

            new LoginFrame().setVisible(true);
        }
    }
}
