package com.drugms.util;

import com.drugms.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * 权限校验工具类：判断角色是否有指定权限
 */
public class PermissionCheckUtil {

    /**
     * 核心方法：校验角色ID是否拥有指定权限编码
     * 
     * @param roleId   角色ID（1=管理员，2=库管，3=研究人员）
     * @param permCode 权限编码（如inventory:manage）
     * @return true=有权限，false=无权限
     */
    public static boolean hasPermission(int roleId, String permCode) {
        // 关联查询：角色-权限关联表 + 权限表
        String sql = "SELECT 1 FROM sys_role_perm rp " +
                "JOIN sys_permission p ON rp.perm_id = p.perm_id " +
                "WHERE rp.role_id = ? AND p.perm_code = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, roleId);
            pstmt.setString(2, permCode);
            rs = pstmt.executeQuery();

            boolean hasPerm = rs.next();
            System.out.println("【权限调试】角色ID：" + roleId + "，权限编码：" + permCode + " → 是否有权限：" + hasPerm);
            return hasPerm;
        } catch (Exception e) {
            System.out.println("【权限调试】权限校验异常！");
            e.printStackTrace();
            return false; // 异常时默认无权限
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }
}