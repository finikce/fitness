package com.example.fitness.view;

import com.example.fitness.util.DatabaseInitializer;
import com.example.fitness.view.LoginFrame;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;

/**
 * 程序主入口
 */
public class Main {
    public static void main(String[] args) {
        // 1. 设置 FlatLaf 浅色主题（必须在创建任何窗口之前）
        try {
            UIManager.put("defaultFont", new java.awt.Font("Microsoft YaHei", java.awt.Font.PLAIN, 14));
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("ProgressBar.arc", 8);
            UIManager.put("TabbedPane.selectedBackground", java.awt.Color.WHITE);
            FlatLightLaf.setup();
        } catch (Exception e) {
            System.out.println("FlatLaf 主题加载失败，使用默认主题");
            e.printStackTrace();
        }

        // 2. 初始化数据库（建库建表，必须在打开窗口之前）
        try {
            DatabaseInitializer.init();
        } catch (Exception e) {
            System.err.println("❌ 数据库初始化失败，程序即将退出");
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "数据库初始化失败！\n请检查 MySQL 服务是否启动，以及密码是否正确。\n\n错误信息：" + e.getMessage(),
                    "启动失败", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // 3. 在事件调度线程打开登录窗口
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}