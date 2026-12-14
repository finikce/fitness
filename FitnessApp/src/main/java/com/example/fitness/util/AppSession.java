package com.example.fitness.util;

import com.example.fitness.entity.User;

/**
 * 全局会话：保存当前登录用户，供各面板读取 userId / 个人信息
 */
public class AppSession {
    private static User currentUser;

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static Integer getUserId() {
        return currentUser == null ? null : currentUser.getUserId();
    }

    public static void clear() {
        currentUser = null;
    }
}
