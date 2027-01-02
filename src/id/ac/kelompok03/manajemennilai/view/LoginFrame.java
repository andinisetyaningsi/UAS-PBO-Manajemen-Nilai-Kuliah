
package id.ac.kelompok03.manajemennilai.view;

import id.ac.kelompok03.manajemennilai.service.AuthService;
import id.ac.kelompok03.manajemennilai.service.AuthService.UserSession;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.Optional;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    private final AuthService authService = new AuthService();

    public LoginFrame() {

        setTitle("Aplikasi Manajemen Nilai Kuliah");
        setSize(900, 550);
        setMinimumSize(new Dimension(800, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Panel sebelah kiri
        JPanel leftPanel = new JPanel();

        leftPanel.setBackground(new Color(28, 48, 78));
        leftPanel.setPreferredSize(new Dimension(340, 0));

        leftPanel.setLayout(
            new BoxLayout(leftPanel, BoxLayout.Y_AXIS)
        );

        leftPanel.setBorder(
            BorderFactory.createEmptyBorder(100, 35, 40, 35)
        );

        JLabel appTitle = new JLabel(
            "MANAJEMEN NILAI KULIAH"
        );

        appTitle.setForeground(Color.WHITE);
        appTitle.setFont(
            new Font("Arial", Font.BOLD, 23)
        );

        JLabel appDescription = new JLabel(
            "<html><div style='text-align:center;'>"
            + "Sistem Informasi Akademik<br>"
            + "Pengelolaan Nilai Mahasiswa"
            + "</div></html>"
        );

        appDescription.setForeground(Color.WHITE);
        appDescription.setFont(
            new Font("Arial", Font.PLAIN, 14)
        );

        leftPanel.add(appTitle);
        leftPanel.add(Box.createVerticalStrut(20));
        leftPanel.add(appDescription);

        // Panel sebelah kanan
        JPanel rightPanel = new JPanel(new GridBagLayout());

        rightPanel.setBackground(Color.WHITE);

        JPanel formPanel = new JPanel();

        formPanel.setLayout(
            new BoxLayout(formPanel, BoxLayout.Y_AXIS)
        );

        formPanel.setBackground(Color.WHITE);
        formPanel.setPreferredSize(new Dimension(350, 350));

        JLabel welcomeLabel = new JLabel("Selamat Datang");

        welcomeLabel.setFont(
            new Font("Arial", Font.BOLD, 27)
        );

        welcomeLabel.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        JLabel instructionLabel = new JLabel(
            "Silakan masuk menggunakan akun Anda."
        );

        instructionLabel.setFont(
            new Font("Arial", Font.PLAIN, 13)
        );

        instructionLabel.setForeground(Color.GRAY);
        instructionLabel.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        JLabel usernameLabel = new JLabel("Username");

        usernameLabel.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        usernameField = new JTextField();

        usernameField.setMaximumSize(
            new Dimension(350, 40)
        );

        JLabel passwordLabel = new JLabel("Password");

        passwordLabel.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        passwordField = new JPasswordField();

        passwordField.setMaximumSize(
            new Dimension(350, 40)
        );

        JButton loginButton = new JButton("MASUK");

        loginButton.setBackground(
            new Color(36, 91, 160)
        );

        loginButton.setForeground(Color.WHITE);

        loginButton.setFont(
            new Font("Arial", Font.BOLD, 14)
        );


loginButton.setOpaque(true);

loginButton.setContentAreaFilled(true);

loginButton.setBorderPainted(false);

loginButton.setFocusPainted(false);

loginButton.setRolloverEnabled(true);

// Mengatur warna saat tombol diarahkan atau ditekan
loginButton.getModel().addChangeListener(
    e -> {

        if (loginButton.getModel().isPressed()) {

            loginButton.setBackground(
                new Color(22, 55, 100)
            );

        } else if (
            loginButton.getModel().isRollover()
        ) {

            loginButton.setBackground(
                new Color(55, 115, 185)
            );

        } else {

            loginButton.setBackground(
                new Color(36, 91, 160)
            );
        }

        loginButton.setForeground(Color.WHITE);
    }
);

        loginButton.setFocusPainted(false);

        loginButton.setMaximumSize(
            new Dimension(350, 42)
        );

        loginButton.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        loginButton.addActionListener(
            e -> prosesLogin()
        );

        // Menekan Enter pada password juga menjalankan login
        passwordField.addActionListener(
            e -> prosesLogin()
        );

        formPanel.add(welcomeLabel);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(instructionLabel);

        formPanel.add(Box.createVerticalStrut(35));
        formPanel.add(usernameLabel);
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(usernameField);

        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(passwordLabel);
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(passwordField);

        formPanel.add(Box.createVerticalStrut(30));
        formPanel.add(loginButton);

        rightPanel.add(formPanel);

        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(rightPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    // Proses autentikasi login
    private void prosesLogin() {

        String username = usernameField.getText().trim();

        char[] password = passwordField.getPassword();

        if (username.isEmpty() || password.length == 0) {

            JOptionPane.showMessageDialog(
                this,
                "Username dan password wajib diisi!",
                "Validasi Login",
                JOptionPane.WARNING_MESSAGE
            );

            Arrays.fill(password, '\0');
            return;
        }

        Optional<UserSession> hasil;

        try {

            hasil = authService.authenticate(
                username,
                password
            );

        } finally {

            Arrays.fill(password, '\0');
            passwordField.setText("");
        }

        if (hasil.isPresent()) {

            UserSession session = hasil.get();

            JOptionPane.showMessageDialog(
                this,
                "Login berhasil! Selamat datang, "
                + session.username(),
                "Login Berhasil",
                JOptionPane.INFORMATION_MESSAGE
            );

            new DashboardFrame(session).setVisible(true);

            dispose();

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Username atau password salah, "
                + "atau akun tidak aktif!",
                "Login Gagal",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
