package com.example.fitness.dao;

import com.example.fitness.entity.WeightRecord;
import com.example.fitness.util.JDBCUtil;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 体重及营养目标记录 —— 对应表 weight_records（复数）
 */
public class WeightRecordDAO {

    public int insert(WeightRecord r) {
        String sql = "INSERT INTO weight_records " +
                "(user_id, record_date, weight, target_fiber, target_protein, target_carbs, target_fat) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, r.getUserId());
            pstmt.setDate(2, Date.valueOf(r.getRecordDate()));
            pstmt.setDouble(3, r.getWeight());
            pstmt.setObject(4, r.getTargetFiber());
            pstmt.setObject(5, r.getTargetProtein());
            pstmt.setObject(6, r.getTargetCarbs());
            pstmt.setObject(7, r.getTargetFat());
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("新增体重记录失败");
            e.printStackTrace();
            return 0;
        } finally {
            JDBCUtil.close(pstmt, conn);
        }
    }

    public int deleteById(Integer weightId) {
        String sql = "DELETE FROM weight_records WHERE weight_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, weightId);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("删除体重记录失败");
            e.printStackTrace();
            return 0;
        } finally {
            JDBCUtil.close(pstmt, conn);
        }
    }

    public int update(WeightRecord r) {
        String sql = "UPDATE weight_records SET record_date = ?, weight = ?, " +
                "target_fiber = ?, target_protein = ?, target_carbs = ?, target_fat = ? " +
                "WHERE weight_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setDate(1, Date.valueOf(r.getRecordDate()));
            pstmt.setDouble(2, r.getWeight());
            pstmt.setObject(3, r.getTargetFiber());
            pstmt.setObject(4, r.getTargetProtein());
            pstmt.setObject(5, r.getTargetCarbs());
            pstmt.setObject(6, r.getTargetFat());
            pstmt.setInt(7, r.getWeightId());
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("更新体重记录失败");
            e.printStackTrace();
            return 0;
        } finally {
            JDBCUtil.close(pstmt, conn);
        }
    }

    /** 某用户全部体重记录（最新在前） */
    public List<WeightRecord> findByUserId(Integer userId) {
        String sql = "SELECT * FROM weight_records WHERE user_id = ? ORDER BY record_date DESC";
        List<WeightRecord> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(mapToWeightRecord(rs));
            }
        } catch (SQLException e) {
            System.out.println("查询体重记录失败");
            e.printStackTrace();
        } finally {
            JDBCUtil.close(rs, pstmt, conn);
        }
        return list;
    }

    /** 日期范围（画折线图用，按日期升序） */
    public List<WeightRecord> findByDateRange(Integer userId, LocalDate start, LocalDate end) {
        String sql = "SELECT * FROM weight_records " +
                "WHERE user_id = ? AND record_date BETWEEN ? AND ? ORDER BY record_date ASC";
        List<WeightRecord> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setDate(2, Date.valueOf(start));
            pstmt.setDate(3, Date.valueOf(end));
            rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(mapToWeightRecord(rs));
            }
        } catch (SQLException e) {
            System.out.println("查询体重记录范围失败");
            e.printStackTrace();
        } finally {
            JDBCUtil.close(rs, pstmt, conn);
        }
        return list;
    }

    /** 某用户最新一条体重记录 */
    public WeightRecord findLatest(Integer userId) {
        String sql = "SELECT * FROM weight_records WHERE user_id = ? " +
                "ORDER BY record_date DESC LIMIT 1";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapToWeightRecord(rs);
            }
        } catch (SQLException e) {
            System.out.println("查询最新体重记录失败");
            e.printStackTrace();
        } finally {
            JDBCUtil.close(rs, pstmt, conn);
        }
        return null;
    }

    private WeightRecord mapToWeightRecord(ResultSet rs) throws SQLException {
        WeightRecord r = new WeightRecord();
        r.setWeightId(rs.getInt("weight_id"));
        r.setUserId(rs.getInt("user_id"));
        Date d = rs.getDate("record_date");
        if (d != null) r.setRecordDate(d.toLocalDate());
        r.setWeight(rs.getDouble("weight"));
        r.setTargetFiber(getNullableDouble(rs, "target_fiber"));
        r.setTargetProtein(getNullableDouble(rs, "target_protein"));
        r.setTargetCarbs(getNullableDouble(rs, "target_carbs"));
        r.setTargetFat(getNullableDouble(rs, "target_fat"));
        Timestamp ts = rs.getTimestamp("create_time");
        if (ts != null) r.setCreateTime(ts.toLocalDateTime());
        return r;
    }

    /** decimal 字段可能为 NULL，统一安全读取 */
    private Double getNullableDouble(ResultSet rs, String col) throws SQLException {
        double v = rs.getDouble(col);
        return rs.wasNull() ? null : v;
    }

    public static void main(String[] args) {
        WeightRecordDAO dao = new WeightRecordDAO();
        WeightRecord r = new WeightRecord(1, LocalDate.now(), 70.5);
        r.setTargetProtein(120.0);
        r.setTargetCarbs(250.0);
        r.setTargetFat(70.0);
        r.setTargetFiber(25.0);
        int rows = dao.insert(r);
        System.out.println(rows > 0 ? "新增体重记录成功" : "新增体重记录失败");

        List<WeightRecord> list = dao.findByUserId(1);
        System.out.println("用户1体重记录数: " + list.size());
        for (WeightRecord w : list) {
            System.out.println(w);
        }
        System.out.println("最新记录: " + dao.findLatest(1));
    }
}