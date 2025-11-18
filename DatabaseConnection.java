package DACS;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
	private static final String URL = "jdbc:sqlserver://DESKTOP-LAPTOP:1433;databaseName=QuanLyQuanCafe;encrypt=true;trustServerCertificate=true";
    private static final String USER = "sa"; // Thay bằng username của bạn
    private static final String PASSWORD = "123456789"; // Thay bằng mật khẩu của bạn

    public static Connection getConnection() {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            //System.out.println("Kết nối thành công!");
            return conn;
        } catch (SQLException e) {
            System.out.println("Lỗi kết nối SQL Server:");
            e.printStackTrace();
            return null;
        }
    }
}

