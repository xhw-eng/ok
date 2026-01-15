package com.drugms.dao.impl;

import com.drugms.dao.SysPermissionDAO;
import com.drugms.model.SysPermission;
import com.drugms.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 权限DAO实现类（适配你的DBUtil）
 */
public class SysPermissionDAOImpl implements SysPermissionDAO {
    private Connection conn = null;
    private PreparedStatement pstmt = null;
    private ResultSet rs = null;

    @Override
    public Integer getPermIdByCode(String permCode) {
        String sql = "SELECT perm_id FROM sys_permission WHERE perm_code = ?";
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, permCode);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("perm_id");
            }
            return null;
        } catch (SQLException e) {
            System.err.println("根据编码查询权限ID失败：" + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public SysPermission getById(int permId) {
        String sql = "SELECT * FROM sys_permission WHERE perm_id = ?";
        SysPermission perm = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, permId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                perm = new SysPermission();
                perm.setPermId(rs.getInt("perm_id"));
                perm.setPermName(rs.getString("perm_name"));
                perm.setPermCode(rs.getString("perm_code"));
                perm.setPermDesc(rs.getString("perm_desc"));
            }
            return perm;
        } catch (SQLException e) {
            System.err.println("根据ID查询权限失败：" + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<SysPermission> listAll() {
        String sql = "SELECT * FROM sys_permission";
        List<SysPermission> permList = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                SysPermission perm = new SysPermission();
                perm.setPermId(rs.getInt("perm_id"));
                perm.setPermName(rs.getString("perm_name"));
                perm.setPermCode(rs.getString("perm_code"));
                perm.setPermDesc(rs.getString("perm_desc"));
                permList.add(perm);
            }
            return permList;
        } catch (SQLException e) {
            System.err.println("查询所有权限失败：" + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }
}