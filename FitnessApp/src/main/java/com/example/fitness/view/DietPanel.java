package com.example.fitness.view;

import com.example.fitness.dao.DietRecordDAO;
import com.example.fitness.entity.DietRecord;
import com.example.fitness.util.AppSession;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * 饮食记录面板
 */
public class DietPanel extends JPanel {
    private final DietRecordDAO dao = new DietRecordDAO();
    private final DefaultTableModel model;
    private final JTable table;
    private final JLabel totalLabel = new JLabel();
    private LocalDate currentDate = LocalDate.now();

    public DietPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // 工具栏
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("＋ 添加饮食记录");
        addBtn.addActionListener(e -> addRecord());
        JButton delBtn = new JButton("－ 删除选中");
        delBtn.addActionListener(e -> deleteSelected());
        JButton todayBtn = new JButton("看今天");
        todayBtn.addActionListener(e -> {
            currentDate = LocalDate.now();
            loadData();
        });
        JButton pickBtn = new JButton("选择日期");
        pickBtn.addActionListener(e -> pickDate());
        toolbar.add(addBtn);
        toolbar.add(delBtn);
        toolbar.add(pickBtn);
        toolbar.add(todayBtn);

        String[] cols = {"ID", "日期", "餐次", "食物", "卡路里(kcal)", "备注"};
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

        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 15));
        south.add(totalLabel);

        add(toolbar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        loadData();
    }

    private void pickDate() {
        LocalDate picked = DatePickerDialog.show(this, "选择查询日期", currentDate);
        if (picked != null) {
            currentDate = picked;
            loadData();
        }
    }

    private void loadData() {
        model.setRowCount(0);
        List<DietRecord> list = dao.findByDate(AppSession.getUserId(), currentDate);
        for (DietRecord r : list) {
            model.addRow(new Object[]{
                    r.getDietId(), r.getMealDate(), r.getMealType(),
                    r.getFoodName(), r.getCalories(), r.getRemark()
            });
        }
        int total = dao.getTotalCaloriesByDate(AppSession.getUserId(), currentDate);
        totalLabel.setText(currentDate + "  摄入合计：" + total + " kcal");
    }

    private void addRecord() {
        String mealType = (String) JOptionPane.showInputDialog(this, "餐次：", "添加饮食",
                JOptionPane.PLAIN_MESSAGE, null, new String[]{"早餐", "午餐", "晚餐", "加餐"}, "早餐");
        if (mealType == null) return;
        String food = JOptionPane.showInputDialog(this, "食物名称：");
        if (food == null || food.trim().isEmpty()) return;
        String calStr = JOptionPane.showInputDialog(this, "卡路里 (kcal)：");
        if (calStr == null || calStr.trim().isEmpty()) return;
        String remark = JOptionPane.showInputDialog(this, "备注（可留空）：");
        try {
            int calories = Integer.parseInt(calStr.trim());
            DietRecord r = new DietRecord(AppSession.getUserId(), currentDate, mealType, food.trim(), calories);
            r.setRemark(remark == null ? "" : remark.trim());
            if (dao.insert(r) > 0) {
                JOptionPane.showMessageDialog(this, "添加成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "添加失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "卡路里请输入整数", "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选中一行", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "确认删除？", "确认", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            dao.deleteById(id);
            loadData();
        }
    }
}