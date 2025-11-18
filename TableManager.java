package DACS;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class TableManager extends JFrame {
    private JPanel tableGridPanel;
    private Map<Integer, JButton> tableButtons = new HashMap<>();
    private HashMap<Integer, String> tableStatus = new HashMap<>();
    private Map<Integer, DefaultTableModel> billTableModelMap = new HashMap<>();
    private JTable billTable;
    private int currentTableId = -1;

    private JComboBox<FoodCategoryItem> cbCategory;
    private JComboBox<FoodItem> cbFood;
    private DefaultTableModel currentBillModel;

    public TableManager() {
        setTitle("Ứng dụng quản lý quán cà phê");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());

        initMenuBar();
        initTableGrid();
        initRightPanel();

        loadTableStatuses(); // Load trạng thái từ CSDL

        setVisible(true);
    }

    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu adminMenu = new JMenu("Admin");
        JMenuItem manageItem = new JMenuItem("Quản lý");
        manageItem.addActionListener(e -> new Admin());
        adminMenu.add(manageItem);
        JMenuItem addTableItem = new JMenuItem("➕ Thêm bàn");
        addTableItem.addActionListener(e -> {
            String input = JOptionPane.showInputDialog(this, "Nhập số lượng bàn muốn thêm:");
            try {
                int numberToAdd = Integer.parseInt(input);
                if (numberToAdd <= 0) throw new NumberFormatException();
                addTablesToDatabase(numberToAdd);
                loadTableStatuses(); // cập nhật lại giao diện
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập số nguyên dương hợp lệ.");
            }
        });

        JMenuItem removeTableItem = new JMenuItem("❌ Xoá bàn");
        removeTableItem.addActionListener(e -> {
            String input = JOptionPane.showInputDialog(this, "Nhập số lượng bàn muốn xoá (từ cuối):");
            try {
                int numberToRemove = Integer.parseInt(input);
                if (numberToRemove <= 0) throw new NumberFormatException();
                removeTablesFromDatabase(numberToRemove);
                loadTableStatuses(); // cập nhật lại giao diện
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập số nguyên dương hợp lệ.");
            }
        });

        adminMenu.add(addTableItem);
        adminMenu.add(removeTableItem);


        JMenu accountMenu = new JMenu("Thông tin tài khoản");
        JMenuItem infoItem = new JMenuItem("Thông tin cá nhân");
        infoItem.addActionListener(e -> new AccountProfile());
        JMenuItem logoutItem = new JMenuItem("Đăng xuất");
        logoutItem.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn đăng xuất?",
                "Xác nhận đăng xuất",
                JOptionPane.YES_NO_OPTION
            );
            
            if (confirm == JOptionPane.YES_OPTION) {
                this.dispose(); // Đóng cửa sổ hiện tại

                // Mở lại giao diện đăng nhập nếu có
                new LoginWindow(); // Bạn phải có lớp LoginFrame tương ứng
            }
        });
        accountMenu.add(infoItem);
        accountMenu.add(logoutItem);

        JMenu viewMenu = new JMenu("Xem");
        JMenuItem refreshItem = new JMenuItem("🔄 Làm mới bàn ăn");
        refreshItem.addActionListener(e -> loadTableStatuses());
        viewMenu.add(refreshItem);

        menuBar.add(adminMenu);
        menuBar.add(accountMenu);
        menuBar.add(viewMenu);
        setJMenuBar(menuBar);
    }

    private void initTableGrid() {
        JPanel leftPanel = new JPanel(new BorderLayout());
        tableGridPanel = new JPanel(new GridLayout(4, 4, 10, 10));
        tableGridPanel.setBorder(BorderFactory.createTitledBorder("Danh sách bàn"));
        tableGridPanel.setPreferredSize(new Dimension(550, 0));

        for (int i = 1; i <= 16; i++) {
            JButton btn = new JButton();
            btn.setFont(new Font("Arial", Font.PLAIN, 12));
            int tableId = i;
            tableButtons.put(tableId, btn);
            tableStatus.put(tableId, "Trống");
            billTableModelMap.put(tableId, createNewBillModel());

            btn.addActionListener((ActionEvent e) -> {
                currentTableId = tableId;
                if (tableStatus.get(tableId).equals("Trống")) {
                    markTableAsOccupied(tableId);
                    tableStatus.put(tableId, "Có người");
                    updateButtonDisplay(tableId);
                }
                currentBillModel = billTableModelMap.get(currentTableId);
                billTable.setModel(currentBillModel);
            });

            tableGridPanel.add(btn);
        }

        leftPanel.add(tableGridPanel, BorderLayout.CENTER);
        getContentPane().add(leftPanel, BorderLayout.WEST);
    }
    private void addTablesToDatabase(int numberToAdd) {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // Tìm id lớn nhất hiện tại
            ResultSet rs = stmt.executeQuery("SELECT MAX(id) FROM TableFood");
            int lastId = rs.next() ? rs.getInt(1) : 0;

            PreparedStatement insertStmt = conn.prepareStatement("INSERT INTO TableFood (status) VALUES (N'Trống')");
            for (int i = 0; i < numberToAdd; i++) {
                insertStmt.addBatch();
            }

            insertStmt.executeBatch();
            JOptionPane.showMessageDialog(this, "Đã thêm " + numberToAdd + " bàn mới.");
            refreshTableGrid(); // cập nhật lại grid nút bàn
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void removeTablesFromDatabase(int numberToRemove) {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // Lấy ID lớn nhất của bàn hiện có
            ResultSet rs = stmt.executeQuery("SELECT MAX(id) FROM TableFood");
            int maxId = rs.next() ? rs.getInt(1) : 0;

            if (numberToRemove <= 0 || numberToRemove > maxId) {
                JOptionPane.showMessageDialog(this, "Số lượng bàn cần xoá không hợp lệ.");
                return;
            }

            // Chuẩn bị các câu lệnh
            String checkSql = "SELECT COUNT(*) FROM Bill WHERE idTable = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            PreparedStatement deleteStmt = conn.prepareStatement("DELETE FROM TableFood WHERE id = ?");

            int deletedCount = 0;

            // Duyệt từ bàn có ID cao nhất trở xuống
            for (int i = 0; i < numberToRemove; i++) {
                int tableId = maxId - i;

                // Kiểm tra xem bàn có trong Bill không
                checkStmt.setInt(1, tableId);
                ResultSet rsCheck = checkStmt.executeQuery();
                rsCheck.next();
                int usageCount = rsCheck.getInt(1);

                if (usageCount == 0) {
                    deleteStmt.setInt(1, tableId);
                    deleteStmt.addBatch();
                    deletedCount++;
                }
            }

            deleteStmt.executeBatch();
            JOptionPane.showMessageDialog(this, "Đã xoá " + deletedCount + " bàn (chỉ xoá bàn chưa từng có hóa đơn).");

            // Làm mới lại grid giao diện
            refreshTableGrid();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Có lỗi xảy ra khi xoá bàn.");
        }
    }

    private void refreshTableGrid() {
        tableGridPanel.removeAll();
        tableButtons.clear();
        tableStatus.clear();
        billTableModelMap.clear();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, status FROM TableFood")) {

            while (rs.next()) {
                int tableId = rs.getInt("id");
                String status = rs.getNString("status");

                JButton btn = new JButton();
                btn.setFont(new Font("Arial", Font.PLAIN, 12));
                tableButtons.put(tableId, btn);
                tableStatus.put(tableId, status);
                billTableModelMap.put(tableId, createNewBillModel());

                btn.addActionListener(e -> {
                    currentTableId = tableId;
                    if (tableStatus.get(tableId).equals("Trống")) {
                        markTableAsOccupied(tableId);
                        tableStatus.put(tableId, "Có người");
                        updateButtonDisplay(tableId);
                    }
                    currentBillModel = billTableModelMap.get(currentTableId);
                    billTable.setModel(currentBillModel);
                });

                updateButtonDisplay(tableId);
                tableGridPanel.add(btn);
            }

            tableGridPanel.revalidate();
            tableGridPanel.repaint();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    private void updateButtonDisplay(int tableId) {
        String status = tableStatus.get(tableId);
        JButton btn = tableButtons.get(tableId);
        btn.setText("<html><center><b>Bàn " + tableId + "</b><br/>" + status + "</center></html>");
        btn.setBackground("Có người".equals(status) ? Color.PINK : Color.LIGHT_GRAY);
    }

    private void loadTableStatuses() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, status FROM TableFood")) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String status = rs.getNString("status");
                tableStatus.put(id, status);
                updateButtonDisplay(id);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void markTableAsOccupied(int tableId) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("UPDATE TableFood SET status = N'Có người' WHERE id = ?")) {
            stmt.setInt(1, tableId);
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void markTableAsEmpty(int tableId) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("UPDATE TableFood SET status = N'Trống' WHERE id = ?")) {
            stmt.setInt(1, tableId);
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initRightPanel() {
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel foodPanel = new JPanel(new BorderLayout());
        cbCategory = new JComboBox<>();
        cbFood = new JComboBox<>();

        loadFoodCategories(cbCategory);
        cbCategory.addActionListener(e -> {
            FoodCategoryItem selected = (FoodCategoryItem) cbCategory.getSelectedItem();
            if (selected != null) {
                loadFoodsByCategory(selected.getId(), cbFood);
            }
        });

        JPanel comboPanel = new JPanel();
        comboPanel.setLayout(new BoxLayout(comboPanel, BoxLayout.Y_AXIS));
        comboPanel.add(cbCategory);
        comboPanel.add(Box.createVerticalStrut(5));
        comboPanel.add(cbFood);

        JButton btnAddFood = new JButton("Thêm món");
        JSpinner spnQuantity = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        ((JSpinner.DefaultEditor) spnQuantity.getEditor()).getTextField().setHorizontalAlignment(JTextField.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.add(btnAddFood);
        actionPanel.add(spnQuantity);

        foodPanel.add(comboPanel, BorderLayout.CENTER);
        foodPanel.add(actionPanel, BorderLayout.EAST);

        String[] columnNames = {"Tên món", "Số lượng", "Đơn giá", "Thành tiền"};
        currentBillModel = new DefaultTableModel(columnNames, 0);
        billTable = new JTable(currentBillModel);
        JScrollPane scrollPane = new JScrollPane(billTable);

        btnAddFood.addActionListener(e -> {
            if (currentTableId == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn bàn trước.");
                return;
            }
            FoodItem selected = (FoodItem) cbFood.getSelectedItem();
            int quantity = (int) spnQuantity.getValue();
            if (selected != null) {
                String foodName = selected.getName();
                double unitPrice = selected.getPrice();
                double total = quantity * unitPrice;
                System.out.println("➕ Thêm món: " + foodName + " SL: " + quantity + " ĐG: " + unitPrice + " Tổng: " + total);
                billTableModelMap.get(currentTableId).addRow(new Object[]{foodName, quantity, unitPrice, total});
                billTable.setModel(billTableModelMap.get(currentTableId));
            }
        });

        JButton btnCheckout = new JButton("Thanh toán");
        btnCheckout.addActionListener(e -> {
            if (currentTableId == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn bàn để thanh toán.");
                return;
            }
            saveBillToDatabase(currentTableId);
            DefaultTableModel model = billTableModelMap.get(currentTableId);
            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Không có món nào để thanh toán.");
                return;
            }
            tableStatus.put(currentTableId, "Trống");
            JButton btn = tableButtons.get(currentTableId);
            btn.setText(formatTableText(currentTableId, false));
            btn.setBackground(Color.LIGHT_GRAY);
            model.setRowCount(0);
            billTable.setModel(model);
            JOptionPane.showMessageDialog(this, "Thanh toán thành công cho bàn " + currentTableId);
        });

        rightPanel.add(foodPanel, BorderLayout.NORTH);
        rightPanel.add(scrollPane, BorderLayout.CENTER);
        rightPanel.add(btnCheckout, BorderLayout.SOUTH);

        getContentPane().add(rightPanel, BorderLayout.CENTER);
    }
    
    private DefaultTableModel createNewBillModel() {
        return new DefaultTableModel(new String[]{"Tên món", "Số lượng", "Đơn giá", "Thành tiền"}, 0);
    }

    private String formatTableText(int tableNumber, boolean hasCustomer) {
        return "<html><center><b>Bàn " + tableNumber + "</b><br/>" + (hasCustomer ? "Có người" : "Trống") + "</center></html>";
    }

    private void loadFoodCategories(JComboBox<FoodCategoryItem> cbCategory) {
        try (Connection conn = DatabaseConnection.getConnection();
             var stmt = conn.prepareStatement("SELECT id, name FROM FoodCategory");
             var rs = stmt.executeQuery()) {
            while (rs.next()) {
                cbCategory.addItem(new FoodCategoryItem(rs.getInt("id"), rs.getNString("name")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadFoodsByCategory(int categoryId, JComboBox<FoodItem> cbFood) {
        cbFood.removeAllItems();
        try (Connection conn = DatabaseConnection.getConnection();
             var stmt = conn.prepareStatement("SELECT id, name, price FROM Food WHERE idCategory = ?")) {
            stmt.setInt(1, categoryId);
            var rs = stmt.executeQuery();
            while (rs.next()) {
                cbFood.addItem(new FoodItem(rs.getInt("id"), rs.getNString("name"), rs.getDouble("price")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveBillToDatabase(int tableId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            DefaultTableModel model = billTableModelMap.get(tableId);
            double totalAmount = 0;
            for (int i = 0; i < model.getRowCount(); i++) {
                Object value = model.getValueAt(i, 3);
                if (value instanceof Number) totalAmount += ((Number) value).doubleValue();
                else totalAmount += Double.parseDouble(value.toString());
            }
            String insertBillSQL = "INSERT INTO Bill (DateCheckIn, DateCheckOut, idTable, status, totalAmount) VALUES (GETDATE(), GETDATE(), ?, 1, ?)";
            PreparedStatement billStmt = conn.prepareStatement(insertBillSQL, Statement.RETURN_GENERATED_KEYS);
            billStmt.setInt(1, tableId);
            billStmt.setDouble(2, totalAmount);
            billStmt.executeUpdate();

            ResultSet generatedKeys = billStmt.getGeneratedKeys();
            int billId = generatedKeys.next() ? generatedKeys.getInt(1) : -1;
            if (billId == -1) throw new SQLException("Không lấy được ID hóa đơn mới.");

            String insertInfoSQL = "INSERT INTO BillInfo (idBill, idFood, count) VALUES (?, ?, ?)";
            PreparedStatement infoStmt = conn.prepareStatement(insertInfoSQL);

            for (int i = 0; i < model.getRowCount(); i++) {
                int foodId = getFoodIdByName(conn, model.getValueAt(i, 0).toString());
                if (foodId != -1) {
                    infoStmt.setInt(1, billId);
                    infoStmt.setInt(2, foodId);
                    infoStmt.setInt(3, (int) model.getValueAt(i, 1));
                    infoStmt.addBatch();
                }
            }
            infoStmt.executeBatch();

            PreparedStatement updateTableStmt = conn.prepareStatement("UPDATE TableFood SET status = 'Trống' WHERE id = ?");
            updateTableStmt.setInt(1, tableId);
            updateTableStmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private int getFoodIdByName(Connection conn, String foodName) throws SQLException {
        String sql = "SELECT id FROM Food WHERE name = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setNString(1, foodName);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? rs.getInt("id") : -1;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TableManager::new);
    }
}
