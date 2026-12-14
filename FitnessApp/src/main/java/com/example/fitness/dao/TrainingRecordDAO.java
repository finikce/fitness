package com.example.fitness.dao;

import com.example.fitness.entity.TrainingRecord;
import com.example.fitness.util.JDBCUtil;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 训练动作记录 —— 对应表 training_records（复数）
 * 字段：train_date, action_name, reps, sets, photo_path
 */
public class TrainingRecordDAO {

    public int insert(TrainingRecord r) {
        String sql = "INSERT INTO training_records " +
                "(user_id, train_date, action_name, reps, sets, photo_path) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, r.getUserId());
            pstmt.setDate(2, Date.valueOf(r.getTrainDate()));
            pstmt.setString(3, r.getActionName());
            pstmt.setObject(4, r.getReps());
            pstmt.setObject(5, r.getSets());
            pstmt.setString(6, r.getPhotoPath());
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("新增训练记录失败");
            e.printStackTrace();
            return 0;
        } finally {
            JDBCUtil.close(pstmt, conn);
        }
    }

    public int deleteById(Integer trainingId) {
        String sql = "DELETE FROM training_records WHERE training_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, trainingId);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("删除训练记录失败");
            e.printStackTrace();
            return 0;
        } finally {
            JDBCUtil.close(pstmt, conn);
        }
    }

    public int update(TrainingRecord r) {
        String sql = "UPDATE training_records SET train_date = ?, action_name = ?, " +
                "reps = ?, sets = ?, photo_path = ? WHERE training_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setDate(1, Date.valueOf(r.getTrainDate()));
            pstmt.setString(2, r.getActionName());
            pstmt.setObject(3, r.getReps());
            pstmt.setObject(4, r.getSets());
            pstmt.setString(5, r.getPhotoPath());
            pstmt.setInt(6, r.getTrainingId());
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("更新训练记录失败");
            e.printStackTrace();
            return 0;
        } finally {
            JDBCUtil.close(pstmt, conn);
        }
    }

    /** 某用户某天训练记录 */
    public List<TrainingRecord> findByDate(Integer userId, LocalDate date) {
        String sql = "SELECT * FROM training_records WHERE user_id = ? AND train_date = ? " +
                "ORDER BY training_id DESC";
        List<TrainingRecord> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setDate(2, Date.valueOf(date));
            rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(mapToTrainingRecord(rs));
            }
        } catch (SQLException e) {
            System.out.println("查询训练记录失败");
            e.printStackTrace();
        } finally {
            JDBCUtil.close(rs, pstmt, conn);
        }
        return list;
    }

    /** 某用户全部训练记录 */
    public List<TrainingRecord> findByUserId(Integer userId) {
        String sql = "SELECT * FROM training_records WHERE user_id = ? ORDER BY train_date DESC";
        List<TrainingRecord> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(mapToTrainingRecord(rs));
            }
        } catch (SQLException e) {
            System.out.println("查询训练记录列表失败");
            e.printStackTrace();
        } finally {
            JDBCUtil.close(rs, pstmt, conn);
        }
        return list;
    }

    private TrainingRecord mapToTrainingRecord(ResultSet rs) throws SQLException {
        TrainingRecord r = new TrainingRecord();
        r.setTrainingId(rs.getInt("training_id"));
        r.setUserId(rs.getInt("user_id"));
        Date d = rs.getDate("train_date");
        if (d != null) r.setTrainDate(d.toLocalDate());
        r.setActionName(rs.getString("action_name"));
        int reps = rs.getInt("reps");
        r.setReps(rs.wasNull() ? null : reps);
        int sets = rs.getInt("sets");
        r.setSets(rs.wasNull() ? null : sets);
        r.setPhotoPath(rs.getString("photo_path"));
        Timestamp ts = rs.getTimestamp("create_time");
        if (ts != null) r.setCreateTime(ts.toLocalDateTime());
        return r;
    }

    public static void main(String[] args) {
        TrainingRecordDAO dao = new TrainingRecordDAO();
        TrainingRecord r = new TrainingRecord(1, LocalDate.now(), "深蹲", 15, 4);
        r.setPhotoPath("D:squat.jpg");
        int rows = dao.insert(r);
        System.out.println(rows > 0 ? "新增训练记录成功" : "新增训练记录失败");

        List<TrainingRecord> list = dao.findByUserId(1);
        System.out.println("用户1训练记录数: " + list.size());
        for (TrainingRecord t : list) {
            System.out.println(t);
        }
    }
}