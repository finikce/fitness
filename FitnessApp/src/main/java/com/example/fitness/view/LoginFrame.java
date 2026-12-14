package com.example.fitness.view;

import com.example.fitness.dao.UserDAO;
import com.example.fitness.entity.User;
import com.example.fitness.util.AppSession;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * 登录 / 注册窗口（绝对坐标布局）
 */
public class LoginFrame extends JFrame {
    private final UserDAO userDAO = new UserDAO();

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JFormattedTextField heightField;

    private JPanel formPanel;      // 动态切换登录/注册表单
    private JButton switchLink;
    private boolean isRegisterMode = false;

    private static final int FIELD_WIDTH = 200;   // 输入框宽度
    private static final int FIELD_HEIGHT = 32;

    public LoginFrame() {
        setTitle("健身管理系统 - 登录");
        setSize(420, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel();
        root.setLayout(null);

        // ===== 顶部：标题 =====
        JLabel titleLabel = new JLabel("健身管理系统");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 24));
        titleLabel.setBounds(110, 40, 200, 30);
        root.add(titleLabel);

        // ===== 中间：表单容器（只占中间区域，不占满整个窗口）=====
        formPanel = new JPanel();
        formPanel.setLayout(null);
        formPanel.setBounds(0, 90, 420, 380);   // ← 高度改成 380，不覆盖底部
        formPanel.setOpaque(false);
        root.add(formPanel);

        // ===== 底部：切换链接（加到 root，不是 formPanel）=====
        switchLink = createLinkButton("没有账号？去注册");
        //switchLink.setBounds(130, 490, 160, 25);   // ← y=490，在 formPanel 下方
        switchLink.addActionListener(e -> {
            if (isRegisterMode) {
                setTitle("健身管理系统 - 登录");
                buildLoginForm();
            } else {
                buildRegisterForm();
            }
        });
        root.add(switchLink);   // ← 加到 root

        // ===== 最后构建表单 =====
        buildLoginForm();

        setContentPane(root);
    }

    /** 构建登录表单 */
    private void buildLoginForm() {
        formPanel.removeAll();
        isRegisterMode = false;

        // 用户名（相对于 formPanel 的坐标）
        JLabel userLabel = new JLabel("用户名");
        userLabel.setBounds(110, 20, 60, 20);   // ← y 从 110 改成 20
        formPanel.add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(110, 45, FIELD_WIDTH, FIELD_HEIGHT);   // ← y 从 135 改成 45
        formPanel.add(usernameField);

        // 密码
        JLabel passLabel = new JLabel("密码");
        passLabel.setBounds(110, 95, 60, 20);   // ← y 从 185 改成 95
        formPanel.add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(110, 120, FIELD_WIDTH, FIELD_HEIGHT);   // ← y 从 210 改成 120
        formPanel.add(passwordField);

        // 登录按钮
        JButton loginBtn = createMainButton("登  录");
        loginBtn.setBounds(110, 180, FIELD_WIDTH, 50);   // ← y 从 270 改成 180
        loginBtn.addActionListener(e -> doLogin());
        formPanel.add(loginBtn);

        switchLink.setText("没有账号？去注册");
        switchLink.setBounds(130, 400, 160, 25);   // 登录页的位置
        formPanel.revalidate();
        formPanel.repaint();
    }

    private void buildRegisterForm() {
        formPanel.removeAll();
        isRegisterMode = true;

        // 用户名
        JLabel userLabel = new JLabel("用户名");
        userLabel.setBounds(110, 10, 60, 20);   // ← y 从 90 改成 10
        formPanel.add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(110, 35, FIELD_WIDTH, FIELD_HEIGHT);   // ← y 从 115 改成 35
        formPanel.add(usernameField);

        // 密码
        JLabel passLabel = new JLabel("密码");
        passLabel.setBounds(110, 85, 60, 20);   // ← y 从 165 改成 85
        formPanel.add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(110, 110, FIELD_WIDTH, FIELD_HEIGHT);   // ← y 从 190 改成 110
        formPanel.add(passwordField);

        // 确认密码
        JLabel confirmLabel = new JLabel("确认密码");
        confirmLabel.setBounds(110, 160, 80, 20);   // ← y 从 240 改成 160
        formPanel.add(confirmLabel);

        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setBounds(110, 185, FIELD_WIDTH, FIELD_HEIGHT);   // ← y 从 265 改成 185
        formPanel.add(confirmPasswordField);

        // 身高
        JLabel heightLabel = new JLabel("身高 (cm)");
        heightLabel.setBounds(110, 235, 80, 20);   // ← y 从 315 改成 235
        formPanel.add(heightLabel);

        heightField = new JFormattedTextField(new java.text.DecimalFormat("0.0"));
        heightField.setBounds(110, 260, FIELD_WIDTH, FIELD_HEIGHT);   // ← y 从 340 改成 260
        formPanel.add(heightField);

        // 注册按钮
        JButton registerBtn = createMainButton("注  册");
        registerBtn.setBounds(110, 320, FIELD_WIDTH, 40);   // ← y 从 400 改成 320
        registerBtn.addActionListener(e -> doRegister());
        formPanel.add(registerBtn);

        switchLink.setText("已有账号？去登录");
        switchLink.setBounds(130, 470, 160, 25);
        formPanel.revalidate();
        formPanel.repaint();
    }

    /** 构建注册表单 */


    private JButton createMainButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Microsoft YaHei", Font.BOLD, 15));
        return btn;
    }

    private JButton createLinkButton(String text) {
        JButton btn = new JButton(text);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setForeground(new Color(40, 120, 215));
        btn.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入用户名和密码", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        User user = userDAO.login(username, password);
        if (user != null) {
            AppSession.setCurrentUser(user);
            new MainFrame().setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "用户名或密码错误", "登录失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmPasswordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名和密码不能为空", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "两次输入的密码不一致", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (userDAO.isUsernameExists(username)) {
            JOptionPane.showMessageDialog(this, "用户名已存在，请换一个", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Double height = null;
        Object hVal = heightField.getValue();
        if (hVal instanceof Number) {
            height = ((Number) hVal).doubleValue();
        }
        User user = new User(username, password, height);
        int id = userDAO.insert(user);
        if (id > 0) {
            JOptionPane.showMessageDialog(this, "注册成功，请登录", "成功", JOptionPane.INFORMATION_MESSAGE);
            setTitle("健身管理系统 - 登录");
            buildLoginForm();
        } else {
            JOptionPane.showMessageDialog(this, "注册失败", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
}