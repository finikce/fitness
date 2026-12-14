package com.example.fitness.view;

import com.example.fitness.dao.TrainingRecordDAO;
import com.example.fitness.entity.TrainingRecord;
import com.example.fitness.util.AppSession;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * 训练记录面板
 */
public class TrainingPanel extends JPanel {
    private final TrainingRecordDAO dao = new TrainingRecordDAO();
    private final DefaultTableModel model;
    private final JTable table;

    public TrainingPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("＋ 添加训练动作");
        addBtn.addActionListener(e -> addRecord());
        JButton delBtn = new JButton("－ 删除选中");
        delBtn.addActionListener(e -> deleteSelected());
        JButton refreshBtn = new JButton("刷新");
        refreshBtn.addActionListener(e -> loadData());
        toolbar.add(addBtn);
        toolbar.add(delBtn);
        toolbar.add(refreshBtn);

        String[] cols = {"ID", "日期", "动作名称", "个数(reps)", "组数(sets)", "照片路径"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Microsoft YaHei", Font.BOLD, 14));

        // 隐藏 ID 列（第 0 列）
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        add(toolbar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadData();
    }

    private void loadData() {
        model.setRowCount(0);
        List<TrainingRecord> list = dao.findByUserId(AppSession.getUserId());
        for (TrainingRecord r : list) {
            model.addRow(new Object[]{
                    r.getTrainingId(), r.getTrainDate(), r.getActionName(),
                    r.getReps(), r.getSets(), r.getPhotoPath()
            });
        }
    }

    private void addRecord() {
        String name = JOptionPane.showInputDialog(this, "动作名称：");
        if (name == null || name.trim().isEmpty()) return;
        String repsStr = JOptionPane.showInputDialog(this, "每组个数 (reps)：");
        String setsStr = JOptionPane.showInputDialog(this, "组数 (sets)：");
        LocalDate date = DatePickerDialog.show(this, "选择训练日期", LocalDate.now());
        if (date == null) return;
        try {
            Integer reps = parseOrNull(repsStr);
            Integer sets = parseOrNull(setsStr);
            TrainingRecord r = new TrainingRecord(AppSession.getUserId(), date, name.trim(), reps, sets);
            if (dao.insert(r) > 0) {
                JOptionPane.showMessageDialog(this, "添加成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "添加失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "格式错误：" + ex.getMessage(), "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    private Integer parseOrNull(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return null;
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