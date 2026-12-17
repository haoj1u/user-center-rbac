package com.ucrbac.module.permission.service;

import com.ucrbac.module.permission.dto.PermissionSaveDTO;
import com.ucrbac.module.permission.entity.SysPermission;
import com.ucrbac.module.permission.vo.PermissionTreeVO;

import java.util.List;

public interface PermissionService {

    /**
     * 查询用户权限标识集合，优先读 Redis 缓存；缓存键带权限版本号，改权限后自然失效。
     */
    List<String> listCodes(Long userId, Integer permVersion);

    /**
     * 查询用户可见的目录 / 菜单节点（按 sort、id 升序）。
     */
    List<SysPermission> listMenus(Long userId);

    /** 权限树（管理页使用） */
    List<PermissionTreeVO> tree();

    Long create(PermissionSaveDTO dto);

    void update(Long id, PermissionSaveDTO dto);

    void delete(Long id);
}
