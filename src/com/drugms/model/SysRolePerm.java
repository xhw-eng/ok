package com.drugms.model;

/**
 * 角色-权限关联实体类（对应sys_role_perm表）
 */
public class SysRolePerm {
    private Integer id; // 主键ID
    private Integer roleId; // 角色ID
    private Integer permId; // 权限ID

    // 无参构造
    public SysRolePerm() {
    }

    // getter和setter
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getRoleId() {
        return roleId;
    }

    public void setRoleId(Integer roleId) {
        this.roleId = roleId;
    }

    public Integer getPermId() {
        return permId;
    }

    public void setPermId(Integer permId) {
        this.permId = permId;
    }
}