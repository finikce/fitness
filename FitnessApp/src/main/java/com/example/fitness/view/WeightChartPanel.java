package com.example.fitness.view;

import com.example.fitness.entity.WeightRecord;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * 体重趋势折线图：不依赖第三方图表库，纯 Java2D 绘制
 */
public class WeightChartPanel extends JPanel {
    private List<WeightRecord> records;

    public WeightChartPanel() {
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createTitledBorder("体重变化趋势"));
    }

    public void setData(List<WeightRecord> records) {
        this.records = records;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int padL = 55, padR = 30, padT = 25, padB = 40;
        int chartW = w - padL - padR;
        int chartH = h - padT - padB;

        // 画坐标轴
        g2.setColor(Color.GRAY);
        g2.drawLine(padL, padT, padL, padT + chartH);        // Y轴
        g2.drawLine(padL, padT + chartH, padL + chartW, padT + chartH); // X轴

        if (records == null || records.isEmpty()) {
            g2.setColor(Color.DARK_GRAY);
            g2.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
            g2.drawString("暂无体重数据，请先添加记录", padL + 20, padT + chartH / 2);
            return;
        }

        // 按日期升序整理（DAO 的 findByDateRange 已升序，这里保险再排）
        List<WeightRecord> data = new java.util.ArrayList<>(records);
        data.sort((a, b) -> a.getRecordDate().compareTo(b.getRecordDate()));

        // 求 min/max
        double minW = Double.MAX_VALUE, maxW = -Double.MAX_VALUE;
        for (WeightRecord r : data) {
            if (r.getWeight() != null) {
                minW = Math.min(minW, r.getWeight());
                maxW = Math.max(maxW, r.getWeight());
            }
        }
        double range = maxW - minW;
        if (range == 0) {
            minW -= 1;
            maxW += 1;
            range = maxW - minW;
        }
        // 上下留白
        double yMin = minW - range * 0.1;
        double yMax = maxW + range * 0.1;
        double ySpan = yMax - yMin;

        // Y轴刻度文字
        g2.setColor(Color.GRAY);
        g2.setFont(new Font("Microsoft YaHei", Font.PLAIN, 11));
        for (int i = 0; i <= 4; i++) {
            double val = yMin + ySpan * i / 4.0;
            int y = padT + chartH - (int) (chartH * i / 4.0);
            g2.drawString(String.format("%.1f", val), 8, y + 4);
            g2.drawLine(padL - 4, y, padL, y);
        }

        // 数据点
        int n = data.size();
        double xStep = n > 1 ? (double) chartW / (n - 1) : 0;
        g2.setColor(new Color(40, 120, 215));
        g2.setStroke(new BasicStroke(2f));

        int prevX = 0, prevY = 0;
        for (int i = 0; i < n; i++) {
            WeightRecord r = data.get(i);
            int x = padL + (int) (xStep * i);
            int y = padT + chartH - (int) ((r.getWeight() - yMin) / ySpan * chartH);
            if (i > 0) {
                g2.drawLine(prevX, prevY, x, y);
            }
            g2.fillOval(x - 4, y - 4, 8, 8);
            // 数值标签
            g2.setColor(new Color(30, 90, 180));
            g2.setFont(new Font("Microsoft YaHei", Font.PLAIN, 11));
            g2.drawString(String.valueOf(r.getWeight()), x - 12, y - 8);
            g2.setColor(new Color(40, 120, 215));
            g2.setStroke(new BasicStroke(2f));
            prevX = x;
            prevY = y;
        }

        // X轴日期标签（首尾+中间）
        g2.setColor(Color.GRAY);
        for (int idx = 0; idx < n; idx++) {
            if (idx == 0 || idx == n - 1 || idx == n / 2) {
                int x = padL + (int) (xStep * idx);
                g2.drawString(data.get(idx).getRecordDate().toString(),
                        x - 22, padT + chartH + 18);
            }
        }
    }
}