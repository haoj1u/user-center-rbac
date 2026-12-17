package com.ucrbac.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ucrbac.module.user.entity.SysUser;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 查询用户拥有的角色编码（仅统计启用且未删除的角色）。
     */
    @Select("""
            SELECT DISTINCT r.code
            FROM sys_role r
            JOIN sys_user_role ur ON ur.role_id = r.id
            WHERE ur.user_id = #{userId}
              AND r.deleted = 0
              AND r.status = 1
            ORDER BY r.code
            """)
    List<String> selectRoleCodesByUserId(@Param("userId") Long userId);

    /**
     * 查询拥有指定角色且未删除的用户 ID（角色变更、禁用时用于失效会话）。
     */
    @Select("""
            SELECT ur.user_id
            FROM sys_user_role ur
            JOIN sys_user u ON u.id = ur.user_id AND u.deleted = 0
            WHERE ur.role_id = #{roleId}
            ORDER BY ur.user_id
            """)
    List<Long> selectUserIdsByRoleId(@Param("roleId") Long roleId);

    /**
     * 查询通过角色间接拥有指定权限且未删除的用户 ID（权限变更、删除时用于失效会话）。
     */
    @Select("""
            SELECT DISTINCT ur.user_id
            FROM sys_user_role ur
            JOIN sys_user u ON u.id = ur.user_id AND u.deleted = 0
            JOIN sys_role r ON r.id = ur.role_id AND r.deleted = 0
            JOIN sys_role_permission rp ON rp.role_id = r.id
            WHERE rp.permission_id = #{permissionId}
            ORDER BY ur.user_id
            """)
    List<Long> selectUserIdsByPermissionId(@Param("permissionId") Long permissionId);
}
