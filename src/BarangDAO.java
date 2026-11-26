import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BarangDAO {

    public synchronized List<Barang> getAllBarang() throws SQLException {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT * FROM barang ORDER BY id ASC";
        try (Connection conn = Koneksi.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Barang(
                    rs.getInt("id"),
                    rs.getString("nama"),
                    rs.getDouble("harga"),
                    rs.getInt("stok")
                ));
            }
        }
        return list;
    }

    public synchronized void tambahBarang(Barang b) throws SQLException {
        String sql = "INSERT INTO barang (nama, harga, stok) VALUES (?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getNama());
            ps.setDouble(2, b.getHarga());
            ps.setInt(3, b.getStok());
            ps.executeUpdate();
        }
    }

    public synchronized boolean beliBarang(int id, int jumlahBeli) throws SQLException {
        String cekSql = "SELECT stok FROM barang WHERE id = ?";
        String updateSql = "UPDATE barang SET stok = stok - ? WHERE id = ?";
        
        try (Connection conn = Koneksi.getConnection()) {
            conn.setAutoCommit(false); // Mulai transaksi
            try (PreparedStatement psCek = conn.prepareStatement(cekSql)) {
                psCek.setInt(1, id);
                ResultSet rs = psCek.executeQuery();
                if (rs.next() && rs.getInt("stok") >= jumlahBeli) {
                    try (PreparedStatement psUpd = conn.prepareStatement(updateSql)) {
                        psUpd.setInt(1, jumlahBeli);
                        psUpd.setInt(2, id);
                        psUpd.executeUpdate();
                        conn.commit();
                        return true;
                    }
                }
            }
            conn.rollback();
        }
        return false;
    }
}
