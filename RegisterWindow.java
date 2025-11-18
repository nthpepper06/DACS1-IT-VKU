package DACS;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.security.MessageDigest;

public class RegisterWindow extends JFrame {
    private JTextField txtUser;
    private JPasswordField txtPass, txtConfirm;

    public RegisterWindow() {
        setTitle("Đăng ký tài khoản mới");
        setSize(480, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(30, 33, 36));

        JLabel lblUser = new JLabel("Tên đăng nhập");
        lblUser.setForeground(Color.LIGHT_GRAY);
        lblUser.setBounds(30, 30, 150, 20);
        add(lblUser);

        txtUser = new JTextField();
        txtUser.setBounds(30, 55, 400, 35);
        txtUser.setBackground(new Color(50, 53, 56));
        txtUser.setForeground(Color.WHITE);
        txtUser.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(txtUser);

        JLabel lblPass = new JLabel("Mật khẩu");
        lblPass.setForeground(Color.LIGHT_GRAY);
        lblPass.setBounds(30, 100, 150, 20);
        add(lblPass);

        txtPass = new JPasswordField();
        txtPass.setBounds(30, 125, 400, 35);
        txtPass.setBackground(new Color(50, 53, 56));
        txtPass.setForeground(Color.WHITE);
        txtPass.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(txtPass);

        JLabel lblConfirm = new JLabel("Nhập lại mật khẩu");
        lblConfirm.setForeground(Color.LIGHT_GRAY);
        lblConfirm.setBounds(30, 170, 200, 20);
        add(lblConfirm);

        txtConfirm = new JPasswordField();
        txtConfirm.setBounds(30, 195, 400, 35);
        txtConfirm.setBackground(new Color(50, 53, 56));
        txtConfirm.setForeground(Color.WHITE);
        txtConfirm.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(txtConfirm);

        JButton btnCreate = new JButton("Tạo tài khoản");
        btnCreate.setBounds(140, 250, 180, 40);
        btnCreate.setBackground(new Color(0, 153, 153));
        btnCreate.setForeground(Color.WHITE);
        btnCreate.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnCreate.setCursor(new Cursor(Cursor.HAND_CURSOR));
        add(btnCreate);

        btnCreate.addActionListener(e -> dangKyTaiKhoan());

        setVisible(true);
    }

    private void dangKyTaiKhoan() {
        String user = txtUser.getText().trim();
        String pass = String.valueOf(txtPass.getPassword()).trim();
        String confirm = String.valueOf(txtConfirm.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin.");
            return;
        }

        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Mật khẩu không khớp.");
            return;
        }

        try {
            Connection conn = DriverManager.getConnection(
                "jdbc:sqlserver://localhost:1433;databaseName=QuanLyQuanCafe;encrypt=true;trustServerCertificate=true",
                "sa", "123456789"
            );

            PreparedStatement checkStmt = conn.prepareStatement("SELECT * FROM Account WHERE UserName = ?");
            checkStmt.setString(1, user);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Tên đăng nhập đã tồn tại.");
                return;
            }


            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Tên đăng nhập đã tồn tại.");
                return;
            }

            PreparedStatement insertStmt = conn.prepareStatement(
            	    "INSERT INTO Account (UserName, PassWord, DisplayName, Type) VALUES (?, ?, ?, ?)");
            	insertStmt.setString(1, user);
            	insertStmt.setString(2, hashPassword(pass));
            	insertStmt.setString(3, user);        // DisplayName mặc định: dùng UserName luôn
            	insertStmt.setInt(4, 0);              // Mặc định là staff (0)
            	insertStmt.executeUpdate();


            JOptionPane.showMessageDialog(this, "Tạo tài khoản thành công!");
            dispose();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
        }
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashed = md.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashed) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Lỗi mã hóa mật khẩu", e);
        }
    }
}

