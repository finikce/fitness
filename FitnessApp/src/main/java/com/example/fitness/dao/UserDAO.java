package com.example.fitness.dao;

import com.example.fitness.entity.User;
import com.example.fitness.util.JDBCUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户数据访问类 —— 对应表 user（保留字，用反引号）
 */
public class UserDAO {

    /** 新增用户，返回自增主键（失败返回 -1） */
    public int insert(User user) {
        String sql = "INSERT INTO `user` (username, password, height) VALUES (?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setObject(3, user.getHeight());
            pstmt.executeUpdate();
            rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("新增用户失败");
            e.printStackTrace();
        } finally {
            JDBCUtil.close(rs, pstmt, conn);
        }
        return -1;
    }

    /** 根据ID删除 */
    public int deleteById(Integer userId) {
        String sql = "DELETE FROM `user` WHERE user_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("删除用户失败");
            e.printStackTrace();
            return 0;
        } finally {
            JDBCUtil.close(pstmt, conn);
        }
    }

    /** 更新用户信息 */
    public int update(User user) {
        String sql = "UPDATE `user` SET username = ?, password = ?, height = ? WHERE user_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setObject(3, user.getHeight());
            pstmt.setInt(4, user.getUserId());
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("更新用户失败");
            e.printStackTrace();
            return 0;
        } finally {
            JDBCUtil.close(pstmt, conn);
        }
    }

    /** 根据ID查询 */
    public User findById(Integer userId) {
        String sql = "SELECT * FROM `user` WHERE user_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapToUser(rs);
            }
        } catch (SQLException e) {
            System.out.println("查询用户失败");
            e.printStackTrace();
        } finally {
            JDBCUtil.close(rs, pstmt, conn);
        }
        return null;
    }

    /** 登录验证，成功返回 User，失败返回 null */
    public User login(String username, String password) {
        String sql = "SELECT * FROM `user` WHERE username = ? AND password = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapToUser(rs);
            }
        } catch (SQLException e) {
            System.out.println("登录查询失败");
            e.printStackTrace();
        } finally {
            JDBCUtil.close(rs, pstmt, conn);
        }
        return null;
    }

    /** 用户名是否已存在 */
    public boolean isUsernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM `user` WHERE username = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            JDBCUtil.close(rs, pstmt, conn);
        }
        return false;
    }

    /** 查询全部用户 */
    public List<User> findAll() {
        String sql = "SELECT * FROM `user` ORDER BY user_id";
        List<User> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(mapToUser(rs));
            }
        } catch (SQLException e) {
            System.out.println("查询用户列表失败");
            e.printStackTrace();
        } finally {
            JDBCUtil.close(rs, pstmt, conn);
        }
        return list;
    }

    /** 行转对象：height 是 decimal，用 getDouble 安全读取，避免强转报错 */
    private User mapToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        double h = rs.getDouble("height");
        user.setHeight(rs.wasNull() ? null : h);
        Timestamp ts = rs.getTimestamp("create_time");
        if (ts != null) {
            user.setCreateTime(ts.toLocalDateTime());
        }
        return user;
    }

    public static void main(String[] args) {
        UserDAO dao = new UserDAO();

        if (!dao.isUsernameExists("zhangsan")) {
            User user = new User("zhangsan", "123456", 175.0);
            int id = dao.insert(user);
            System.out.println(id > 0 ? "新增用户成功, id=" + id : "新增用户失败");
        } else {
            System.out.println("用户 zhangsan 已存在");
        }

        List<User> list = dao.findAll();
        System.out.println("当前用户数量: " + list.size());
        for (User u : list) {
            System.out.println(u);
        }

        User login = dao.login("zhangsan", "123456");
        System.out.println(login != null ? "登录成功: " + login.getUsername() : "登录失败");
    }
}