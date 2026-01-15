package com.drugms.model;

import java.util.Date;

/**
 * 修正后的SysUser实体类（补充所有DAO需要的字段和方法）
 */
public class SysUser {
    private String userId; // 用户ID（VARCHAR，对应数据库）
    private String username; // 用户名
    private String password; // 加密后的密码
    private String realName; // 真实姓名
    private int roleId; // 角色ID
    private String status; // 用户状态（启用/禁用）
    private Date createTime; // 创建时间
    private Date updateTime; // 更新时间

    // 空构造
    public SysUser() {
    }

    // Getter/Setter 全部补充
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) { // 修正：参数为String（匹配数据库VARCHAR）
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public int getRoleId() {
        return roleId;
    }

    public void setRoleId(int roleId) {
        this.roleId = roleId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}