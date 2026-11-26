import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class HalamanPelanggan extends JFrame {
    private final BarangDAO dao = new BarangDAO();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel lblInfo = new JLabel("Memuat data menu kopi...");
    private final AutoRefreshThread refreshWorker;

    public HalamanPelanggan() {
        setTitle("Halaman Pelanggan - Menu & Checkout");
        setSize(620, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        tableModel = new DefaultTableModel(new String[]{"ID", "Nama Menu", "Harga", "Stok Tersedia"}, 0);
        table = new JTable(tableModel);

        JButton btnBeli = new JButton("Beli 1 Cup (Checkout)");
        JPanel panelBawah = new JPanel(new BorderLayout());
        panelBawah.add(lblInfo, BorderLayout.WEST);
        panelBawah.add(btnBeli, BorderLayout.EAST);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);

        btnBeli.addActionListener(e -> prosesCheckoutAsync());

        // Jalankan Thread terpisah untuk auto-refresh data setiap 3 detik
        refreshWorker = new AutoRefreshThread(this::muatDataAsync, 3000);
        Thread threadSync = new Thread(refreshWorker);
        threadSync.setDaemon(true);
        threadSync.start();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                refreshWorker.stopThread();
            }
        });

        muatDataAsync();
    }

    private void prosesCheckoutAsync() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih menu kopi pada tabel terlebih dahulu!");
            return;
        }
        int idBarang = (int) tableModel.getValueAt(row, 0);
        lblInfo.setText("Memproses transaksi...");

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return dao.beliBarang(idBarang, 1);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(HalamanPelanggan.this, "Checkout berhasil! Terima kasih.");
                    } else {
                        JOptionPane.showMessageDialog(HalamanPelanggan.this, "Stok habis atau gagal!");
                    }
                    muatDataAsync();
                } catch (Exception ex) {
                    lblInfo.setText("Error Checkout: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void muatDataAsync() {
        new SwingWorker<List<Barang>, Void>() {
            @Override
            protected List<Barang> doInBackground() throws Exception {
                return dao.getAllBarang();
            }

            @Override
            protected void done() {
                try {
                    int selected = table.getSelectedRow();
                    List<Barang> list = get();
                    tableModel.setRowCount(0);
                    for (Barang b : list) {
                        tableModel.addRow(new Object[]{b.getId(), b.getNama(), b.getHarga(), b.getStok()});
                    }
                    if (selected >= 0 && selected < table.getRowCount()) {
                        table.setRowSelectionInterval(selected, selected);
                    }
                    lblInfo.setText("Auto-sync aktif (setiap 3 detik) | " + list.size() + " menu tersedia");
                } catch (Exception ex) {
                    lblInfo.setText("Error DB: " + ex.getMessage());
                }
            }
        }.execute();
    }
}
