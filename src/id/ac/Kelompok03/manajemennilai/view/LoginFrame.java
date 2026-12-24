
package id.ac.kelompok03.manajemennilai.view;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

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
        leftPanel.setLayout(new BoxLayout(
            leftPanel, BoxLayout.Y_AXIS
        ));
        leftPanel.setBorder(
            BorderFactory.createEmptyBorder(100, 35, 40, 35)
        );

        JLabel appTitle = new JLabel(
            "MANAJEMEN NILAI KULIAH"
        );
        appTitle.setForeground(Color.WHITE);
        appTitle.setFont(new Font("Arial", Font.BOLD, 23));

        JLabel appDescription = new JLabel(
            "<html><div style='text-align:center;'>"
            + "Sistem Informasi Akademik<br>"
            + "Pengelolaan Nilai Mahasiswa"
            + "</div></html>"
        );
        appDescription.setForeground(Color.WHITE);
        appDescription.setFont(new Font("Arial", Font.PLAIN, 14));

        leftPanel.add(appTitle);
        leftPanel.add(Box.createVerticalStrut(20));
        leftPanel.add(appDescription);

        // Panel sebelah kanan
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(
            formPanel, BoxLayout.Y_AXIS
        ));
        formPanel.setBackground(Color.WHITE);
        formPanel.setPreferredSize(new Dimension(350, 350));

        JLabel welcomeLabel = new JLabel("Selamat Datang");
        welcomeLabel.setFont(
            new Font("Arial", Font.BOLD, 27)
        );
        welcomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel instructionLabel = new JLabel(
            "Silakan masuk menggunakan akun Anda."
        );
        instructionLabel.setFont(
            new Font("Arial", Font.PLAIN, 13)
        );
        instructionLabel.setForeground(Color.GRAY);
        instructionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField = new JTextField();
        usernameField.setMaximumSize(
            new Dimension(350, 40)
        );

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = new JPasswordField();
        passwordField.setMaximumSize(
            new Dimension(350, 40)
        );

        JButton loginButton = new JButton("MASUK");
        loginButton.setBackground(new Color(36, 91, 160));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(
            new Font("Arial", Font.BOLD, 14)
        );
        loginButton.setFocusPainted(false);
        loginButton.setMaximumSize(
            new Dimension(350, 42)
        );
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        loginButton.addActionListener(e -> prosesLogin());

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

    private void prosesLogin() {

        String username = usernameField.getText().trim();
        String password = new String(
            passwordField.getPassword()
        );

        if (username.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Username dan password wajib diisi!",
                "Validasi Login",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        JOptionPane.showMessageDialog(
            this,
            "Tampilan login sudah siap.\n"
            + "Autentikasi akun akan diintegrasikan "
            + "pada tahap berikutnya.",
            "Informasi",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
}