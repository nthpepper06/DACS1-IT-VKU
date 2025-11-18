package DACS;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import com.toedter.calendar.JDateChooser;
import java.awt.*;
import java.awt.event.*;
import java.security.MessageDigest;
import java.sql.*;
import chat.BubbleChatPanel;


public class Admin extends JFrame {
    private JTable tblBill, tblFood, tblCategory, tblTable, tblAccount;
    private JDateChooser dcFromDate, dcToDate;
    private JTextField tfSearchFoodName, tfFoodName, tfTableName, tfDisplayName;
    private JComboBox<ComboItem> cbFoodCategory;
    private JComboBox<String> cbAccountType, cbTableStatus;
    private JTextField tfCategoryName, tfAccountUsername, tfAccountDisplayName;
    private JTextField tfUsername, tfPassword;
    private DefaultTableModel foodModel;	
    private DefaultTableModel categoryModel, tableModel, accountModel;
    private JSpinner spnPrice;
	private boolean isAdmin;

    public Admin() {
        setTitle("Quản lý hệ thống");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());
        JTabbedPane tabbedPane = new JTabbedPane();
        getContentPane().add(tabbedPane);

        initAccountTab(tabbedPane);
        setVisible(true);
        // Tab Doanh thu
        JPanel tcBill = new JPanel(new BorderLayout(10, 10));
        tcBill.setBorder(new EmptyBorder(10, 10, 10, 10));
        tabbedPane.addTab("📊 Doanh thu", tcBill);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        dcFromDate = new JDateChooser();
        dcToDate = new JDateChooser();
        JButton btnView = new JButton("Xem báo cáo");

        filterPanel.add(new JLabel("Từ ngày:"));
        filterPanel.add(dcFromDate);
        filterPanel.add(new JLabel("Đến ngày:"));
        filterPanel.add(dcToDate);
        filterPanel.add(btnView);

        tblBill = new JTable(new DefaultTableModel(new String[]{"Ngày", "Tổng doanh thu"}, 0));
        JScrollPane scrollPane = new JScrollPane(tblBill);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Bảng thống kê doanh thu"));

        tcBill.add(filterPanel, BorderLayout.NORTH);
        tcBill.add(scrollPane, BorderLayout.CENTER);

        btnView.addActionListener(e -> {
            java.util.Date from = dcFromDate.getDate();
            java.util.Date to = dcToDate.getDate();

            if (from == null || to == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn cả hai ngày bắt đầu và kết thúc.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
                return;
            }

            showRevenue(from, to);
        });

        
        // Tab Thức ăn
        JPanel foodPanel = new JPanel(new BorderLayout(10, 10));
        foodPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        tabbedPane.addTab("🍽 Thức ăn", foodPanel);

        foodModel = new DefaultTableModel(new String[]{"ID", "Tên món", "Giá (VND)"}, 0);
        tblFood = new JTable(foodModel);
        JScrollPane foodScroll = new JScrollPane(tblFood);
        foodPanel.add(foodScroll, BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tfFoodName = new JTextField(15);
        spnPrice = new JSpinner(new SpinnerNumberModel(10000, 1000, 1000000, 1000));
        cbFoodCategory = new JComboBox<>();
        loadCategories();

        JButton btnAddFood = new JButton("Thêm món");
        JButton btnEditFood = new JButton("Sửa món");
        JButton btnDeleteFood = new JButton("Xoá món");

        inputPanel.add(new JLabel("Tên món:"));
        inputPanel.add(tfFoodName);
        inputPanel.add(new JLabel("Giá:"));
        inputPanel.add(spnPrice);
        inputPanel.add(new JLabel("Danh mục:"));
        inputPanel.add(cbFoodCategory);
        inputPanel.add(btnAddFood);
        inputPanel.add(btnEditFood);
        inputPanel.add(btnDeleteFood);

        foodPanel.add(inputPanel, BorderLayout.NORTH);

        btnAddFood.addActionListener(e -> {
            String name = tfFoodName.getText().trim();
            int price = (int) spnPrice.getValue();
            ComboItem selectedCategory = (ComboItem) cbFoodCategory.getSelectedItem();
            if (name.isEmpty() || selectedCategory == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập tên món và chọn danh mục.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("INSERT INTO Food (name, price, idCategory) VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                stmt.setNString(1, name);
                stmt.setInt(2, price);
                stmt.setInt(3, selectedCategory.getId());
                int affected = stmt.executeUpdate();
                if (affected > 0) {
                    ResultSet rs = stmt.getGeneratedKeys();
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        foodModel.addRow(new Object[]{id, name, price});
                        tfFoodName.setText("");
                        spnPrice.setValue(10000);
                        JOptionPane.showMessageDialog(this, "Đã thêm món mới thành công.");
                    }
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi thêm món ăn.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnEditFood.addActionListener(e -> {
            int selectedRow = tblFood.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn món cần sửa.", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int foodId = (int) foodModel.getValueAt(selectedRow, 0);
            String newName = tfFoodName.getText().trim();
            int newPrice = (int) spnPrice.getValue();
            ComboItem newCategory = (ComboItem) cbFoodCategory.getSelectedItem();

            if (newName.isEmpty() || newCategory == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("UPDATE Food SET name = ?, price = ?, idCategory = ? WHERE id = ?")) {
                stmt.setNString(1, newName);
                stmt.setInt(2, newPrice);
                stmt.setInt(3, newCategory.getId());
                stmt.setInt(4, foodId);
                int updated = stmt.executeUpdate();
                if (updated > 0) {
                    foodModel.setValueAt(newName, selectedRow, 1);
                    foodModel.setValueAt(newPrice, selectedRow, 2);
                    JOptionPane.showMessageDialog(this, "Cập nhật món ăn thành công.");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật món ăn.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDeleteFood.addActionListener(e -> {
            int selectedRow = tblFood.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn món cần xoá.", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xoá món này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            int foodId = (int) foodModel.getValueAt(selectedRow, 0);

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("DELETE FROM Food WHERE id = ?")) {
                stmt.setInt(1, foodId);
                stmt.executeUpdate();

                foodModel.removeRow(selectedRow);
                JOptionPane.showMessageDialog(this, "Xoá món thành công.");
            } catch (SQLException ex) {
                if (ex.getMessage().contains("REFERENCE constraint")) {
                    JOptionPane.showMessageDialog(this, "Không thể xoá vì món đang tồn tại trong hoá đơn.", "Lỗi ràng buộc", JOptionPane.ERROR_MESSAGE);
                } else {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Lỗi khi xoá món.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        loadAllFoods();

     // Tab Danh mục
        JPanel categoryPanel = new JPanel(new BorderLayout(10, 10));
        categoryPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        tabbedPane.addTab("📁 Danh mục", categoryPanel);

        categoryModel = new DefaultTableModel(new String[]{"ID", "Tên danh mục"}, 0);
        tblCategory = new JTable(categoryModel);
        JScrollPane catScroll = new JScrollPane(tblCategory);
        categoryPanel.add(catScroll, BorderLayout.CENTER);

        JPanel catInput = new JPanel();
        tfCategoryName = new JTextField(15);
        JButton btnAddCat = new JButton("Thêm");
        JButton btnDelCat = new JButton("Xoá");
        JButton btnUpdateCat = new JButton("Sửa");

        btnAddCat.addActionListener(e -> {
            String name = tfCategoryName.getText().trim();
            if (name.isEmpty()) return;
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("INSERT INTO FoodCategory(name) VALUES(?)", Statement.RETURN_GENERATED_KEYS)) {
                stmt.setNString(1, name);
                stmt.executeUpdate();
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) categoryModel.addRow(new Object[]{rs.getInt(1), name});
                tfCategoryName.setText("");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        btnDelCat.addActionListener(e -> {
            int row = tblCategory.getSelectedRow();
            if (row == -1) return;
            int id = (int) categoryModel.getValueAt(row, 0);
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("DELETE FROM FoodCategory WHERE id = ?")) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
                categoryModel.removeRow(row);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        btnUpdateCat.addActionListener(e -> {
            int row = tblCategory.getSelectedRow();
            if (row == -1) return;
            int id = (int) categoryModel.getValueAt(row, 0);
            String newName = tfCategoryName.getText().trim();
            if (newName.isEmpty()) return;
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("UPDATE FoodCategory SET name = ? WHERE id = ?")) {
                stmt.setNString(1, newName);
                stmt.setInt(2, id);
                stmt.executeUpdate();
                categoryModel.setValueAt(newName, row, 1);
                tfCategoryName.setText("");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        catInput.add(new JLabel("Tên danh mục:"));
        catInput.add(tfCategoryName);
        catInput.add(btnAddCat);
        catInput.add(btnDelCat);
        catInput.add(btnUpdateCat);
        categoryPanel.add(catInput, BorderLayout.NORTH);

        // Load categories from database on startup
        loadAllCategories();

     // Tab Bàn ăn
        JPanel tablePanel = new JPanel(new BorderLayout(10, 10));
        tablePanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        tabbedPane.addTab("🪑 Bàn ăn", tablePanel);

        tableModel = new DefaultTableModel(new String[]{"ID", "Tên bàn", "Trạng thái"}, 0);
        tblTable = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(tblTable);
        tablePanel.add(tableScroll, BorderLayout.CENTER);

        JPanel tableInput = new JPanel();
        tfTableName = new JTextField(15);
        cbTableStatus = new JComboBox<>(new String[]{"Trống", "Có người"});
        JButton btnAddTable = new JButton("Thêm");
        JButton btnDelTable = new JButton("Xoá");
        JButton btnUpdateTable = new JButton("Sửa");

        btnAddTable.addActionListener(e -> {
            String name = tfTableName.getText().trim();
            String status = (String) cbTableStatus.getSelectedItem();
            if (name.isEmpty()) return;
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("INSERT INTO TableFood(name, status) VALUES(?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                stmt.setNString(1, name);
                stmt.setNString(2, status);
                stmt.executeUpdate();
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) tableModel.addRow(new Object[]{rs.getInt(1), name, status});
                tfTableName.setText("");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        btnDelTable.addActionListener(e -> {
            int row = tblTable.getSelectedRow();
            if (row == -1) return;
            int id = (int) tableModel.getValueAt(row, 0);
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("DELETE FROM TableFood WHERE id = ?")) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
                tableModel.removeRow(row);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        btnUpdateTable.addActionListener(e -> {
            int row = tblTable.getSelectedRow();
            if (row == -1) return;
            int id = (int) tableModel.getValueAt(row, 0);
            String newName = tfTableName.getText().trim();
            String newStatus = (String) cbTableStatus.getSelectedItem();
            if (newName.isEmpty()) return;
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("UPDATE TableFood SET name = ?, status = ? WHERE id = ?")) {
                stmt.setNString(1, newName);
                stmt.setNString(2, newStatus);
                stmt.setInt(3, id);
                stmt.executeUpdate();
                tableModel.setValueAt(newName, row, 1);
                tableModel.setValueAt(newStatus, row, 2);
                tfTableName.setText("");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        tableInput.add(new JLabel("Tên bàn:"));
        tableInput.add(tfTableName);
        tableInput.add(new JLabel("Trạng thái:"));
        tableInput.add(cbTableStatus);
        tableInput.add(btnAddTable);
        tableInput.add(btnDelTable);
        tableInput.add(btnUpdateTable);
        tablePanel.add(tableInput, BorderLayout.NORTH);

        // Load data
        loadAllCategories();
        loadAllTables();

        // Tab CSKH
        JPanel panel_4 = new JPanel();
        tabbedPane.addTab("💬 CSKH", null, panel_4, null);
        panel_4.setLayout(new BorderLayout()); // Dùng layout auto co giãn
        panel_4.add(new BubbleChatPanel(), BorderLayout.CENTER); // Không cần setBounds
        setVisible(true);
    }
	private void initAccountTab(JTabbedPane tabbedPane) {
        accountModel = new DefaultTableModel(new String[]{"Tài khoản", "Tên hiển thị", "Loại"}, 0);
        tblAccount = new JTable(accountModel);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Tài khoản"));
        panel.add(new JScrollPane(tblAccount), BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new FlowLayout());
        tfUsername = new JTextField(10);
        tfDisplayName = new JTextField(10);
        tfPassword = new JTextField(8);
        cbAccountType = new JComboBox<>(new String[]{"User", "Admin"});

        JButton btnAdd = new JButton("Thêm");
        JButton btnUpdate = new JButton("Sửa");
        JButton btnDelete = new JButton("Xoá");
        JButton btnRefresh = new JButton("Tải lại");

        inputPanel.add(new JLabel("Tên đăng nhập:"));
        inputPanel.add(tfUsername);
        inputPanel.add(new JLabel("Hiển thị:"));
        inputPanel.add(tfDisplayName);
        inputPanel.add(new JLabel("Mật khẩu:"));
        inputPanel.add(tfPassword);
        inputPanel.add(new JLabel("Loại:"));
        inputPanel.add(cbAccountType);
        inputPanel.add(btnAdd);
        inputPanel.add(btnUpdate);
        inputPanel.add(btnDelete);
        inputPanel.add(btnRefresh);

        panel.add(inputPanel, BorderLayout.NORTH);
        tabbedPane.addTab("👤 Tài khoản", panel);

        btnAdd.addActionListener(e -> addAccount());
        btnUpdate.addActionListener(e -> updateAccount());
        btnDelete.addActionListener(e -> deleteAccount());
        btnRefresh.addActionListener(e -> loadAccounts());

        tblAccount.getSelectionModel().addListSelectionListener(e -> fillAccountForm());

        loadAccounts();
    }
    private void fillAccountForm() {
        int row = tblAccount.getSelectedRow();
        if (row != -1) {
            tfUsername.setText(accountModel.getValueAt(row, 0).toString());
            tfDisplayName.setText(accountModel.getValueAt(row, 1).toString());
            cbAccountType.setSelectedItem(accountModel.getValueAt(row, 2).toString());
        }
    }
    private void loadAccounts() {
        accountModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM Account");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String user = rs.getString("UserName");
                String display = rs.getString("DisplayName");
                int type = rs.getInt("Type");
                accountModel.addRow(new Object[]{user, display, type == 1 ? "Admin" : "User"});
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void addAccount() {
        String username = tfUsername.getText().trim();
        String display = tfDisplayName.getText().trim();
        String password = tfPassword.getText().trim();
        int type = cbAccountType.getSelectedIndex();

        if (username.isEmpty() || display.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng điền đầy đủ thông tin");
            return;
        }

        try {
            // Mã hoá mật khẩu bằng SHA-1
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] hashBytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) sb.append(String.format("%02x", b));
            String hashedPassword = sb.toString();

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("INSERT INTO Account(UserName, DisplayName, PassWord, Type) VALUES (?, ?, ?, ?)");) {
                stmt.setString(1, username);
                stmt.setNString(2, display);
                stmt.setString(3, hashedPassword);
                stmt.setInt(4, type);
                stmt.executeUpdate();
                loadAccounts();
                tfUsername.setText("");
                tfDisplayName.setText("");
                tfPassword.setText("");
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi thêm tài khoản.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateAccount() {
        int row = tblAccount.getSelectedRow();
        if (row == -1) return;

        String originalUsername = accountModel.getValueAt(row, 0).toString(); // lấy tên gốc từ bảng
        String newUsername = tfUsername.getText().trim();
        String display = tfDisplayName.getText().trim();
        String password = tfPassword.getText().trim();
        int type = cbAccountType.getSelectedIndex();

        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement stmt;
            if (!password.isEmpty()) {
                MessageDigest md = MessageDigest.getInstance("SHA-1");
                byte[] hashed = md.digest(password.getBytes());
                StringBuilder sb = new StringBuilder();
                for (byte b : hashed) sb.append(String.format("%02x", b));
                String hashedPass = sb.toString();

                stmt = conn.prepareStatement(
                    "UPDATE Account SET UserName = ?, DisplayName = ?, PassWord = ?, Type = ? WHERE UserName = ?"
                );
                stmt.setString(1, newUsername);
                stmt.setNString(2, display);
                stmt.setString(3, hashedPass);
                stmt.setInt(4, type);
                stmt.setString(5, originalUsername);
            } else {
                stmt = conn.prepareStatement(
                    "UPDATE Account SET UserName = ?, DisplayName = ?, Type = ? WHERE UserName = ?"
                );
                stmt.setString(1, newUsername);
                stmt.setNString(2, display);
                stmt.setInt(3, type);
                stmt.setString(4, originalUsername);
            }
            stmt.executeUpdate();
            stmt.close();
            loadAccounts();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void deleteAccount() {
        int row = tblAccount.getSelectedRow();
        if (row == -1) return;
        String username = accountModel.getValueAt(row, 0).toString();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM Account WHERE UserName = ?")) {
            stmt.setString(1, username);
            stmt.executeUpdate();
            loadAccounts();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void loadAllFoods() {
        foodModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, name, price FROM Food")) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getNString("name");
                double price = rs.getDouble("price");
                foodModel.addRow(new Object[]{id, name, price});
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi tải danh sách thức ăn.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void loadAllTables() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, name, status FROM TableFood")) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getNString("name");
                String status = rs.getNString("status");
                tableModel.addRow(new Object[]{id, name, status});
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadCategories() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, name FROM FoodCategory")) {
            while (rs.next()) {
                cbFoodCategory.addItem(new ComboItem(rs.getInt("id"), rs.getNString("name")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    private void loadAllCategories() {
        categoryModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, name FROM FoodCategory")) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getNString("name");
                categoryModel.addRow(new Object[]{id, name});
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void showRevenue(java.util.Date from, java.util.Date to) {
        DefaultTableModel model = (DefaultTableModel) tblBill.getModel();
        model.setRowCount(0);

        String sql = "SELECT CAST(DateCheckOut AS DATE) AS [Date], SUM(totalAmount) AS Revenue " +
                     "FROM Bill WHERE status = 1 AND DateCheckOut BETWEEN ? AND ? " +
                     "GROUP BY CAST(DateCheckOut AS DATE) ORDER BY [Date]";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, new java.sql.Date(from.getTime()));
            stmt.setDate(2, new java.sql.Date(to.getTime()));

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String date = rs.getString("Date");
                double revenue = rs.getDouble("Revenue");
                model.addRow(new Object[]{date, String.format("%,.0f VND", revenue)});
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Không thể tải dữ liệu doanh thu.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Admin::new);
    }
}

class ComboItem {
    private int id;
    private String name;

    public ComboItem(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    @Override
    public String toString() {
        return name;
    }
}
