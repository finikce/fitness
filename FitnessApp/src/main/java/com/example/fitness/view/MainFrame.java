package com.example.fitness.view;

import com.example.fitness.util.AppSession;

import javax.swing.*;
import java.awt.*;

/**
 * 主窗口：四个功能标签页
 */
public class MainFrame extends JFrame {

    public MainFrame() {
        super("健身管理系统");
        setSize(960, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Microsoft YaHei", Font.BOLD, 15));

        tabbedPane.addTab("个人信息", new UserPanel());
        tabbedPane.addTab("体重记录", new WeightPanel());
        tabbedPane.addTab("饮食记录", new DietPanel());
        tabbedPane.addTab("训练记录", new TrainingPanel());

        add(tabbedPane, BorderLayout.CENTER);
        add(createBottomBar(tabbedPane), BorderLayout.SOUTH);
    }

    private JComponent createBottomBar(JTabbedPane tabbedPane) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JLabel whoLabel = new JLabel("当前用户：" + AppSession.getCurrentUser().getUsername());
        whoLabel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        JButton logoutBtn = new JButton("退出登录");
        logoutBtn.addActionListener(e -> {
            AppSession.clear();
            dispose();
            new LoginFrame().setVisible(true);
        });
        bar.add(whoLabel);
        bar.add(logoutBtn);
        return bar;
    }
}