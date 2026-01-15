package com.drugms.dao;

import com.drugms.model.SysPermission;
import java.util.List;

/**
 * 权限DAO接口
 */
public interface SysPermissionDAO {
    /**
     * 根据权限编码查询权限ID
     * 
     * @param permCode 权限编码（如“drug:add”）
     * @return 权限ID（不存在返回null）
     */
    Integer getPermIdByCode(String permCode);

    /**
     * 根据权限ID查询权限信息
     * 
     * @param permId 权限ID
     * @return 权限对象
     */
    SysPermission getById(int permId);

    /**
     * 查询所有权限
     * 
     * @return 权限列表
     */
    List<SysPermission> listAll();
}