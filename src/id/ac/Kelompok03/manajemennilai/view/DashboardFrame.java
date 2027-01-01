package id.ac.Kelompok03.manajemennilai.view;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Locale;

public class DashboardFrame extends JFrame {

    private final String namaPengguna;
    private final String peran;

    private JLabel pageTitle;
    private JPanel contentPanel;
    private AdminPanel adminPanel;

    public DashboardFrame(String namaPengguna, String peran) {

        this.namaPengguna = namaPengguna;
        this.peran = peran.toUpperCase(Locale.ROOT);

        setTitle("Aplikasi Manajemen Nilai Kuliah");
        setSize(1150, 700);
        setMinimumSize(new Dimension(950, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);
        add(createMainPanel(), BorderLayout.CENTER);

        showPage("Dashboard");
    }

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

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(new Color(28, 48, 78));
        sidebar.setPreferredSize(new Dimension(245, 0));

        JLabel brand = new JLabel(
            "<html><center>MANAJEMEN<br>NILAI KULIAH</center></html>",
            SwingConstants.CENTER
        );

        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Arial", Font.BOLD, 19));
        brand.setBorder(
            BorderFactory.createEmptyBorder(25, 10, 25, 10)
        );

        JPanel menuPanel = new JPanel();
        menuPanel.setBackground(new Color(28, 48, 78));
        menuPanel.setLayout(
            new BoxLayout(menuPanel, BoxLayout.Y_AXIS)
        );

        for (String menu : getMenus()) {

            JButton menuButton = new JButton(menu);

            menuButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 45)
            );

            menuButton.setBackground(new Color(38, 64, 98));
            menuButton.setForeground(Color.WHITE);
            menuButton.setFocusPainted(false);
            menuButton.setBorder(
                BorderFactory.createEmptyBorder(10, 20, 10, 10)
            );

            menuButton.setHorizontalAlignment(
                SwingConstants.LEFT
            );

            menuButton.addActionListener(
                e -> showPage(menu)
            );

            menuPanel.add(menuButton);
            menuPanel.add(Box.createVerticalStrut(5));
        }

        JButton logoutButton = new JButton("Keluar");

        logoutButton.setBackground(new Color(170, 55, 55));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);

        logoutButton.addActionListener(e -> prosesLogout());

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(28, 48, 78));
        bottomPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 20, 15)
        );

        bottomPanel.setLayout(new BorderLayout());
        bottomPanel.add(logoutButton, BorderLayout.CENTER);

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(menuPanel, BorderLayout.CENTER);
        sidebar.add(bottomPanel, BorderLayout.SOUTH);

        return sidebar;
    }

    private JPanel createMainPanel() {

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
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

        header.add(pageTitle, BorderLayout.WEST);
        header.add(userInfo, BorderLayout.EAST);

        contentPanel = new JPanel(new CardLayout());
        contentPanel.setBackground(
            new Color(245, 247, 250)
        );

        for (String menu : getMenus()) {

            JPanel page;

            if (menu.equals("Dashboard")) {

                page = createDashboardPage();

            } else if (
                menu.equals("Pengaturan Akun") &&
                peran.equals("ADMIN")
            ) {

                DataAkunFrame dataAkun = new DataAkunFrame();

                    page = new JPanel(new BorderLayout());
                    page.add(dataAkun.getContentPane(), BorderLayout.CENTER);

            } else {

                page = createPlaceholderPage(menu);
            }

            contentPanel.add(page, menu);
        }

        if ("ADMIN".equals(peran)) {
            adminPanel = new AdminPanel(peran);
            contentPanel.add(adminPanel, "MODUL_ADMIN");
        }

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        return mainPanel;
    }

    private JPanel createDashboardPage() {

        JPanel panel = new JPanel(new BorderLayout(15, 20));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        JLabel welcome = new JLabel(
            "Selamat Datang, " + namaPengguna + "!"
        );

        welcome.setFont(
            new Font("Arial", Font.BOLD, 22)
        );

        JLabel description = new JLabel(
            "Anda masuk sebagai " + peran
        );

        description.setForeground(Color.GRAY);

        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(245, 247, 250));
        topPanel.setLayout(
            new BoxLayout(topPanel, BoxLayout.Y_AXIS)
        );

        topPanel.add(welcome);
        topPanel.add(Box.createVerticalStrut(10));
        topPanel.add(description);

        JPanel cards = new JPanel(new GridLayout(1, 3, 15, 15));
        cards.setBackground(new Color(245, 247, 250));

        cards.add(createSummaryCard("Total Mahasiswa"));
        cards.add(createSummaryCard("Mata Kuliah"));
        cards.add(createSummaryCard("Data Nilai"));

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(cards, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSummaryCard(String title) {

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(225, 230, 235)
                ),
                BorderFactory.createEmptyBorder(20, 15, 20, 15)
            )
        );

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(
            new Font("Arial", Font.BOLD, 16)
        );

        JLabel valueLabel = new JLabel("Belum tersedia");
        valueLabel.setForeground(Color.GRAY);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createPlaceholderPage(String menu) {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 247, 250));

        JPanel messagePanel = new JPanel();

        messagePanel.setBackground(Color.WHITE);
        messagePanel.setLayout(
            new BoxLayout(messagePanel, BoxLayout.Y_AXIS)
        );

        messagePanel.setBorder(
            BorderFactory.createEmptyBorder(35, 40, 35, 40)
        );

        JLabel title = new JLabel(menu);

        title.setFont(
            new Font("Arial", Font.BOLD, 22)
        );

        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel message = new JLabel(
            "Modul ini akan dikembangkan pada tahap berikutnya."
        );

        message.setForeground(Color.GRAY);
        message.setAlignmentX(Component.CENTER_ALIGNMENT);

        messagePanel.add(title);
        messagePanel.add(Box.createVerticalStrut(15));
        messagePanel.add(message);

        panel.add(messagePanel);

        return panel;
    }

    private void showPage(String menu) {

        if (adminPanel != null && id.ac.kelompok03.manajemennilai.service.AdminService.menu().contains(menu)) {
            ((CardLayout) contentPanel.getLayout()).show(contentPanel, "MODUL_ADMIN");
            pageTitle.setText(menu);
            adminPanel.showPage(menu);
            return;
        }

        CardLayout layout = (CardLayout) contentPanel.getLayout();

        layout.show(contentPanel, menu);
        pageTitle.setText(menu);
    }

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