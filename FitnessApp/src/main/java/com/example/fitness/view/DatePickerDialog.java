package com.example.fitness.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

/**
 * 月历日期选择器（零依赖，纯 Swing 自绘）
 * 用法：LocalDate d = DatePickerDialog.show(parent, "选择日期", LocalDate.now());
 */
public class DatePickerDialog extends JDialog {

    private static final Color PRIMARY = new Color(40, 120, 215);
    private static final Color HOVER = new Color(230, 240, 255);
    private static final Color TODAY_BG = new Color(255, 240, 220);

    private YearMonth currentMonth;
    private LocalDate selectedDate;
    private LocalDate today = LocalDate.now();

    private JLabel monthLabel;
    private JPanel gridPanel;
    private JLabel resultLabel;
    private boolean confirmed = false;

    private DatePickerDialog(Window owner, String title, LocalDate initDate) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        this.selectedDate = initDate;
        this.currentMonth = YearMonth.from(initDate);

        setSize(380, 440);
        setLocationRelativeTo(owner);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));

        // ===== 顶部：上一月 / 年月标题 / 下一月 =====
        JPanel top = new JPanel(new BorderLayout());

        JButton prevBtn = arrowBtn("<<");
        prevBtn.addActionListener(e -> {
            currentMonth = currentMonth.minusMonths(1);
            refreshGrid();
        });

        monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 17));

        JButton nextBtn = arrowBtn(">>");
        nextBtn.addActionListener(e -> {
            currentMonth = currentMonth.plusMonths(1);
            refreshGrid();
        });

        top.add(prevBtn, BorderLayout.WEST);
        top.add(monthLabel, BorderLayout.CENTER);
        top.add(nextBtn, BorderLayout.EAST);

        // ===== 星期表头 =====
        String[] weekNames = {"一", "二", "三", "四", "五", "六", "日"};
        JPanel header = new JPanel(new GridLayout(1, 7, 4, 4));
        for (String w : weekNames) {
            JLabel l = new JLabel(w, SwingConstants.CENTER);
            l.setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
            l.setForeground(Color.GRAY);
            header.add(l);
        }

        // ===== 日期网格 =====
        gridPanel = new JPanel(new GridLayout(6, 7, 4, 4));

        // ===== 底部：已选日期 + 按钮 =====
        resultLabel = new JLabel();
        resultLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
        resultLabel.setBorder(new EmptyBorder(0, 4, 6, 0));
        resultLabel.setMinimumSize(new Dimension(160, 20));
        resultLabel.setPreferredSize(new Dimension(160, 20));

        JButton todayBtn = new JButton("今天");
        todayBtn.addActionListener(e -> {
            selectedDate = LocalDate.now();
            currentMonth = YearMonth.from(selectedDate);
            refreshGrid();
        });
        JButton okBtn = new JButton("确定");
        okBtn.addActionListener(e -> {
            confirmed = true;
            dispose();
        });
        JButton cancelBtn = new JButton("取消");
        cancelBtn.addActionListener(e -> {
            confirmed = false;
            dispose();
        });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btns.setOpaque(false);
        btns.add(todayBtn);
        btns.add(okBtn);
        btns.add(cancelBtn);

        // 已选日期单独一行，右对齐
        JPanel resultWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        resultWrap.setOpaque(false);
        resultWrap.add(resultLabel);

        JPanel bottom = new JPanel(new BorderLayout(0, 4));
        bottom.setOpaque(false);
        bottom.add(resultWrap, BorderLayout.NORTH);
        bottom.add(btns, BorderLayout.SOUTH);

        // ===== 组装 =====
        JPanel center = new JPanel(new BorderLayout(0, 6));
        center.add(header, BorderLayout.NORTH);
        center.add(gridPanel, BorderLayout.CENTER);

        JPanel wrap = new JPanel(new BorderLayout(0, 10));
        wrap.add(center, BorderLayout.CENTER);
        wrap.add(bottom, BorderLayout.SOUTH);

        root.add(top, BorderLayout.NORTH);
        root.add(wrap, BorderLayout.CENTER);
        setContentPane(root);

        refreshGrid();
    }

    private JButton arrowBtn(String text) {
        JButton b = new JButton(text);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFont(new Font("Dialog", Font.BOLD, 16));   // 用 Dialog 字体，箭头符号一定能显示
        b.setForeground(PRIMARY);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(2, 10, 2, 10));
        return b;
    }

    /** 刷新当月日期格 */
    private void refreshGrid() {
        monthLabel.setText(currentMonth.getYear() + " 年 " + currentMonth.getMonthValue() + " 月");
        resultLabel.setText("已选：" + (selectedDate == null ? "无" : selectedDate.format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd"))));

        gridPanel.removeAll();

        LocalDate firstDay = currentMonth.atDay(1);
        // 周一为一周起点，算出前面要补几个空格
        int offset = firstDay.getDayOfWeek().getValue() - 1; // 周一=1 -> 0
        int daysInMonth = currentMonth.lengthOfMonth();

        // 补空格
        for (int i = 0; i < offset; i++) {
            gridPanel.add(placeholder());
        }

        for (int d = 1; d <= daysInMonth; d++) {
            LocalDate date = currentMonth.atDay(d);
            gridPanel.add(dayCell(date));
        }

        // 末尾补满 6 行，避免窗口跳动
        int total = offset + daysInMonth;
        int tail = (7 - total % 7) % 7;
        for (int i = 0; i < tail; i++) {
            gridPanel.add(placeholder());
        }

        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private JComponent placeholder() {
        JLabel l = new JLabel();
        l.setOpaque(true);
        l.setBackground(new Color(248, 248, 248));
        return l;
    }

    /** 生成单个日期格子 */
    private JComponent dayCell(LocalDate date) {
        JLabel cell = new JLabel(String.valueOf(date.getDayOfMonth()), SwingConstants.CENTER);
        cell.setOpaque(true);
        cell.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
        cell.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        boolean isToday = date.equals(today);
        boolean isSelected = date.equals(selectedDate);

        if (isSelected) {
            cell.setBackground(PRIMARY);
            cell.setForeground(Color.WHITE);
            cell.setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
        } else if (isToday) {
            cell.setBackground(TODAY_BG);
            cell.setForeground(new Color(200, 100, 0));
        } else {
            cell.setBackground(Color.WHITE);
            cell.setForeground(new Color(50, 50, 50));
        }

        // 周末淡一点
        if (!isSelected && (date.getDayOfWeek() == DayOfWeek.SATURDAY

                || date.getDayOfWeek() == DayOfWeek.SUNDAY)) {
            cell.setForeground(new Color(150, 150, 150));
        }

        cell.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!date.equals(selectedDate)) {
                    cell.setBackground(HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (date.equals(selectedDate)) {
                    cell.setBackground(PRIMARY);
                } else if (date.equals(today)) {
                    cell.setBackground(TODAY_BG);
                } else {
                    cell.setBackground(Color.WHITE);
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                selectedDate = date;
                refreshGrid();
            }
        });

        return cell;
    }

    /**
     * 静态入口：弹出日历，返回选中日期；取消返回 null
     */
    public static LocalDate show(Component parent, String title, LocalDate initDate) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        DatePickerDialog dialog = new DatePickerDialog(owner, title,
                initDate == null ? LocalDate.now() : initDate);
        dialog.setVisible(true);
        return dialog.confirmed ? dialog.selectedDate : null;
    }
}