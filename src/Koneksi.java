import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Koneksi {
    private static final String URL = "jdbc:mysql://localhost:3306/toko_kopi?useSSL=false&serverTimezone=Asia/Makassar";
    private static final String USER = "root";
    private static final String PASS = ""; // Sesuaikan dengan password MySQL Anda

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL Connector/J tidak ditemukan di classpath!", e);
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
