package com.drugms.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DBUtil {
    // 适配MySQL 5.1驱动的URL（数据库名：drug_management_system）
    private static final String URL = "jdbc:mysql://localhost:3306/drug_management_system?useSSL=false&characterEncoding=utf8";
    private static final String USER = "root";
    private static final String PASSWORD = "123456";

    static {
        try {
            // MySQL 5.1驱动类名（无cj）
            Class.forName("com.mysql.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("驱动加载失败！请检查驱动包是否存在：");
            e.printStackTrace();
        }
    }

    /**
     * 获取数据库连接
     * 
     * @return 连接对象
     * @throws SQLException 连接失败时抛出异常
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("数据库连接成功！");
        } catch (SQLException e) {
            System.err.println("数据库连接失败：" + e.getMessage());
            e.printStackTrace();
            throw e; // 抛出异常，让上层处理
        }
        return conn;
    }

    /**
     * 关闭数据库资源（核心补充方法）
     * 
     * @param conn  连接对象
     * @param pstmt 预处理语句
     * @param rs    结果集
     */
    public static void close(Connection conn, PreparedStatement pstmt, ResultSet rs) {
        try {
            // 倒序关闭：先关结果集→再关Statement→最后关连接
            if (rs != null)
                rs.close();
            if (pstmt != null)
                pstmt.close();
            if (conn != null)
                conn.close();
        } catch (SQLException e) {
            System.err.println("关闭资源失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    // 重载：仅关闭连接和Statement（无结果集时用）
    public static void close(Connection conn, PreparedStatement pstmt) {
        close(conn, pstmt, null);
    }

    // 测试连接是否成功
    public static void main(String[] args) {
        try {
            Connection conn = getConnection();
            if (conn != null) {
                System.out.println("✅ 连接测试成功！");
                conn.close(); // 测试后关闭连接
            }
        } catch (SQLException e) {
            System.out.println("❌ 连接测试失败：" + e.getMessage());
        }
    }
}