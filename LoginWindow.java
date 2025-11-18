package DACS;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.security.MessageDigest;

public class LoginWindow extends JFrame {
    private JTextField txfLogin;
    private JPasswordField pfPassWord;

    public LoginWindow() {
        setTitle("Đăng nhập");
        setSize(500, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(30, 33, 36));

        JLabel lblTitle = new JLabel("Chào mừng trở lại!");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setBounds(30, 20, 300, 30);
        add(lblTitle);

        JLabel lblUser = new JLabel("Tên đăng nhập");
        lblUser.setForeground(Color.LIGHT_GRAY);
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblUser.setBounds(30, 70, 150, 25);
        add(lblUser);

        txfLogin = new JTextField();
        txfLogin.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txfLogin.setBounds(30, 100, 420, 35);
        txfLogin.setBackground(new Color(50, 53, 56));
        txfLogin.setForeground(Color.WHITE);
        txfLogin.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        add(txfLogin);

        JLabel lblPass = new JLabel("Mật khẩu");
        lblPass.setForeground(Color.LIGHT_GRAY);
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblPass.setBounds(30, 150, 150, 25);
        add(lblPass);

        pfPassWord = new JPasswordField();
        pfPassWord.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        pfPassWord.setBounds(30, 180, 420, 35);
        pfPassWord.setBackground(new Color(50, 53, 56));
        pfPassWord.setForeground(Color.WHITE);
        pfPassWord.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        add(pfPassWord);

        JButton btnLogin = new JButton("Đăng nhập");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnLogin.setBounds(60, 240, 150, 40);
        btnLogin.setFocusPainted(false);
        btnLogin.setBackground(new Color(0, 153, 153));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        add(btnLogin);

        JButton btnExit = new JButton("Thoát");
        btnExit.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnExit.setBounds(270, 240, 150, 40);
        btnExit.setFocusPainted(false);
        btnExit.setBackground(new Color(200, 55, 55));
        btnExit.setForeground(Color.WHITE);
        btnExit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        add(btnExit);

        // ===== Hyperlink: Đăng ký tài khoản =====
        JLabel lblRegisterHint = new JLabel("<html><u>Bạn chưa có tài khoản? Đăng ký ngay</u></html>");
        lblRegisterHint.setForeground(new Color(170, 170, 255));
        lblRegisterHint.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblRegisterHint.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        int frameWidth = getWidth();
        int labelWidth = 250;
        int x = (frameWidth - labelWidth) / 2;
        lblRegisterHint.setBounds(x, 310, labelWidth, 30);
        add(lblRegisterHint);

        lblRegisterHint.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new RegisterWindow(); // Mở form đăng ký
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                lblRegisterHint.setForeground(new Color(200, 200, 255));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                lblRegisterHint.setForeground(new Color(170, 170, 255));
            }
        });

        // ===== Sự kiện nút =====
        btnLogin.addActionListener(e -> {
            String user = txfLogin.getText().trim();
            String pass = String.valueOf(pfPassWord.getPassword()).trim();

            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
                return;
            }

            if (kiemTraDangNhap(user, pass)) {
                JOptionPane.showMessageDialog(this, "Đăng nhập thành công!");
                new TableManager(); // Mở màn hình tiếp theo
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Sai tên đăng nhập hoặc mật khẩu.", "Lỗi đăng nhập", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnExit.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn thoát không?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
            }
        });

        setVisible(true);
    }

    public String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1"); // Đổi từ SHA-256 -> SHA-1
            byte[] hashed = md.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashed) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Lỗi mã hóa mật khẩu", e);
        }
    }


    public boolean kiemTraDangNhap(String username, String password) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            conn = DriverManager.getConnection(
                "jdbc:sqlserver://localhost:1433;databaseName=QuanLyQuanCafe;encrypt=true;trustServerCertificate=true",
                "sa", "123456789"
            );
            String sql = "SELECT * FROM Account WHERE UserName = ? AND PassWord = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, hashPassword(password));
            rs = stmt.executeQuery();
            return rs.next();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Lỗi kết nối CSDL: " + e.getMessage());
            return false;
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception e) {}
            try { if (stmt != null) stmt.close(); } catch (Exception e) {}
            try { if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginWindow::new);
    }
}