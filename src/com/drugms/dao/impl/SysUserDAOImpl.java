package com.drugms.dao.impl;

import com.drugms.dao.SysUserDAO;
import com.drugms.model.SysUser;
import com.drugms.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 修正后的系统用户DAO实现类（解决表名、字段、方法调用所有问题）
 */
public class SysUserDAOImpl implements SysUserDAO {
    private Connection conn = null;
    private PreparedStatement pstmt = null;
    private ResultSet rs = null;

    @Override
    public boolean insert(SysUser user) {
        // 修正1：表名改为system_users；字段匹配数据库表结构
        String sql = "INSERT INTO system_users (user_id, username, password, real_name, role_id, status, create_time, update_time) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())";
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            // 修正2：参数赋值（匹配数据库字段类型，移除多余反射）
            pstmt.setString(1, user.getUserId()); // user_id: VARCHAR
            pstmt.setString(2, user.getUsername()); // username: VARCHAR
            pstmt.setString(3, user.getPassword()); // password: VARCHAR（已加密）
            pstmt.setString(4, user.getRealName()); // real_name: VARCHAR
            pstmt.setInt(5, user.getRoleId()); // role_id: INT
            // 修正3：status默认值为"启用"（String类型）
            pstmt.setString(6, user.getStatus() == null ? "启用" : user.getStatus());

            // 执行插入
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("新增用户失败：" + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            // 修正4：rs在insert中为null，DBUtil的close方法已兼容null，无需额外处理
            DBUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public SysUser getById(int userId) {
        // 注意：数据库user_id是VARCHAR，这里参数为int需转换为String（兼容原有调用）
        return getByUserId(String.valueOf(userId));
    }

    // 新增重载方法：根据String类型的user_id查询（适配数据库VARCHAR类型）
    public SysUser getByUserId(String userId) {
        String sql = "SELECT * FROM system_users WHERE user_id = ?";
        SysUser user = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, userId); // 修正：String类型参数
            rs = pstmt.executeQuery();

            if (rs.next()) {
                user = new SysUser();
                // 修正5：所有字段赋值（匹配数据库类型和实体类方法）
                user.setUserId(rs.getString("user_id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setRealName(rs.getString("real_name"));
                user.setRoleId(rs.getInt("role_id"));
                user.setStatus(rs.getString("status")); // String类型status
                user.setCreateTime(rs.getTimestamp("create_time")); // 用Timestamp兼容DateTime
                user.setUpdateTime(rs.getTimestamp("update_time"));
            }
            return user;
        } catch (SQLException e) {
            System.err.println("根据ID查询用户失败：" + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public SysUser getByUsername(String username) {
        String sql = "SELECT * FROM system_users WHERE username = ?";
        SysUser user = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                user = new SysUser();
                // 字段赋值（和getByUserId一致）
                user.setUserId(rs.getString("user_id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setRealName(rs.getString("real_name"));
                user.setRoleId(rs.getInt("role_id"));
                user.setStatus(rs.getString("status"));
                user.setCreateTime(rs.getTimestamp("create_time"));
                user.setUpdateTime(rs.getTimestamp("update_time"));
            }
            return user;
        } catch (SQLException e) {
            System.err.println("根据用户名查询用户失败：" + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public boolean update(SysUser user) {
        String sql = "UPDATE system_users SET real_name = ?, role_id = ?, status = ?, update_time = NOW() WHERE user_id = ?";
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            // 修正6：参数赋值（user_id为String类型）
            pstmt.setString(1, user.getRealName());
            pstmt.setInt(2, user.getRoleId());
            pstmt.setString(3, user.getStatus()); // String类型status
            pstmt.setString(4, user.getUserId()); // WHERE条件用String类型user_id

            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("更新用户失败：" + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<SysUser> listAll() {
        // 修正7：status为String类型（"启用"）
        String sql = "SELECT * FROM system_users WHERE status = '启用'";
        List<SysUser> userList = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                SysUser user = new SysUser();
                // 字段赋值（和getByUserId一致）
                user.setUserId(rs.getString("user_id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setRealName(rs.getString("real_name"));
                user.setRoleId(rs.getInt("role_id"));
                user.setStatus(rs.getString("status"));
                user.setCreateTime(rs.getTimestamp("create_time"));
                user.setUpdateTime(rs.getTimestamp("update_time"));
                userList.add(user);
            }
            return userList;
        } catch (SQLException e) {
            System.err.println("查询所有用户失败：" + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }
}