package com.drugms.controller;

import com.drugms.util.DBUtil;
import com.drugms.model.SysUser;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.UUID;

/**
 * 用户控制器：处理登录、用户新增等逻辑
 */
public class SysUserController {

    /**
     * MD5加密方法（标准实现，确保123456加密后为e10adc3949ba59abbe56e057f20f883e）
     */
    public static String md5Encrypt(String password) {
        try {
            // 必须指定UTF-8编码，避免加密结果不一致
            byte[] input = password.getBytes("UTF-8");
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input);
            StringBuilder sb = new StringBuilder(32);
            for (byte b : digest) {
                // 补0处理，保证32位MD5值
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("密码加密失败！", e);
        }
    }

    /**
     * 登录校验方法
     * 
     * @param username 用户名
     * @param password 明文密码
     * @return 登录成功返回SysUser对象，失败返回null
     */
    public SysUser login(String username, String password) {
        // 1. 空值校验
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            System.out.println("用户名/密码为空！");
            return null;
        }

        // 2. 加密明文密码
        String encryptPwd = md5Encrypt(password.trim());
        System.out.println("【登录调试】用户名：" + username + "，加密后密码：" + encryptPwd);

        // 3. 查询数据库（改用DBUtil，不再硬编码连接信息）
        String sql = "SELECT user_id, username, real_name, role_id FROM system_users WHERE username = ? AND password = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            // 关键修复：使用DBUtil获取连接，统一管理数据库配置
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username.trim());
            pstmt.setString(2, encryptPwd);
            rs = pstmt.executeQuery();

            // 4. 封装用户信息
            if (rs.next()) {
                SysUser user = new SysUser();
                user.setUserId(rs.getString("user_id"));
                user.setUsername(rs.getString("username"));
                user.setRealName(rs.getString("real_name"));
                user.setRoleId(rs.getInt("role_id"));
                System.out.println("【登录调试】登录成功！用户：" + user.getRealName() + "，角色ID：" + user.getRoleId());
                return user;
            } else {
                System.out.println("【登录调试】登录失败：无匹配的用户名/密码！");
                return null;
            }
        } catch (Exception e) {
            System.out.println("【登录调试】登录SQL执行异常！");
            e.printStackTrace();
            return null;
        } finally {
            // 关键修复：复用DBUtil的close方法，简化资源关闭
            DBUtil.close(conn, pstmt, rs);
        }
    }

    /**
     * 新增系统用户（解决SysManagePanel调用报错的核心方法）
     * 
     * @param username 用户名（唯一）
     * @param realName 真实姓名
     * @param password 明文密码（自动MD5加密）
     * @param roleId   角色ID（1=管理员，2=库管，3=研究人员）
     * @return true=新增成功，false=新增失败
     */
    public boolean addUser(String username, String realName, String password, int roleId) {
        // 1. 参数合法性校验
        if (username == null || username.trim().isEmpty()
                || realName == null || realName.trim().isEmpty()
                || password == null || password.trim().isEmpty()
                || roleId < 1 || roleId > 3) {
            System.out.println("【新增用户】参数错误：用户名/姓名/密码不能为空，角色ID只能是1/2/3");
            return false;
        }

        // 新增：校验realName是否为纯数字（避免把明文密码传给真实姓名）
        if (realName.matches("^\\d+$")) {
            System.out.println("【新增用户】错误：真实姓名不能为纯数字（疑似传入明文密码）！");
            return false;
        }

        // 2. 检查用户名是否已存在（避免重复）
        if (isUsernameExists(username.trim())) {
            System.out.println("【新增用户】失败：用户名" + username + "已存在！");
            return false;
        }

        // 3. 加密明文密码
        String encryptPwd = md5Encrypt(password.trim());

        // 4. 新增用户SQL（user_id用UUID生成唯一值）
        String sql = "INSERT INTO system_users (user_id, username, real_name, password, role_id) " +
                "VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            // 生成唯一user_id（去掉UUID的横线，更简洁）
            String userId = UUID.randomUUID().toString().replace("-", "");
            pstmt.setString(1, userId);
            pstmt.setString(2, username.trim());
            pstmt.setString(3, realName.trim());
            pstmt.setString(4, encryptPwd);
            pstmt.setInt(5, roleId);

            // 执行新增，受影响行数>0则成功
            int affectedRows = pstmt.executeUpdate();
            boolean success = affectedRows > 0;
            System.out.println("【新增用户】" + (success ? "成功" : "失败") + "：用户名=" + username);
            return success;
        } catch (Exception e) {
            System.out.println("【新增用户】SQL执行异常！");
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt);
        }
    }

    /**
     * 辅助方法：检查用户名是否已存在
     * 
     * @param username 待检查的用户名
     * @return true=已存在，false=不存在
     */
    private boolean isUsernameExists(String username) {
        String sql = "SELECT 1 FROM system_users WHERE username = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            rs = pstmt.executeQuery();
            return rs.next(); // 有结果则说明用户名已存在
        } catch (Exception e) {
            e.printStackTrace();
            return true; // 异常时默认认为已存在，避免重复新增
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }

    // 测试MD5加密（可选）
    public static void main(String[] args) {
        String pwd = "123456";
        String encrypt = md5Encrypt(pwd);
        System.out.println("明文：" + pwd + " → MD5：" + encrypt);
        // 正确输出：明文：123456 → MD5：e10adc3949ba59abbe56e057f20f883e
    }
}