import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class HalamanAdmin extends JFrame {
    private final BarangDAO dao = new BarangDAO();
    private final DefaultTableModel tableModel;
    private final JTextField txtNama = new JTextField(12);
    private final JTextField txtHarga = new JTextField(10);
    private final JTextField txtStok = new JTextField(6);
    private final JLabel lblStatus = new JLabel("Status: Siap");

    public HalamanAdmin() {
        setTitle("Halaman Admin - Kelola Menu Kopi");
        setSize(620, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Panel Form Input
        JPanel panelForm = new JPanel(new FlowLayout());
        panelForm.add(new JLabel("Menu Kopi:"));
        panelForm.add(txtNama);
        panelForm.add(new JLabel("Harga:"));
        panelForm.add(txtHarga);
        panelForm.add(new JLabel("Stok:"));
        panelForm.add(txtStok);
        JButton btnTambah = new JButton("Tambah");
        panelForm.add(btnTambah);

        // Tabel Data
        tableModel = new DefaultTableModel(new String[]{"ID", "Nama Menu", "Harga", "Stok"}, 0);
        JTable table = new JTable(tableModel);

        add(panelForm, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> simpanDataAsync());
        muatDataAsync();
    }

    private void simpanDataAsync() {
        lblStatus.setText("Status: Menyimpan ke database...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                String nama = txtNama.getText().trim();
                if (nama.isEmpty()) throw new IllegalArgumentException("Nama menu tidak boleh kosong!");
                double harga = Double.parseDouble(txtHarga.getText().trim());
                int stok = Integer.parseInt(txtStok.getText().trim());
                Thread.sleep(400); // Simulasi proses async
                dao.tambahBarang(new Barang(nama, harga, stok));
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    txtNama.setText("");
                    txtHarga.setText("");
                    txtStok.setText("");
                    lblStatus.setText("Status: Menu kopi berhasil ditambahkan!");
                    muatDataAsync();
                } catch (Exception ex) {
                    lblStatus.setText("Status: Gagal (" + ex.getMessage() + ")");
                }
            }
        }.execute();
    }

    public void muatDataAsync() {
        new SwingWorker<List<Barang>, Void>() {
            @Override
            protected List<Barang> doInBackground() throws Exception {
                return dao.getAllBarang();
            }

            @Override
            protected void done() {
                try {
                    List<Barang> list = get();
                    tableModel.setRowCount(0);
                    for (Barang b : list) {
                        tableModel.addRow(new Object[]{b.getId(), b.getNama(), b.getHarga(), b.getStok()});
                    }
                    lblStatus.setText("Status: Terhubung ke database toko_kopi (" + list.size() + " menu)");
                } catch (Exception ex) {
                    lblStatus.setText("Error DB: " + ex.getMessage());
                }
            }
        }.execute();
    }
}
