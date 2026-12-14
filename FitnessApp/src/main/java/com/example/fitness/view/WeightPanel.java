package com.example.fitness.view;

import com.example.fitness.dao.WeightRecordDAO;
import com.example.fitness.entity.WeightRecord;
import com.example.fitness.util.AppSession;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * 体重记录面板：上方表格，下方折线图
 */
public class WeightPanel extends JPanel {
    private final WeightRecordDAO dao = new WeightRecordDAO();
    private final DefaultTableModel model;
    private final JTable table;
    private final WeightChartPanel chartPanel = new WeightChartPanel();
    private java.util.List<WeightRecord> currentList;

    public WeightPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // 顶部工具栏
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("＋ 添加体重记录");
        addBtn.addActionListener(e -> addRecord());
        JButton delBtn = new JButton("－ 删除选中");
        delBtn.addActionListener(e -> deleteSelected());
        JButton refreshBtn = new JButton("刷新图表");
        refreshBtn.addActionListener(e -> loadData());
        toolbar.add(addBtn);
        toolbar.add(delBtn);
        toolbar.add(refreshBtn);

        // 表格
        String[] cols = {"ID", "日期", "体重(kg)", "蛋白目标", "碳水目标", "脂肪目标", "纤维目标"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Microsoft YaHei", Font.BOLD, 14));

        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(0, 220));

        JPanel north = new JPanel(new BorderLayout());
        north.add(toolbar, BorderLayout.NORTH);
        north.add(scroll, BorderLayout.CENTER);

        add(north, BorderLayout.NORTH);
        add(chartPanel, BorderLayout.CENTER);

        loadData();
    }

    private void loadData() {
        model.setRowCount(0);
        currentList = dao.findByUserId(AppSession.getUserId());
        for (WeightRecord r : currentList) {
            model.addRow(new Object[]{
                    r.getWeightId(),
                    r.getRecordDate(),
                    r.getWeight(),
                    r.getTargetProtein(),
                    r.getTargetCarbs(),
                    r.getTargetFat(),
                    r.getTargetFiber()
            });
        }
        // 图表按日期升序显示
        java.util.List<WeightRecord> asc = new java.util.ArrayList<>(currentList);
        asc.sort((a, b) -> a.getRecordDate().compareTo(b.getRecordDate()));
        chartPanel.setData(asc);
    }

    private void addRecord() {
        LocalDate date = DatePickerDialog.show(this, "选择记录日期", LocalDate.now());
        if (date == null) return;

        String wStr = JOptionPane.showInputDialog(this, "体重 (kg)：", null);
        if (wStr == null || wStr.trim().isEmpty()) return;

        try {
            double weight = Double.parseDouble(wStr.trim());

            // 弹出选项：自动计算 / 手动输入
            Object[] options = {"自动计算（按体重）", "手动输入"};
            int choice = JOptionPane.showOptionDialog(
                    this,
                    "请选择营养素目标的计算方式：\n" +
                            "体重：" + weight + " kg\n" +
                            "  • 自动计算：蛋白=" + (weight * 2) + "g, 碳水=" + (weight * 5) + "g\n" +
                            "    纤维=" + String.format("%.3f", weight * 0.020) + "g, 脂肪=" + (weight * 1) + "g",
                    "选择计算方式",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            double protein, carbs, fat, fiber;

            if (choice == 0) {
                // ★ 自动计算
                protein = weight * 2.0;
                carbs   = weight * 5.0;
                fiber   = weight * 0.020;
                fat     = weight * 1.0;
            } else if (choice == 1) {
                // ★ 手动输入
                protein = askDouble("每日蛋白质目标 (g)", 0);
                carbs   = askDouble("每日碳水目标 (g)", 0);
                fat     = askDouble("每日脂肪目标 (g)", 0);
                fiber   = askDouble("每日纤维目标 (g)", 0);
            } else {
                // 点了取消
                return;
            }

            WeightRecord r = new WeightRecord(AppSession.getUserId(), date, weight);
            r.setTargetProtein(protein > 0 ? protein : null);
            r.setTargetCarbs(carbs > 0 ? carbs : null);
            r.setTargetFat(fat > 0 ? fat : null);
            r.setTargetFiber(fiber > 0 ? fiber : null);

            if (dao.insert(r) > 0) {
                JOptionPane.showMessageDialog(this, "添加成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "添加失败", "错误", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "体重请输入正确的数字", "提示", JOptionPane.WARNING_MESSAGE);
        }
    }
    private double askDouble(String msg, double def) {
        String s = JOptionPane.showInputDialog(this, msg);
        if (s == null || s.trim().isEmpty()) return 0;
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选中一行", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "确认删除该记录？", "确认", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            dao.deleteById(id);
            loadData();
        }
    }
}