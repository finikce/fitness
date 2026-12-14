package com.example.fitness.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 数据库初始化器
 * 程序启动时自动创建数据库和所有表
 * 使用 CREATE TABLE IF NOT EXISTS，重复运行不会报错
 */
public class DatabaseInitializer {

    // 连接 MySQL 服务器（不指定数据库，用于创建数据库）
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306" +
            "?useSSL=false&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true" +
            "&characterEncoding=UTF-8";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "skam8211haha@AB";  // ← 改成你自己的密码

    /**
     * 初始化数据库和所有表
     * 在程序启动时调用一次即可
     */
    public static void init() {
        // 第一步：连接服务器，创建数据库（如果不存在）
        createDatabase();

        // 第二步：连接数据库，创建所有表
        createTables();

        // 第三步：插入默认测试用户
        insertDefaultData();

        System.out.println("✅ 数据库初始化完成");
    }

    /** 创建数据库（如果不存在） */
    private static void createDatabase() {
        String sql = "CREATE DATABASE IF NOT EXISTS fitness_app_db " +
                "DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci";
        try (Connection conn = DriverManager.getConnection(SERVER_URL, USERNAME, PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("✅ 数据库 fitness_app_db 已就绪");
        } catch (SQLException e) {
            throw new RuntimeException("创建数据库失败", e);
        }
    }

    /** 创建所有表（复用你的 JDBCUtil） */
    private static void createTables() {
        // 用户表
        String createUserTable =
                "CREATE TABLE IF NOT EXISTS user (" +
                        "    user_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID'," +
                        "    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名'," +
                        "    password VARCHAR(100) NOT NULL COMMENT '密码(建议加密存储)'," +
                        "    height DECIMAL(5,2) COMMENT '身高(cm)，用于辅助计算'," +
                        "    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户基础信息表'";

        // 体重记录表
        String createWeightTable =
                "CREATE TABLE IF NOT EXISTS weight_records (" +
                        "    weight_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '体重记录ID'," +
                        "    user_id INT NOT NULL COMMENT '关联用户ID'," +
                        "    record_date DATE NOT NULL COMMENT '记录日期'," +
                        "    weight DECIMAL(5,2) NOT NULL COMMENT '当前体重(kg)'," +
                        "    target_fiber DECIMAL(6,2) COMMENT '建议膳食纤维(g)'," +
                        "    target_protein DECIMAL(6,2) COMMENT '建议蛋白质(g)'," +
                        "    target_carbs DECIMAL(6,2) COMMENT '建议碳水(g)'," +
                        "    target_fat DECIMAL(6,2) COMMENT '建议脂肪(g)'," +
                        "    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                        "    CONSTRAINT fk_weight_user FOREIGN KEY (user_id) REFERENCES user(user_id) ON DELETE CASCADE," +
                        "    INDEX idx_record_date (record_date)" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='体重及营养目标记录表'";

        // 饮食记录表
        String createDietTable =
                "CREATE TABLE IF NOT EXISTS diet_records (" +
                        "    diet_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '饮食记录ID'," +
                        "    user_id INT NOT NULL COMMENT '关联用户ID'," +
                        "    meal_date DATE NOT NULL COMMENT '用餐日期'," +
                        "    meal_type VARCHAR(20) NOT NULL COMMENT '餐次(早餐/午餐/晚餐/加餐)'," +
                        "    food_name VARCHAR(100) NOT NULL COMMENT '食物名称'," +
                        "    calories INT COMMENT '卡路里(kcal)'," +
                        "    remark VARCHAR(255) COMMENT '备注'," +
                        "    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                        "    CONSTRAINT fk_diet_user FOREIGN KEY (user_id) REFERENCES user(user_id) ON DELETE CASCADE," +
                        "    INDEX idx_meal_date (meal_date)" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日饮食记录表'";

        // 训练记录表（已去除 photo_path）
        String createTrainingTable =
                "CREATE TABLE IF NOT EXISTS training_records (" +
                        "    training_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '训练记录ID'," +
                        "    user_id INT NOT NULL COMMENT '关联用户ID'," +
                        "    train_date DATE NOT NULL COMMENT '训练日期'," +
                        "    action_name VARCHAR(100) NOT NULL COMMENT '动作名称(如: 杠铃深蹲)'," +
                        "    reps INT NOT NULL COMMENT '个数(次数)'," +
                        "    sets INT NOT NULL COMMENT '组数'," +
                        "    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                        "    CONSTRAINT fk_training_user FOREIGN KEY (user_id) REFERENCES user(user_id) ON DELETE CASCADE," +
                        "    INDEX idx_train_date (train_date)" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日训练动作记录表'";

        try (Connection conn = JDBCUtil.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createUserTable);
            System.out.println("✅ 表 user 已就绪");

            stmt.execute(createWeightTable);
            System.out.println("✅ 表 weight_records 已就绪");

            stmt.execute(createDietTable);
            System.out.println("✅ 表 diet_records 已就绪");

            stmt.execute(createTrainingTable);
            System.out.println("✅ 表 training_records 已就绪");
        } catch (SQLException e) {
            throw new RuntimeException("创建表失败", e);
        }
    }

    /** 插入默认测试用户（如果不存在） */
    private static void insertDefaultData() {
        String sql = "INSERT IGNORE INTO user (username, password, height) " +
                "VALUES ('admin', '123456', 175.00)";
        try (Connection conn = JDBCUtil.getConnection();
             Statement stmt = conn.createStatement()) {
            int rows = stmt.executeUpdate(sql);
            if (rows > 0) {
                System.out.println("✅ 默认测试用户 admin 已创建");
            }
        } catch (SQLException e) {
            System.err.println("⚠️ 插入默认用户失败: " + e.getMessage());
        }
    }
}