package view;

import database.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.util.HashSet;
import java.util.Set;

public class SachForm extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField txtMaSach;
    private JTextField txtTenSach;
    private JTextField txtTacGia;
    private JTextField txtMaTheLoai;
    private JTextField txtSoLuong;
    private JTextField txtTimKiem;

    private JComboBox<String> cboTheLoai;

    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnRefresh;
    private JButton btnTim;
    private JButton btnLocTL;
    private JButton btnHienTatCa;

    private JLabel lblTongDauSach;
    private JLabel lblTongBanSao;
    private JLabel lblHetHang;

    // Bảng màu đồng bộ
    private final Color NAVY_DARK = new Color(15, 45, 95);
    private final Color BG_LIGHT = new Color(240, 244, 248);
    private final Color GREEN_COLOR = new Color(40, 167, 69);
    private final Color BLUE_COLOR = new Color(33, 150, 243);
    private final Color RED_COLOR = new Color(220, 53, 69);
    private final Color GRAY_COLOR = new Color(108, 117, 125);
    private final Color PINK_ACCENT = new Color(200, 60, 100);
    private final Color ROW_ALT = new Color(215, 240, 248);

    public SachForm() {
        setLayout(new BorderLayout());
        setBackground(BG_LIGHT);

        initComponents();
        initEvents();
        loadDataToTable();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 12));
        mainPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        mainPanel.setBackground(BG_LIGHT);

        // Top: Tiêu đề + 3 thẻ thống kê sách
        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 2));
        titlePanel.setOpaque(false);

        JLabel lblTitle = new JLabel("QUẢN LÝ SÁCH THƯ VIỆN");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(NAVY_DARK);

        JLabel lblSub = new JLabel("Quản lý danh mục đầu sách, thể loại và số lượng tồn kho");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(new Color(90, 100, 115));

        titlePanel.add(lblTitle);
        titlePanel.add(lblSub);

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        statsPanel.setOpaque(false);

        lblTongDauSach = new JLabel("0");
        lblTongBanSao = new JLabel("0");
        lblHetHang = new JLabel("0");

        statsPanel.add(createStatCard("TỔNG ĐẦU SÁCH", lblTongDauSach, BLUE_COLOR));
        statsPanel.add(createStatCard("TỔNG SỐ LƯỢNG SÁCH", lblTongBanSao, GREEN_COLOR));
        statsPanel.add(createStatCard("SẮP / HẾT SÁCH (<= 2)", lblHetHang, PINK_ACCENT));

        topSection.add(titlePanel, BorderLayout.NORTH);
        topSection.add(statsPanel, BorderLayout.CENTER);
        mainPanel.add(topSection, BorderLayout.NORTH);

        // Center: Form nhập liệu + Tìm kiếm/Lọc + Bảng
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setOpaque(false);

        JPanel panelInput = new JPanel(new GridBagLayout());
        panelInput.setBackground(Color.WHITE);
        panelInput.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(210, 218, 226)),
                "THÔNG TIN SÁCH (tblSach)",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), NAVY_DARK
            ),
            new EmptyBorder(8, 12, 8, 12)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtMaSach = createStyledTextField();
        txtTenSach = createStyledTextField();
        txtTacGia = createStyledTextField();
        txtMaTheLoai = createStyledTextField();
        txtSoLuong = createStyledTextField();

        addField(panelInput, gbc, 0, 0, "Mã Sách:", txtMaSach);
        addField(panelInput, gbc, 0, 2, "Tên Sách:", txtTenSach);

        addField(panelInput, gbc, 1, 0, "Tác Giả:", txtTacGia);
        addField(panelInput, gbc, 1, 2, "Mã Thể Loại:", txtMaTheLoai);

        addField(panelInput, gbc, 2, 0, "Số Lượng:", txtSoLuong);
        // Cột phải dòng 3 để trống gọn gàng
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.weightx = 0;
        panelInput.add(new JLabel(""), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1;
        panelInput.add(new JLabel(""), gbc);

        // Thanh tìm kiếm và lọc thể loại
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createLineBorder(new Color(210, 218, 226)));

        txtTimKiem = createStyledTextField();
        txtTimKiem.setPreferredSize(new Dimension(180, 30));
        btnTim = createButton("Tìm kiếm", BLUE_COLOR, new Dimension(105, 32));

        cboTheLoai = new JComboBox<>(new String[]{"Tất cả"});
        cboTheLoai.setPreferredSize(new Dimension(125, 30));
        btnLocTL = createButton("Lọc thể loại", GREEN_COLOR, new Dimension(115, 32));
        btnHienTatCa = createButton("Hiện tất cả", GRAY_COLOR, new Dimension(110, 32));

        filterPanel.add(new JLabel("Tìm kiếm (Mã/Tên/Tác giả):"));
        filterPanel.add(txtTimKiem);
        filterPanel.add(btnTim);
        filterPanel.add(Box.createHorizontalStrut(8));
        filterPanel.add(new JLabel("Thể loại:"));
        filterPanel.add(cboTheLoai);
        filterPanel.add(btnLocTL);
        filterPanel.add(btnHienTatCa);

        JPanel topInputWrapper = new JPanel(new BorderLayout(0, 8));
        topInputWrapper.setOpaque(false);
        topInputWrapper.add(panelInput, BorderLayout.CENTER);
        topInputWrapper.add(filterPanel, BorderLayout.SOUTH);

        centerPanel.add(topInputWrapper, BorderLayout.NORTH);

        // Bảng dữ liệu Sách
        JPanel tableWrapper = new JPanel(new BorderLayout(0, 6));
        tableWrapper.setBackground(Color.WHITE);
        tableWrapper.setBorder(new EmptyBorder(10, 12, 10, 12));

        JLabel lblTableTitle = new JLabel("DANH SÁCH SÁCH TRONG THƯ VIỆN");
        lblTableTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTableTitle.setForeground(NAVY_DARK);

        String[] columnNames = {"Mã Sách", "Tên Sách", "Tác Giả", "Mã Thể Loại", "Số Lượng"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(230, 235, 240));

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(
                    tbl, value, isSelected, hasFocus, row, column
                );
                if (!isSelected) {
                    c.setBackground(row % 2 == 1 ? ROW_ALT : Color.WHITE);
                    c.setForeground(Color.BLACK);
                }
                if (column == 0 || column == 3 || column == 4) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                    setBorder(new EmptyBorder(0, 4, 0, 4));
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                    setBorder(new EmptyBorder(0, 10, 0, 6));
                }
                return c;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(NAVY_DARK);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 32));

        tableWrapper.add(lblTableTitle, BorderLayout.NORTH);
        tableWrapper.add(new JScrollPane(table), BorderLayout.CENTER);
        centerPanel.add(tableWrapper, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Bottom: Các nút chức năng
        JPanel panelButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        panelButtons.setOpaque(false);

        btnAdd = createButton("+ THÊM MỚI", GREEN_COLOR, new Dimension(130, 38));
        btnUpdate = createButton("CẬP NHẬT", BLUE_COLOR, new Dimension(130, 38));
        btnDelete = createButton("XÓA", RED_COLOR, new Dimension(130, 38));
        btnRefresh = createButton("LÀM MỚI", GRAY_COLOR, new Dimension(130, 38));

        panelButtons.add(btnAdd);
        panelButtons.add(btnUpdate);
        panelButtons.add(btnDelete);
        panelButtons.add(btnRefresh);

        mainPanel.add(panelButtons, BorderLayout.SOUTH);
        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 2));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 232)),
                new MatteBorder(0, 4, 0, 0, accentColor)
            ),
            new EmptyBorder(8, 14, 8, 14)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitle.setForeground(accentColor);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(accentColor);

        card.add(lblTitle);
        card.add(valueLabel);
        return card;
    }

    private JTextField createStyledTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(195, 205, 215)),
            new EmptyBorder(5, 8, 5, 8)
        ));
        return tf;
    }

    private void addField(JPanel panel, GridBagConstraints gbc,
                          int row, int column,
                          String label, JTextField field) {
        gbc.gridx = column;
        gbc.gridy = row;
        gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(lbl, gbc);

        gbc.gridx = column + 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private JButton createButton(String text, Color baseColor, Dimension size) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(baseColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(size);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        Color hoverColor = baseColor.darker();
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseColor);
            }
        });

        return button;
    }

    private void initEvents() {
        btnAdd.addActionListener(e -> themSach());
        btnUpdate.addActionListener(e -> suaSach());
        btnDelete.addActionListener(e -> xoaSach());
        btnRefresh.addActionListener(e -> {
            clearForm();
            loadDataToTable();
        });

        btnTim.addActionListener(e -> timKiemSach());
        txtTimKiem.addActionListener(e -> timKiemSach());
        btnLocTL.addActionListener(e -> locTheoTheLoai());
        btnHienTatCa.addActionListener(e -> {
            cboTheLoai.setSelectedIndex(0);
            loadDataToTable();
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtMaSach.setText(tableModel.getValueAt(row, 0).toString());
                    txtTenSach.setText(tableModel.getValueAt(row, 1).toString());
                    txtTacGia.setText(tableModel.getValueAt(row, 2).toString());
                    txtMaTheLoai.setText(tableModel.getValueAt(row, 3).toString());
                    txtSoLuong.setText(tableModel.getValueAt(row, 4).toString());
                    txtMaSach.setEditable(false);
                }
            }
        });
    }

    private boolean validateForm(boolean checkSoLuong) {
        if (txtMaSach.getText().trim().isEmpty()
                || txtTenSach.getText().trim().isEmpty()
                || txtTacGia.getText().trim().isEmpty()
                || txtMaTheLoai.getText().trim().isEmpty()
                || txtSoLuong.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin sách!");
            return false;
        }

        if (checkSoLuong) {
            try {
                int sl = Integer.parseInt(txtSoLuong.getText().trim());
                if (sl < 0) {
                    JOptionPane.showMessageDialog(this, "Số lượng sách không được âm!");
                    return false;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Số lượng phải là số nguyên!");
                return false;
            }
        }
        return true;
    }

    private void themSach() {
        if (!validateForm(true)) return;
        String sql = "INSERT INTO tblSach (MaSach, TenSach, TacGia, MaTheLoai, SoLuong) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtMaSach.getText().trim());
            ps.setString(2, txtTenSach.getText().trim());
            ps.setString(3, txtTacGia.getText().trim());
            ps.setString(4, txtMaTheLoai.getText().trim());
            ps.setInt(5, Integer.parseInt(txtSoLuong.getText().trim()));

            if (ps.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this, "Thêm sách thành công!");
                loadDataToTable();
                clearForm();
            }
        } catch (Exception e) {
            showError(e);
        }
    }

    private void suaSach() {
        if (!validateForm(true)) return;
        String sql = "UPDATE tblSach SET TenSach = ?, TacGia = ?, MaTheLoai = ?, SoLuong = ? WHERE MaSach = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtTenSach.getText().trim());
            ps.setString(2, txtTacGia.getText().trim());
            ps.setString(3, txtMaTheLoai.getText().trim());
            ps.setInt(4, Integer.parseInt(txtSoLuong.getText().trim()));
            ps.setString(5, txtMaSach.getText().trim());

            if (ps.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this, "Cập nhật sách thành công!");
                loadDataToTable();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy mã sách cần cập nhật!");
            }
        } catch (Exception e) {
            showError(e);
        }
    }

    private void xoaSach() {
        String maSach = txtMaSach.getText().trim();
        if (maSach.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sách cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc chắn muốn xóa sách có mã " + maSach + "?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM tblSach WHERE MaSach = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, maSach);
                if (ps.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(this, "Xóa sách thành công!");
                    loadDataToTable();
                    clearForm();
                } else {
                    JOptionPane.showMessageDialog(this, "Không tìm thấy sách!");
                }
            } catch (Exception e) {
                showError(e);
            }
        }
    }

    private void timKiemSach() {
        String keyword = txtTimKiem.getText().trim();
        String sql = "SELECT * FROM tblSach WHERE MaSach LIKE ? OR TenSach LIKE ? OR TacGia LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                fillTableFromResultSet(rs);
            }
        } catch (Exception e) {
            showError(e);
        }
    }

    private void locTheoTheLoai() {
        String selectedTL = cboTheLoai.getSelectedItem() != null
            ? cboTheLoai.getSelectedItem().toString()
            : "Tất cả";

        if ("Tất cả".equals(selectedTL)) {
            loadDataToTable();
            return;
        }

        String sql = "SELECT * FROM tblSach WHERE MaTheLoai = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, selectedTL);
            try (ResultSet rs = ps.executeQuery()) {
                fillTableFromResultSet(rs);
            }
        } catch (Exception e) {
            showError(e);
        }
    }

    private void loadDataToTable() {
        String sql = "SELECT * FROM tblSach";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            tableModel.setRowCount(0);
            int dauSach = 0;
            int tongSoLuong = 0;
            int sapHet = 0;
            Set<String> dsTheLoai = new HashSet<>();

            while (rs.next()) {
                String maSach = rs.getString("MaSach");
                String tenSach = rs.getString("TenSach");
                String tacGia = rs.getString("TacGia");
                String maTL = rs.getString("MaTheLoai");
                int soLuong = rs.getInt("SoLuong");

                tableModel.addRow(new Object[]{maSach, tenSach, tacGia, maTL, soLuong});

                dauSach++;
                tongSoLuong += soLuong;
                if (soLuong <= 2) {
                    sapHet++;
                }
                if (maTL != null && !maTL.trim().isEmpty()) {
                    dsTheLoai.add(maTL.trim());
                }
            }

            lblTongDauSach.setText(String.valueOf(dauSach));
            lblTongBanSao.setText(String.valueOf(tongSoLuong));
            lblHetHang.setText(String.valueOf(sapHet));

            String currentSelection = cboTheLoai.getSelectedItem() != null
                ? cboTheLoai.getSelectedItem().toString()
                : "Tất cả";
            cboTheLoai.removeAllItems();
            cboTheLoai.addItem("Tất cả");
            for (String tl : dsTheLoai) {
                cboTheLoai.addItem(tl);
            }
            cboTheLoai.setSelectedItem(currentSelection);

        } catch (Exception e) {
            showError(e);
        }
    }

    private void fillTableFromResultSet(ResultSet rs) throws SQLException {
        tableModel.setRowCount(0);
        while (rs.next()) {
            tableModel.addRow(new Object[]{
                rs.getString("MaSach"),
                rs.getString("TenSach"),
                rs.getString("TacGia"),
                rs.getString("MaTheLoai"),
                rs.getInt("SoLuong")
            });
        }
    }

    private void clearForm() {
        txtMaSach.setText("");
        txtTenSach.setText("");
        txtTacGia.setText("");
        txtMaTheLoai.setText("");
        txtSoLuong.setText("");
        txtTimKiem.setText("");
        table.clearSelection();
        txtMaSach.setEditable(true);
        txtMaSach.requestFocus();
    }

    private void showError(Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(
            this,
            "Có lỗi xảy ra:\n" + e.getMessage(),
            "Lỗi",
            JOptionPane.ERROR_MESSAGE
        );
    }
}