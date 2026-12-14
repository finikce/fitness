package com.example.fitness.dao;

import com.example.fitness.entity.DietRecord;
import com.example.fitness.util.JDBCUtil;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 饮食记录 —— 对应表 diet_records（复数），日期字段 meal_date，calories 为 INT
 */
public class DietRecordDAO {

    public int insert(DietRecord r) {
        String sql = "INSERT INTO diet_records " +
                "(user_id, meal_date, meal_type, food_name, calories, remark) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, r.getUserId());
            pstmt.setDate(2, Date.valueOf(r.getMealDate()));
            pstmt.setString(3, r.getMealType());
            pstmt.setString(4, r.getFoodName());
            pstmt.setObject(5, r.getCalories());
            pstmt.setString(6, r.getRemark());
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("新增饮食记录失败");
            e.printStackTrace();
            return 0;
        } finally {
            JDBCUtil.close(pstmt, conn);
        }
    }

    public int deleteById(Integer dietId) {
        String sql = "DELETE FROM diet_records WHERE diet_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, dietId);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("删除饮食记录失败");
            e.printStackTrace();
            return 0;
        } finally {
            JDBCUtil.close(pstmt, conn);
        }
    }

    public int update(DietRecord r) {
        String sql = "UPDATE diet_records SET meal_date = ?, meal_type = ?, food_name = ?, " +
                "calories = ?, remark = ? WHERE diet_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setDate(1, Date.valueOf(r.getMealDate()));
            pstmt.setString(2, r.getMealType());
            pstmt.setString(3, r.getFoodName());
            pstmt.setObject(4, r.getCalories());
            pstmt.setString(5, r.getRemark());
            pstmt.setInt(6, r.getDietId());
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("更新饮食记录失败");
            e.printStackTrace();
            return 0;
        } finally {
            JDBCUtil.close(pstmt, conn);
        }
    }

    /** 某天饮食记录，按餐次顺序排 */
    public List<DietRecord> findByDate(Integer userId, LocalDate date) {
        String sql = "SELECT * FROM diet_records WHERE user_id = ? AND meal_date = ? " +
                "ORDER BY FIELD(meal_type, '早餐', '午餐', '晚餐', '加餐')";
        List<DietRecord> list = new ArrayList<>();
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
                list.add(mapToDietRecord(rs));
            }
        } catch (SQLException e) {
            System.out.println("查询饮食记录失败");
            e.printStackTrace();
        } finally {
            JDBCUtil.close(rs, pstmt, conn);
        }
        return list;
    }

    /** 某天总摄入卡路里 */
    public int getTotalCaloriesByDate(Integer userId, LocalDate date) {
        String sql = "SELECT IFNULL(SUM(calories), 0) FROM diet_records " +
                "WHERE user_id = ? AND meal_date = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setDate(2, Date.valueOf(date));
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            JDBCUtil.close(rs, pstmt, conn);
        }
        return 0;
    }

    private DietRecord mapToDietRecord(ResultSet rs) throws SQLException {
        DietRecord r = new DietRecord();
        r.setDietId(rs.getInt("diet_id"));
        r.setUserId(rs.getInt("user_id"));
        Date d = rs.getDate("meal_date");
        if (d != null) r.setMealDate(d.toLocalDate());
        r.setMealType(rs.getString("meal_type"));
        r.setFoodName(rs.getString("food_name"));
        int c = rs.getInt("calories");
        r.setCalories(rs.wasNull() ? null : c);
        r.setRemark(rs.getString("remark"));
        Timestamp ts = rs.getTimestamp("create_time");
        if (ts != null) r.setCreateTime(ts.toLocalDateTime());
        return r;
    }

    public static void main(String[] args) {
        DietRecordDAO dao = new DietRecordDAO();
        DietRecord r = new DietRecord(1, LocalDate.now(), "早餐", "全麦面包+牛奶+鸡蛋", 450);
        r.setRemark("清淡");
        int rows = dao.insert(r);
        System.out.println(rows > 0 ? "新增饮食记录成功" : "新增饮食记录失败");

        List<DietRecord> list = dao.findByDate(1, LocalDate.now());
        System.out.println("今日饮食记录数: " + list.size());
        for (DietRecord d : list) {
            System.out.println(d);
        }
        System.out.println("今日摄入卡路里: " + dao.getTotalCaloriesByDate(1, LocalDate.now()));
    }
}
