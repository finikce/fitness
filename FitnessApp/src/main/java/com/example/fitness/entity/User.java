package com.example.fitness.entity;

import java.time.LocalDateTime;

/**
 * 用户实体 —— 对应表 user
 */
public class User {
    private Integer userId;
    private String username;
    private String password;
    private Double height;            // 身高cm（库是 decimal，这里用 double 承接）
    private LocalDateTime createTime;

    public User() {}

    public User(String username, String password, Double height) {
        this.username = username;
        this.password = password;
        this.height = height;
    }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Double getHeight() { return height; }
    public void setHeight(Double height) { this.height = height; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    /** BMI = 体重kg / 身高m^2 */
    public Double calculateBMI(Double weight) {
        if (weight == null || height == null || height <= 0) return 0.0;
        double m = height / 100;
        return weight / (m * m);
    }

    @Override
    public String toString() {
        return "User{userId=" + userId + ", username='" + username +
                "', height=" + height + ", createTime=" + createTime + '}';
    }
}