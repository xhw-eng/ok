package com.drugms.dao;

import com.drugms.model.SysRolePerm;
import java.util.List;

/**
 * 角色-权限关联DAO接口
 */
public interface SysRolePermDAO {
    /**
     * 校验角色是否绑定指定权限
     * 
     * @param roleId 角色ID
     * @param permId 权限ID
     * @return true=已绑定 false=未绑定
     */
    boolean checkRolePerm(int roleId, int permId);

    /**
     * 给角色绑定权限
     * 
     * @param rolePerm 角色-权限对象
     * @return 是否成功
     */
    boolean insert(SysRolePerm rolePerm);

    /**
     * 查询角色的所有权限ID
     * 
     * @param roleId 角色ID
     * @return 权限ID列表
     */
    List<Integer> listPermIdByRoleId(int roleId);
}