package com.example.fitness.view;

import com.example.fitness.dao.UserDAO;
import com.example.fitness.entity.User;
import com.example.fitness.util.AppSession;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * 个人信息面板
 */
public class UserPanel extends JPanel {
    private final UserDAO userDAO = new UserDAO();
    private JLabel usernameLabel, heightLabel, createTimeLabel;
    private JLabel bmiLabel;

    public UserPanel() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 24, 20, 24));
        buildUI();
        refresh();
    }

    private void buildUI() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createTitledBorder("我的资料"));

        User u = AppSession.getCurrentUser();
        usernameLabel = infoRow(card, 0, "用户名", u.getUsername());
        heightLabel = infoRow(card, 1, "身高 (cm)", u.getHeight() == null ? "未填写" : String.valueOf(u.getHeight()));
        createTimeLabel = infoRow(card, 2, "注册时间", u.getCreateTime() == null ? "-" : u.getCreateTime().toString());
        bmiLabel = infoRow(card, 3, "当前 BMI", "点击右侧按钮计算");

        add(card, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton calcBtn = new JButton("计算 BMI（输入当前体重）");
        calcBtn.addActionListener(e -> calcBMI());
        JButton editBtn = new JButton("修改身高");
        editBtn.addActionListener(e -> editHeight());
        south.add(calcBtn);
        south.add(editBtn);
        add(south, BorderLayout.SOUTH);
    }

    private JLabel infoRow(JPanel panel, int row, String title, String value) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(10, 15, 10, 30);
        JLabel t = new JLabel(title + "：");
        t.setFont(new Font("Microsoft YaHei", Font.BOLD, 15));
        panel.add(t, c);
        c.gridx = 1;
        JLabel v = new JLabel(value);
        v.setFont(new Font("Microsoft YaHei", Font.PLAIN, 15));
        panel.add(v, c);
        return v;
    }

    private void calcBMI() {
        String input = JOptionPane.showInputDialog(this, "请输入当前体重 (kg)：", "计算 BMI", JOptionPane.PLAIN_MESSAGE);
        if (input == null || input.trim().isEmpty()) {
            return;
        }
        try {
            double weight = Double.parseDouble(input.trim());
            User u = AppSession.getCurrentUser();
            double bmi = u.calculateBMI(weight);
            bmiLabel.setText(String.format("%.1f  (%s)", bmi, level(bmi)));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "请输入正确的数字", "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String level(double bmi) {
        if (bmi < 18.5) return "偏瘦";
        if (bmi < 24) return "正常";
        if (bmi < 28) return "偏胖";
        return "肥胖";
    }

    private void editHeight() {
        String input = JOptionPane.showInputDialog(this, "修改身高 (cm)：", AppSession.getCurrentUser().getHeight());
        if (input == null || input.trim().isEmpty()) {
            return;
        }
        try {
            double height = Double.parseDouble(input.trim());
            User u = AppSession.getCurrentUser();
            u.setHeight(height);
            userDAO.update(u);
            heightLabel.setText(String.valueOf(height));
            JOptionPane.showMessageDialog(this, "身高已更新", "成功", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "请输入正确的数字", "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void refresh() {
        // 占位：后续可在此重新拉取数据
    }
}