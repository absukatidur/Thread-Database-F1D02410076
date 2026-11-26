import javax.swing.*;
import java.awt.*;

public class Main extends JFrame {
    public Main() {
        setTitle("Sistem Toko Kopi OOP - Thread & Database");
        setSize(400, 200);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3, 1, 10, 10));

        JLabel judul = new JLabel("Pilih Role Pengguna", SwingConstants.CENTER);
        judul.setFont(new Font("SansSerif", Font.BOLD, 16));

        JButton btnAdmin = new JButton("Buka Halaman Admin");
        JButton btnPelanggan = new JButton("Buka Halaman Pelanggan");

        btnAdmin.addActionListener(e -> new HalamanAdmin().setVisible(true));
        btnPelanggan.addActionListener(e -> new HalamanPelanggan().setVisible(true));

        add(judul);
        add(btnAdmin);
        add(btnPelanggan);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
