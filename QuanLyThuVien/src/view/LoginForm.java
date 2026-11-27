package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginForm extends JFrame {

    private JTextField txtUser;
    private JPasswordField txtPass;
    private RoundedButton btnLogin;

    private final Color TEAL_DARK = new Color(18, 68, 78);
    private final Color TEAL_ACCENT = new Color(24, 128, 158);
    private final Color BG_SOFT = new Color(242, 245, 247);

    public LoginForm() {
        setTitle("Đăng Nhập - Quản Lý Thư Viện");
        setSize(420, 310);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_SOFT);

        // Header banner phía trên
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        headerPanel.setBackground(TEAL_DARK);
        headerPanel.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel lblBrand = new JLabel("HỆ THỐNG QUẢN LÝ THƯ VIỆN");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBrand.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Đăng nhập để truy cập chức năng quản lý");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(175, 220, 226));

        headerPanel.add(lblBrand);
        headerPanel.add(lblSub);
        add(headerPanel, BorderLayout.NORTH);

        // Khung form đăng nhập ở giữa
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(16, 20, 16, 20),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 222, 228)),
                new EmptyBorder(14, 16, 14, 16)
            )
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("ĐĂNG NHẬP HỆ THỐNG", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTitle.setForeground(TEAL_DARK);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formCard.add(lblTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel lblUser = new JLabel("Tài khoản:");
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formCard.add(lblUser, gbc);

        txtUser = createStyledTextField("admin");
        gbc.gridx = 1;
        gbc.weightx = 1;
        formCard.add(txtUser, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel lblPass = new JLabel("Mật khẩu:");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formCard.add(lblPass, gbc);

        txtPass = createStyledPasswordField("123");
        gbc.gridx = 1;
        gbc.weightx = 1;
        formCard.add(txtPass, gbc);

        btnLogin = new RoundedButton("ĐĂNG NHẬP", TEAL_ACCENT, 12);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogin.setPreferredSize(new Dimension(140, 36));

        JPanel btnWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
        btnWrapper.setOpaque(false);
        btnWrapper.add(btnLogin);

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        formCard.add(btnWrapper, gbc);

        add(formCard, BorderLayout.CENTER);

        // Cho phép bấm Enter ở ô mật khẩu để đăng nhập nhanh
        getRootPane().setDefaultButton(btnLogin);

        // Sự kiện khi bấm nút Đăng Nhập
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String user = txtUser.getText().trim();
                String pass = new String(txtPass.getPassword());

                // Kiểm tra tài khoản mẫu (admin / 123)
                if (user.equals("admin") && pass.equals("123")) {
                    dispose();
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            new MainFrame().setVisible(true);
                        }
                    });
                } else {
                    JOptionPane.showMessageDialog(
                        LoginForm.this,
                        "Sai tài khoản hoặc mật khẩu!",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE
                    );
                }
            }
        });
    }

    private JTextField createStyledTextField(String initialText) {
        JTextField tf = new JTextField(initialText);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(195, 205, 215)),
            new EmptyBorder(5, 8, 5, 8)
        ));
        return tf;
    }

    private JPasswordField createStyledPasswordField(String initialText) {
        JPasswordField pf = new JPasswordField(initialText);
        pf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(195, 205, 215)),
            new EmptyBorder(5, 8, 5, 8)
        ));
        return pf;
    }

    private static class RoundedButton extends JButton {
        private final int radius;
        private final Color baseColor;
        private final Color hoverColor;

        public RoundedButton(String text, Color baseColor, int radius) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = baseColor.darker();
            this.radius = radius;

            setForeground(Color.WHITE);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isRollover() ? hoverColor : baseColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginForm().setVisible(true);
            }
        });
    }
}