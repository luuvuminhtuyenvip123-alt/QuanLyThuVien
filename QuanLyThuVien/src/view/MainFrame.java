package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {

    private final Color TEAL_DARK = new Color(18, 68, 78);
    private final Color TEAL_ITEM = new Color(24, 88, 102);
    private final Color TEAL_ACTIVE = new Color(34, 132, 148);
    private final Color TEAL_HOVER = new Color(29, 110, 125);
    private final Color BG_SOFT = new Color(242, 245, 247);

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private Map<String, RoundedButton> menuButtons = new LinkedHashMap<>();

    public MainFrame() {
        setTitle("Hệ Thống Quản Lý Thư Viện");
        setSize(1240, 760);
        setMinimumSize(new Dimension(1050, 680));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG_SOFT);

        contentPanel.add(createOverviewPanel(), "TONG_QUAN");
        contentPanel.add(new DocGiaForm(), "DOC_GIA");
        contentPanel.add(new SachForm(), "SACH");

        add(createSidebar(), BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        switchScreen("TONG_QUAN");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(TEAL_DARK);
        sidebar.setPreferredSize(new Dimension(215, 0));
        sidebar.setBorder(new EmptyBorder(20, 14, 14, 14));

        JLabel lblTitle = new JLabel("<html>QUẢN LÝ<br>THƯ VIỆN</html>");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblRole = new JLabel("QUYỀN: ADMIN");
        lblRole.setForeground(new Color(175, 220, 226));
        lblRole.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRole.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(lblTitle);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(lblRole);
        sidebar.add(Box.createVerticalStrut(24));

        addMenuItem(sidebar, "TONG_QUAN", "Tổng quan");
        addMenuItem(sidebar, "DOC_GIA", "Quản lý độc giả");
        addMenuItem(sidebar, "SACH", "Quản lý sách");

        sidebar.add(Box.createVerticalGlue());

        JLabel lblFooter = new JLabel("Hệ thống Quản lý Thư viện");
        lblFooter.setForeground(new Color(145, 195, 202));
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblFooter.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lblFooter);

        return sidebar;
    }

    private void addMenuItem(JPanel sidebar, String key, String text) {
        RoundedButton btn = new RoundedButton(text, TEAL_ITEM, TEAL_HOVER, new Color(65, 135, 148), 12);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setPreferredSize(new Dimension(185, 38));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(6, 12, 6, 12));

        btn.addActionListener(e -> switchScreen(key));

        menuButtons.put(key, btn);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(8));
    }

    private void switchScreen(String key) {
        cardLayout.show(contentPanel, key);
        for (Map.Entry<String, RoundedButton> entry : menuButtons.entrySet()) {
            boolean isActive = entry.getKey().equals(key);
            entry.getValue().setActive(isActive, TEAL_ACTIVE, TEAL_ITEM);
        }
    }

    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(BG_SOFT);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setOpaque(false);

        JLabel lblTitle = new JLabel("TỔNG QUAN HỆ THỐNG");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(TEAL_DARK);

        JLabel lblDesc = new JLabel("Chào mừng bạn đến với Hệ thống Quản lý Thư viện (QuanLyThuVien).");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDesc.setForeground(new Color(90, 100, 115));

        header.add(lblTitle);
        header.add(lblDesc);

        JPanel cards = new JPanel(new GridLayout(1, 2, 18, 0));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(0, 130));

        cards.add(createShortcutCard(
            "QUẢN LÝ ĐỘC GIẢ",
            "Thêm, sửa, xóa, tìm kiếm và lọc danh sách độc giả (tblDocGia).",
            "DOC_GIA",
            new Color(24, 128, 158)
        ));

        cards.add(createShortcutCard(
            "QUẢN LÝ SÁCH",
            "Quản lý đầu sách, tác giả, thể loại và số lượng tồn kho (tblSach).",
            "SACH",
            new Color(32, 150, 115)
        ));

        JPanel topWrap = new JPanel(new BorderLayout(0, 14));
        topWrap.setOpaque(false);
        topWrap.add(header, BorderLayout.NORTH);
        topWrap.add(cards, BorderLayout.CENTER);

        panel.add(topWrap, BorderLayout.NORTH);
        return panel;
    }

    private JPanel createShortcutCard(String title, String subtitle, String targetKey, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
            new EmptyBorder(16, 18, 16, 18)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(accent);

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(Color.DARK_GRAY);

        RoundedButton btnOpen = new RoundedButton("Mở chức năng", accent, accent.darker(), null, 10);
        btnOpen.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnOpen.setPreferredSize(new Dimension(130, 32));
        btnOpen.addActionListener(e -> switchScreen(targetKey));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bottom.setOpaque(false);
        bottom.add(btnOpen);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblSub, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                switchScreen(targetKey);
            }
        });

        return card;
    }

    private static class RoundedButton extends JButton {
        private final int radius;
        private Color baseColor;
        private Color hoverColor;
        private final Color borderColor;
        private boolean active = false;

        public RoundedButton(String text, Color baseColor, Color hoverColor, Color borderColor, int radius) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            this.borderColor = borderColor;
            this.radius = radius;

            setForeground(Color.WHITE);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        public void setActive(boolean active, Color activeColor, Color normalColor) {
            this.active = active;
            this.baseColor = active ? activeColor : normalColor;
            this.hoverColor = active ? activeColor : normalColor.darker();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            Color fill = (getModel().isRollover() && !active) ? hoverColor : baseColor;

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w, h, radius, radius);

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}