package view;

import dao.DocGiaDAO;
import model.DocGia;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;

public class DocGiaForm extends JPanel {

    private JTextField txtMaDG;
    private JTextField txtHoTen;
    private JTextField txtNgaySinh;
    private JTextField txtLop;
    private JTextField txtDienThoai;
    private JTextField txtTimKiem;

    private JRadioButton rdNam;
    private JRadioButton rdNu;

    private JComboBox<String> cboLop;

    private JButton btnThem;
    private JButton btnSua;
    private JButton btnXoa;
    private JButton btnLamMoi;
    private JButton btnTim;
    private JButton btnLocLop;
    private JButton btnHienTatCa;

    private JLabel lblTongDG;
    private JLabel lblTongNam;
    private JLabel lblTongNu;

    private JTable table;
    private DefaultTableModel tableModel;

    private DocGiaDAO dao = DocGiaDAO.getInstance();

    // Bảng màu theo phong cách giao diện mẫu
    private final Color NAVY_DARK = new Color(15, 45, 95);
    private final Color BG_LIGHT = new Color(240, 244, 248);
    private final Color GREEN_COLOR = new Color(40, 167, 69);
    private final Color BLUE_COLOR = new Color(33, 150, 243);
    private final Color RED_COLOR = new Color(220, 53, 69);
    private final Color GRAY_COLOR = new Color(108, 117, 125);
    private final Color PINK_ACCENT = new Color(200, 60, 100);
    private final Color ROW_ALT = new Color(215, 240, 248);

    public DocGiaForm() {
        setLayout(new BorderLayout());
        setBackground(BG_LIGHT);

        initComponents();
        initEvents();

        try {
            dao.createTableIfNotExists();
            loadDataToTable();
        } catch (SQLException e) {
            showError(e);
        }
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 12));
        mainPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        mainPanel.setBackground(BG_LIGHT);

        // Top: Tiêu đề + 3 thẻ thống kê
        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 2));
        titlePanel.setOpaque(false);

        JLabel lblTitle = new JLabel("QUẢN LÝ ĐỘC GIẢ THƯ VIỆN");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(NAVY_DARK);

        JLabel lblSub = new JLabel("Quản lý thông tin độc giả và danh sách thẻ thư viện");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(new Color(90, 100, 115));

        titlePanel.add(lblTitle);
        titlePanel.add(lblSub);

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        statsPanel.setOpaque(false);

        lblTongDG = new JLabel("0");
        lblTongNam = new JLabel("0");
        lblTongNu = new JLabel("0");

        statsPanel.add(createStatCard("TỔNG ĐỘC GIẢ", lblTongDG, BLUE_COLOR));
        statsPanel.add(createStatCard("ĐỘC GIẢ NAM", lblTongNam, GREEN_COLOR));
        statsPanel.add(createStatCard("ĐỘC GIẢ NỮ", lblTongNu, PINK_ACCENT));

        topSection.add(titlePanel, BorderLayout.NORTH);
        topSection.add(statsPanel, BorderLayout.CENTER);

        mainPanel.add(topSection, BorderLayout.NORTH);

        // Center: Thông tin độc giả + Tìm kiếm/Lọc + Bảng
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setOpaque(false);

        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(210, 218, 226)),
                "THÔNG TIN ĐỘC GIẢ (tblDocGia)",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), NAVY_DARK
            ),
            new EmptyBorder(8, 12, 8, 12)
        ));
        infoPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtMaDG = new JTextField(15);
        txtHoTen = new JTextField(15);
        txtNgaySinh = new JTextField(15);
        txtLop = new JTextField(15);
        txtDienThoai = new JTextField(15);

        rdNam = new JRadioButton("Nam", true);
        rdNu = new JRadioButton("Nữ");
        rdNam.setBackground(Color.WHITE);
        rdNu.setBackground(Color.WHITE);
        rdNam.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        rdNu.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        ButtonGroup groupGioiTinh = new ButtonGroup();
        groupGioiTinh.add(rdNam);
        groupGioiTinh.add(rdNu);

        addField(infoPanel, gbc, 0, 0, "Mã Độc Giả:", txtMaDG);
        addField(infoPanel, gbc, 0, 2, "Họ Tên:", txtHoTen);

        addField(infoPanel, gbc, 1, 0, "Ngày Sinh:", txtNgaySinh);

        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.weightx = 0;
        JLabel lblGT = new JLabel("Giới tính:");
        lblGT.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        infoPanel.add(lblGT, gbc);

        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        genderPanel.setBackground(Color.WHITE);
        genderPanel.add(rdNam);
        genderPanel.add(rdNu);

        gbc.gridx = 3;
        gbc.gridy = 1;
        gbc.weightx = 1;
        infoPanel.add(genderPanel, gbc);

        addField(infoPanel, gbc, 2, 0, "Lớp / Khoa:", txtLop);
        addField(infoPanel, gbc, 2, 2, "Điện Thoại:", txtDienThoai);

        // Thanh tìm kiếm & lọc theo lớp
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createLineBorder(new Color(210, 218, 226)));

        txtTimKiem = new JTextField(18);
        btnTim = createButton("Tìm kiếm", BLUE_COLOR, new Dimension(105, 32));

        cboLop = new JComboBox<>(new String[]{"Tất cả"});
        cboLop.setPreferredSize(new Dimension(120, 28));
        btnLocLop = createButton("Lọc theo lớp", GREEN_COLOR, new Dimension(115, 32));
        btnHienTatCa = createButton("Hiện tất cả", GRAY_COLOR, new Dimension(110, 32));

        searchPanel.add(new JLabel("Tìm kiếm (Mã/Tên):"));
        searchPanel.add(txtTimKiem);
        searchPanel.add(btnTim);
        searchPanel.add(Box.createHorizontalStrut(8));
        searchPanel.add(new JLabel("Chọn Lớp:"));
        searchPanel.add(cboLop);
        searchPanel.add(btnLocLop);
        searchPanel.add(btnHienTatCa);

        JPanel topPanel = new JPanel(new BorderLayout(0, 8));
        topPanel.setOpaque(false);
        topPanel.add(infoPanel, BorderLayout.CENTER);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        centerPanel.add(topPanel, BorderLayout.NORTH);

        // Bảng dữ liệu
        JPanel tableWrapper = new JPanel(new BorderLayout(0, 6));
        tableWrapper.setBackground(Color.WHITE);
        tableWrapper.setBorder(new EmptyBorder(10, 12, 10, 12));

        JLabel lblTableTitle = new JLabel("DANH SÁCH ĐỘC GIẢ");
        lblTableTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTableTitle.setForeground(NAVY_DARK);

        String[] columns = {
            "Mã ĐG",
            "Họ Tên",
            "Ngày Sinh",
            "Giới Tính",
            "Lớp / Khoa",
            "Điện Thoại"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(225, 230, 235));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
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
                return c;
            }
        });

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(NAVY_DARK);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 32));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(900, 220));

        tableWrapper.add(lblTableTitle, BorderLayout.NORTH);
        tableWrapper.add(scrollPane, BorderLayout.CENTER);

        centerPanel.add(tableWrapper, BorderLayout.CENTER);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Bottom: Các nút chức năng
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        buttonPanel.setOpaque(false);

        btnThem = createButton("+ THÊM MỚI", GREEN_COLOR, new Dimension(130, 38));
        btnSua = createButton("CẬP NHẬT", BLUE_COLOR, new Dimension(130, 38));
        btnXoa = createButton("XÓA", RED_COLOR, new Dimension(130, 38));
        btnLamMoi = createButton("LÀM MỚI", GRAY_COLOR, new Dimension(130, 38));

        buttonPanel.add(btnThem);
        buttonPanel.add(btnSua);
        buttonPanel.add(btnXoa);
        buttonPanel.add(btnLamMoi);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 2));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(0, 4, 0, 0, accentColor),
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
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(field, gbc);
    }

    private JButton createButton(String text, Color color, Dimension size) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(size);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void initEvents() {
        btnThem.addActionListener(e -> themDocGia());
        btnSua.addActionListener(e -> suaDocGia());
        btnXoa.addActionListener(e -> xoaDocGia());

        btnLamMoi.addActionListener(e -> {
            clearForm();
            try {
                loadDataToTable();
            } catch (SQLException ex) {
                showError(ex);
            }
        });

        btnTim.addActionListener(e -> timKiem());
        txtTimKiem.addActionListener(e -> timKiem());
        btnLocLop.addActionListener(e -> locTheoLop());
        btnHienTatCa.addActionListener(e -> {
            cboLop.setSelectedIndex(0);
            try {
                loadDataToTable();
            } catch (SQLException ex) {
                showError(ex);
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtMaDG.setText(tableModel.getValueAt(row, 0).toString());
                    txtHoTen.setText(tableModel.getValueAt(row, 1).toString());
                    txtNgaySinh.setText(tableModel.getValueAt(row, 2).toString());

                    String gioiTinh = tableModel.getValueAt(row, 3).toString();
                    if (gioiTinh.equals("Nam")) {
                        rdNam.setSelected(true);
                    } else {
                        rdNu.setSelected(true);
                    }

                    txtLop.setText(tableModel.getValueAt(row, 4).toString());
                    txtDienThoai.setText(tableModel.getValueAt(row, 5).toString());
                    txtMaDG.setEditable(false);
                }
            }
        });
    }

    private boolean validateForm() {
        if (txtMaDG.getText().trim().isEmpty()
                || txtHoTen.getText().trim().isEmpty()
                || txtNgaySinh.getText().trim().isEmpty()
                || txtLop.getText().trim().isEmpty()
                || txtDienThoai.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!");
            return false;
        }
        return true;
    }

    private DocGia getDocGiaFromForm() {
        return new DocGia(
            txtMaDG.getText().trim(),
            txtHoTen.getText().trim(),
            txtNgaySinh.getText().trim(),
            rdNam.isSelected(),
            txtLop.getText().trim(),
            txtDienThoai.getText().trim()
        );
    }

    private void themDocGia() {
        if (!validateForm()) return;
        try {
            int result = dao.insert(getDocGiaFromForm());
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Thêm độc giả thành công!");
                loadDataToTable();
                clearForm();
            }
        } catch (SQLException e) {
            showError(e);
        }
    }

    private void suaDocGia() {
        if (!validateForm()) return;
        try {
            int result = dao.update(getDocGiaFromForm());
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Cập nhật độc giả thành công!");
                loadDataToTable();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy độc giả cần sửa!");
            }
        } catch (SQLException e) {
            showError(e);
        }
    }

    private void xoaDocGia() {
        String maDG = txtMaDG.getText().trim();
        if (maDG.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn độc giả cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc chắn muốn xóa độc giả " + maDG + "?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int result = dao.delete(maDG);
                if (result > 0) {
                    JOptionPane.showMessageDialog(this, "Xóa độc giả thành công!");
                    loadDataToTable();
                    clearForm();
                } else {
                    JOptionPane.showMessageDialog(this, "Không tìm thấy độc giả!");
                }
            } catch (SQLException e) {
                showError(e);
            }
        }
    }

    private void timKiem() {
        String keyword = txtTimKiem.getText().trim();
        try {
            ArrayList<DocGia> list = dao.selectByCondition(keyword);
            hienThiDanhSach(list);
        } catch (SQLException e) {
            showError(e);
        }
    }

    private void locTheoLop() {
        String selectedLop = cboLop.getSelectedItem().toString();
        try {
            ArrayList<DocGia> allList = dao.selectAll();
            if ("Tất cả".equals(selectedLop)) {
                hienThiDanhSach(allList);
                return;
            }
            ArrayList<DocGia> filtered = new ArrayList<>();
            for (DocGia dg : allList) {
                if (selectedLop.equalsIgnoreCase(dg.getLop())) {
                    filtered.add(dg);
                }
            }
            hienThiDanhSach(filtered);
        } catch (SQLException e) {
            showError(e);
        }
    }

    private void loadDataToTable() throws SQLException {
        ArrayList<DocGia> list = dao.selectAll();
        updateLopComboBox(list);
        updateStats(list);
        hienThiDanhSach(list);
    }

    private void updateLopComboBox(ArrayList<DocGia> list) {
        String currentSelected = cboLop.getSelectedItem() != null
            ? cboLop.getSelectedItem().toString()
            : "Tất cả";

        cboLop.removeAllItems();
        cboLop.addItem("Tất cả");

        for (DocGia dg : list) {
            String lop = dg.getLop();
            if (lop != null && !lop.trim().isEmpty()) {
                boolean exists = false;
                for (int i = 0; i < cboLop.getItemCount(); i++) {
                    if (cboLop.getItemAt(i).equalsIgnoreCase(lop.trim())) {
                        exists = true;
                        break;
                    }
                }
                if (!exists) {
                    cboLop.addItem(lop.trim());
                }
            }
        }
        cboLop.setSelectedItem(currentSelected);
    }

    private void updateStats(ArrayList<DocGia> list) {
        int total = list.size();
        int nam = 0;
        int nu = 0;
        for (DocGia dg : list) {
            if (dg.isGioiTinh()) {
                nam++;
            } else {
                nu++;
            }
        }
        lblTongDG.setText(String.valueOf(total));
        lblTongNam.setText(String.valueOf(nam));
        lblTongNu.setText(String.valueOf(nu));
    }

    private void hienThiDanhSach(ArrayList<DocGia> list) {
        tableModel.setRowCount(0);
        for (DocGia dg : list) {
            Object[] row = {
                dg.getMaDG(),
                dg.getHoTen(),
                dg.getNgaySinh(),
                dg.isGioiTinh() ? "Nam" : "Nữ",
                dg.getLop(),
                dg.getDienThoai()
            };
            tableModel.addRow(row);
        }
    }

    private void clearForm() {
        txtMaDG.setText("");
        txtHoTen.setText("");
        txtNgaySinh.setText("");
        txtLop.setText("");
        txtDienThoai.setText("");
        txtTimKiem.setText("");

        rdNam.setSelected(true);
        table.clearSelection();
        txtMaDG.setEditable(true);
        txtMaDG.requestFocus();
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Test Quản Lý Độc Giả");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1080, 720);
            frame.setLocationRelativeTo(null);
            frame.setContentPane(new DocGiaForm());
            frame.setVisible(true);
        });
    }
}