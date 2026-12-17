package com.ucrbac.module.permission.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ucrbac.module.permission.entity.SysPermission;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface SysPermissionMapper extends BaseMapper<SysPermission> {

    /**
     * 查询用户拥有的全部权限标识（仅统计启用且未删除的角色、启用且未删除的权限）。
     */
    @Select("""
            SELECT DISTINCT p.code
            FROM sys_permission p
            JOIN sys_role_permission rp ON rp.permission_id = p.id
            JOIN sys_role r ON r.id = rp.role_id AND r.deleted = 0 AND r.status = 1
            JOIN sys_user_role ur ON ur.role_id = r.id
            WHERE ur.user_id = #{userId}
              AND p.status = 1
              AND p.code IS NOT NULL
            ORDER BY p.code
            """)
    List<String> selectPermissionCodesByUserId(@Param("userId") Long userId);

    /**
     * 查询用户可见的目录 / 菜单节点（按钮、接口不参与路由）。
     * types 由调用方传入 PermissionType 枚举值，避免硬编码。
     */
    @Select("""
            <script>
            SELECT DISTINCT p.id, p.parent_id, p.type, p.code, p.name, p.path,
                            p.component, p.icon, p.sort, p.visible, p.status
            FROM sys_permission p
            JOIN sys_role_permission rp ON rp.permission_id = p.id
            JOIN sys_role r ON r.id = rp.role_id AND r.deleted = 0 AND r.status = 1
            JOIN sys_user_role ur ON ur.role_id = r.id
            WHERE ur.user_id = #{userId}
              AND p.status = 1
              AND p.visible = 1
              AND p.type IN
              <foreach collection="types" item="type" open="(" separator="," close=")">#{type}</foreach>
            ORDER BY p.sort ASC, p.id ASC
            </script>
            """)
    List<SysPermission> selectVisibleMenusByUserId(@Param("userId") Long userId,
                                                   @Param("types") List<Integer> types);
}
