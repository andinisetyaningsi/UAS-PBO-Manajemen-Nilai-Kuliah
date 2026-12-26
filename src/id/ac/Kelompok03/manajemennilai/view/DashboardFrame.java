
package id.ac.kelompok03.manajemennilai.view;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Locale;

public class DashboardFrame extends JFrame {

    private final String namaPengguna;
    private final String peran;

    private JLabel pageTitle;
    private JPanel contentPanel;
    private JPanel menuPanel;

    private JButton activeButton;

    private final Color NAVY = new Color(28, 48, 78);
    private final Color MENU = new Color(38, 64, 98);
    private final Color ACTIVE = new Color(45, 125, 210);
    private final Color BACKGROUND = new Color(245, 247, 250);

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
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(255, 0));

        JLabel brand = new JLabel(
            "<html><center>MANAJEMEN<br>NILAI KULIAH</center></html>",
            SwingConstants.CENTER
        );

        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Arial", Font.BOLD, 20));
        brand.setBorder(
            BorderFactory.createEmptyBorder(30, 10, 30, 10)
        );

        menuPanel = new JPanel();
        menuPanel.setBackground(NAVY);
        menuPanel.setLayout(
            new BoxLayout(menuPanel, BoxLayout.Y_AXIS)
        );
        menuPanel.setBorder(
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        );

        for (String menu : getMenus()) {

            JButton menuButton = new JButton(menu);

            menuButton.setFont(
                new Font("Arial", Font.BOLD, 14)
            );

            menuButton.setForeground(Color.WHITE);
            menuButton.setBackground(MENU);

            menuButton.setOpaque(true);
            menuButton.setContentAreaFilled(true);
            menuButton.setBorderPainted(false);
            menuButton.setFocusPainted(false);

            menuButton.setHorizontalAlignment(
                SwingConstants.LEFT
            );

            menuButton.setBorder(
                BorderFactory.createEmptyBorder(12, 18, 12, 10)
            );

            menuButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 46)
            );

            menuButton.setPreferredSize(
                new Dimension(225, 46)
            );

            menuButton.setAlignmentX(Component.LEFT_ALIGNMENT);
            menuButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
            );

            menuButton.addActionListener(e -> {
                showPage(menu);
                setActiveButton(menuButton);
            });

            menuPanel.add(menuButton);
            menuPanel.add(Box.createVerticalStrut(7));
        }

        JScrollPane scrollPane = new JScrollPane(menuPanel);

        scrollPane.setBorder(null);
        scrollPane.setBackground(NAVY);
        scrollPane.getViewport().setBackground(NAVY);
        scrollPane.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        JButton logoutButton = new JButton("KELUAR");

        logoutButton.setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(
            new Color(190, 55, 55)
        );

        logoutButton.setOpaque(true);
        logoutButton.setContentAreaFilled(true);
        logoutButton.setBorderPainted(false);
        logoutButton.setFocusPainted(false);

        logoutButton.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        logoutButton.addActionListener(
            e -> prosesLogout()
        );

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(NAVY);
        bottomPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 20, 15)
        );

        bottomPanel.add(logoutButton, BorderLayout.CENTER);

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(scrollPane, BorderLayout.CENTER);
        sidebar.add(bottomPanel, BorderLayout.SOUTH);

        return sidebar;
    }

    private void setActiveButton(JButton selectedButton) {

        if (activeButton != null) {
            activeButton.setBackground(MENU);
        }

        selectedButton.setBackground(ACTIVE);
        activeButton = selectedButton;
    }

    private JPanel createMainPanel() {

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND);

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(Color.WHITE);
        header.setBorder(
            BorderFactory.createEmptyBorder(20, 30, 20, 30)
        );

        pageTitle = new JLabel("Dashboard");
        pageTitle.setFont(
            new Font("Arial", Font.BOLD, 24)
        );
        pageTitle.setForeground(NAVY);

        JLabel userInfo = new JLabel(
            namaPengguna + "  |  " + peran
        );

        userInfo.setFont(
            new Font("Arial", Font.BOLD, 14)
        );
        userInfo.setForeground(NAVY);

        header.add(pageTitle, BorderLayout.WEST);
        header.add(userInfo, BorderLayout.EAST);

        contentPanel = new JPanel(new CardLayout());
        contentPanel.setBackground(BACKGROUND);

        for (String menu : getMenus()) {

            JPanel page;

            if (menu.equals("Dashboard")) {
                page = createDashboardPage();
            } else {
                page = createPlaceholderPage(menu);
            }

            contentPanel.add(page, menu);
        }

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        return mainPanel;
    }

    private JPanel createDashboardPage() {

        JPanel panel = new JPanel(new BorderLayout(15, 25));

        panel.setBackground(BACKGROUND);
        panel.setBorder(
            BorderFactory.createEmptyBorder(35, 30, 35, 30)
        );

        JPanel topPanel = new JPanel();
        topPanel.setBackground(BACKGROUND);
        topPanel.setLayout(
            new BoxLayout(topPanel, BoxLayout.Y_AXIS)
        );

        JLabel welcome = new JLabel(
            "Selamat Datang, " + namaPengguna + "!"
        );

        welcome.setFont(
            new Font("Arial", Font.BOLD, 23)
        );

        welcome.setForeground(NAVY);

        JLabel description = new JLabel(
            "Anda masuk sebagai " + peran
        );

        description.setFont(
            new Font("Arial", Font.PLAIN, 15)
        );

        description.setForeground(Color.GRAY);

        topPanel.add(welcome);
        topPanel.add(Box.createVerticalStrut(10));
        topPanel.add(description);

        JPanel cards = new JPanel(
            new GridLayout(1, 3, 18, 18)
        );

        cards.setBackground(BACKGROUND);

        cards.add(createSummaryCard("TOTAL MAHASISWA"));
        cards.add(createSummaryCard("MATA KULIAH"));
        cards.add(createSummaryCard("DATA NILAI"));

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(cards, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSummaryCard(String title) {

        JPanel card = new JPanel(new BorderLayout(10, 15));

        card.setBackground(Color.WHITE);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(220, 225, 232)
                ),
                BorderFactory.createEmptyBorder(
                    22, 18, 22, 18
                )
            )
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
            new Font("Arial", Font.BOLD, 15)
        );

        titleLabel.setForeground(NAVY);

        JLabel valueLabel = new JLabel("Belum tersedia");

        valueLabel.setFont(
            new Font("Arial", Font.PLAIN, 14)
        );

        valueLabel.setForeground(Color.GRAY);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createPlaceholderPage(String menu) {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BACKGROUND);

        JPanel messagePanel = new JPanel();

        messagePanel.setBackground(Color.WHITE);

        messagePanel.setLayout(
            new BoxLayout(messagePanel, BoxLayout.Y_AXIS)
        );

        messagePanel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(220, 225, 232)
                ),
                BorderFactory.createEmptyBorder(
                    35, 40, 35, 40
                )
            )
        );

        JLabel title = new JLabel(menu);

        title.setFont(
            new Font("Arial", Font.BOLD, 22)
        );

        title.setForeground(NAVY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel message = new JLabel(
            "Modul ini akan dikembangkan pada tahap berikutnya."
        );

        message.setFont(
            new Font("Arial", Font.PLAIN, 14)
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

        CardLayout layout =
            (CardLayout) contentPanel.getLayout();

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
