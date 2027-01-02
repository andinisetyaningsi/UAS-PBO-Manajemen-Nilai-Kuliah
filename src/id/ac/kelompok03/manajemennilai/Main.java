
package id.ac.kelompok03.manajemennilai;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import id.ac.kelompok03.manajemennilai.view.LoginFrame;

public class Main {

    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(
                UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception e) {
            System.out.println(
                "Look and Feel tidak dapat diterapkan: "
                + e.getMessage()
            );
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });
    }
}