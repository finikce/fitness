package com.example.fitness.util;

import java.sql.*;

/**
 * JDBC 工具类
 * 封装数据库连接的获取与资源的关闭
 */
public class JDBCUtil {

    // 数据库连接配置
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL = "jdbc:mysql://localhost:3306/fitness_app_db" +
            "?useSSL=false&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true" +
            "&characterEncoding=UTF-8";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "skam8211haha@AB";  // ← 改成你自己的密码

    /**
     * 静态代码块：加载驱动（类加载时执行一次）
     */
    static {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            System.out.println("❌ MySQL 驱动加载失败");
            e.printStackTrace();
        }
    }

    /**
     * 获取数据库连接
     * @return Connection 连接对象
     */
    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USERNAME, PASSWORD);
        } catch (SQLException e) {
            System.out.println("❌ 数据库连接失败");
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 关闭资源（三个都关）
     * 注意关闭顺序：ResultSet → Statement → Connection
     */
    public static void close(ResultSet rs, Statement stmt, Connection conn) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 关闭资源（只关 Statement 和 Connection，用于增删改）
     */
    public static void close(Statement stmt, Connection conn) {
        close(null, stmt, conn);
    }

    /**
     * 测试方法：验证工具类是否可用
     */
    public static void main(String[] args) {
        Connection conn = getConnection();
        if (conn != null) {
            System.out.println("✅ JDBCUtil 工具类工作正常");
            try {
                System.out.println("数据库：" + conn.getMetaData().getDatabaseProductName());
                System.out.println("版本：" + conn.getMetaData().getDatabaseProductVersion());
            } catch (SQLException e) {
                e.printStackTrace();
            }
            close(null, conn);
        } else {
            System.out.println("❌ JDBCUtil 获取连接失败");
        }
    }
}
