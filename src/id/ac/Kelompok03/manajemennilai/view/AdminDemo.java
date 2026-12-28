package id.ac.kelompok03.manajemennilai.view;
import javax.swing.*;
import java.awt.*;
public class AdminDemo {
 public static void main(String[] args){SwingUtilities.invokeLater(()->{JFrame frame=new JFrame("Pengujian Modul Admin");AdminPanel panel=new AdminPanel("ADMIN");JComboBox<String> menu=new JComboBox<>(new String[]{"Dashboard","Data Mahasiswa","Data Dosen","Data Mata Kuliah","Semester Akademik","Rekapitulasi Nilai"});menu.addActionListener(e->panel.showPage((String)menu.getSelectedItem()));frame.add(menu,BorderLayout.NORTH);frame.add(panel);frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);frame.setSize(1100,650);frame.setLocationRelativeTo(null);frame.setVisible(true);});}
}
