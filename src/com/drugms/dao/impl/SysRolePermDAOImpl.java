package com.drugms.dao.impl;

import com.drugms.dao.SysRolePermDAO;
import com.drugms.model.SysRolePerm;
import com.drugms.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 角色-权限关联DAO实现类（适配你的DBUtil）
 */
public class SysRolePermDAOImpl implements SysRolePermDAO {
    private Connection conn = null;
    private PreparedStatement pstmt = null;
    private ResultSet rs = null;

    @Override
    public boolean checkRolePerm(int roleId, int permId) {
        String sql = "SELECT COUNT(*) FROM sys_role_perm WHERE role_id = ? AND perm_id = ?";
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, roleId);
            pstmt.setInt(2, permId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                // 存在记录则返回true
                return rs.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            System.err.println("校验角色权限失败：" + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public boolean insert(SysRolePerm rolePerm) {
        String sql = "INSERT INTO sys_role_perm (role_id, perm_id) VALUES (?, ?)";
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, rolePerm.getRoleId());
            pstmt.setInt(2, rolePerm.getPermId());
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("绑定角色权限失败：" + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Integer> listPermIdByRoleId(int roleId) {
        String sql = "SELECT perm_id FROM sys_role_perm WHERE role_id = ?";
        List<Integer> permIdList = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, roleId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                permIdList.add(rs.getInt("perm_id"));
            }
            return permIdList;
        } catch (SQLException e) {
            System.err.println("查询角色权限ID失败：" + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }
}