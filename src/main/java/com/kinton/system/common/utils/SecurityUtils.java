package com.kinton.system.common.utils;

/**
 * 安全工具类
 */
public class SecurityUtils {

    public static boolean isAdmin() {
        return false;
    }

    public static String getUsername() {
        return "system";
    }

    public static Long getUserId() {
        return 1L;
    }
}