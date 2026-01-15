package com.drugms.model;

/**
 * 权限实体类（对应sys_permission表）
 */
public class SysPermission {
    private Integer permId; // 权限ID
    private String permName; // 权限名称（如“药物添加”）
    private String permCode; // 权限编码（如“drug:add”）
    private String permDesc; // 权限描述

    // 无参构造
    public SysPermission() {
    }

    // getter和setter
    public Integer getPermId() {
        return permId;
    }

    public void setPermId(Integer permId) {
        this.permId = permId;
    }

    public String getPermName() {
        return permName;
    }

    public void setPermName(String permName) {
        this.permName = permName;
    }

    public String getPermCode() {
        return permCode;
    }

    public void setPermCode(String permCode) {
        this.permCode = permCode;
    }

    public String getPermDesc() {
        return permDesc;
    }

    public void setPermDesc(String permDesc) {
        this.permDesc = permDesc;
    }
}