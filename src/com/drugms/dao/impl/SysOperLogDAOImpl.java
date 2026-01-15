package com.drugms.dao.impl;

import com.drugms.dao.SysOperLogDAO;
import com.drugms.model.SysOperLog;
import com.drugms.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 操作日志DAO实现类（适配你的DBUtil工具类）
 */
public class SysOperLogDAOImpl implements SysOperLogDAO {
    private Connection conn = null;
    private PreparedStatement pstmt = null;
    private ResultSet rs = null;

    @Override
    public boolean insert(SysOperLog log) {
        String sql = "INSERT INTO sys_oper_log (user_id, oper_type, oper_obj_id, oper_result, oper_desc, is_deleted) VALUES (?, ?, ?, ?, ?, ?)";
        try {
            // 1. 获取连接（使用你的DBUtil）
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            // 2. 赋值参数
            pstmt.setInt(1, log.getUserId());
            pstmt.setString(2, log.getOperType());
            pstmt.setString(3, log.getOperObjId());
            pstmt.setString(4, log.getOperResult());
            // 处理operDesc可能为null的情况
            pstmt.setString(5, log.getOperDesc() == null ? "" : log.getOperDesc());
            pstmt.setInt(6, log.getIsDeleted());
            // 3. 执行插入
            int rows = pstmt.executeUpdate();
            return rows > 0; // 插入成功返回true
        } catch (SQLException e) {
            System.err.println("插入日志失败：" + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            // 4. 关闭资源（使用补充的close方法）
            DBUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public SysOperLog getById(int logId) {
        String sql = "SELECT * FROM sys_oper_log WHERE log_id = ?";
        SysOperLog log = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, logId);
            rs = pstmt.executeQuery();
            // 解析结果集
            if (rs.next()) {
                log = new SysOperLog();
                log.setLogId(rs.getInt("log_id"));
                log.setUserId(rs.getInt("user_id"));
                log.setOperTime(rs.getDate("oper_time"));
                log.setOperType(rs.getString("oper_type"));
                log.setOperObjId(rs.getString("oper_obj_id"));
                log.setOperResult(rs.getString("oper_result"));
                log.setOperDesc(rs.getString("oper_desc"));
                log.setIsDeleted(rs.getInt("is_deleted"));
            }
            return log;
        } catch (SQLException e) {
            System.err.println("查询日志失败：" + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public boolean update(SysOperLog log) {
        String sql = "UPDATE sys_oper_log SET is_deleted = ? WHERE log_id = ?";
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, log.getIsDeleted());
            pstmt.setInt(2, log.getLogId());
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("更新日志失败：" + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<SysOperLog> listAll() {
        String sql = "SELECT * FROM sys_oper_log WHERE is_deleted != 1"; // 排除已删除的日志
        List<SysOperLog> logList = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            // 遍历结果集
            while (rs.next()) {
                SysOperLog log = new SysOperLog();
                log.setLogId(rs.getInt("log_id"));
                log.setUserId(rs.getInt("user_id"));
                log.setOperTime(rs.getDate("oper_time"));
                log.setOperType(rs.getString("oper_type"));
                log.setOperObjId(rs.getString("oper_obj_id"));
                log.setOperResult(rs.getString("oper_result"));
                log.setOperDesc(rs.getString("oper_desc"));
                log.setIsDeleted(rs.getInt("is_deleted"));
                logList.add(log);
            }
            return logList;
        } catch (SQLException e) {
            System.err.println("查询所有日志失败：" + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }
}